package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.FamilyMemberMapper;
import main.index.meprojectone.Utils.RedisUtil;
import main.index.meprojectone.Utils.SendVerificationCodeUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.CreateFamilyDto;
import main.index.meprojectone.domain.entity.FamilyGroup;
import main.index.meprojectone.Mapper.FamilyGroupMapper;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.enums.FamilyUserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IFamilyGroupService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 家庭组表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FamilyGroupServiceImpl extends ServiceImpl<FamilyGroupMapper, FamilyGroup> implements IFamilyGroupService {

    private final SendVerificationCodeUtil sendVerificationCodeUtil;
    private final RedisUtil redisUtil;
    private final FamilyMemberMapper familyMemberMapper;

    @Override
    public Result<String> create(CreateFamilyDto createFamilyDto) {
        try {
            log.info("createDto = {}", createFamilyDto);

            String inviteCode = sendVerificationCodeUtil.verificationFamilyCode();
            // 创建家庭， 添加一个家庭记录
            save(FamilyGroup.builder().creatorId(createFamilyDto.getCreateUser()).familyName(createFamilyDto.getName()).inviteCode(inviteCode).build());

            // 自己加入上面创建的家庭
            FamilyGroup familyGroup = baseMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getCreatorId, createFamilyDto.getCreateUser()).eq(FamilyGroup::getFamilyName, createFamilyDto.getName()));

            familyMemberMapper.insert(FamilyMember.builder().familyId(familyGroup.getId()).userId(familyGroup.getCreatorId()).memberType(FamilyUserType.CREATOR).inviterId(familyGroup.getCreatorId()).joinTime(LocalDateTime.now()).build());

            Map<String, Object> map = new HashMap<>();
            map.put("inviteCode", inviteCode);
            map.put("inviteCodeUser", familyGroup.getCreatorId());
            // 邀请码放 Redis 里面 7 天，每次获取和使用都会和Redis里面的进行比较，除获取新邀请码以外
            redisUtil.set(String.valueOf(familyGroup.getId()), map, 7L, TimeUnit.DAYS);

        } catch (Exception e) {
            log.info("e = ", e);
            throw new BizException("参数有问题");
        }

        return Result.success("创建家庭成功");
    }
}
