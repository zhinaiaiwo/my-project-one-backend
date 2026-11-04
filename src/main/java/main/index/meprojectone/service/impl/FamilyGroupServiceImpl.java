package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
import main.index.meprojectone.enums.FamilyUserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IFamilyGroupService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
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
    public Result<String> getNewInvitationCode(Long userId) {

        String verification = sendVerificationCodeUtil.verificationFamilyCode();

        while (baseMapper.exists(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getInviteCode, verification))){
            verification = sendVerificationCodeUtil.verificationFamilyCode();
        }

        long FamilyId = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId)).getFamilyId();

        baseMapper.update(new LambdaUpdateWrapper<FamilyGroup>().eq(FamilyGroup::getId, FamilyId).set(FamilyGroup::getInviteCode, verification));

        Map<String, Object> map = new HashMap<>();
        map.put("inviteCode", verification);
        map.put("inviteCodeUser", userId);

        redisUtil.set(String.valueOf(baseMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getInviteCode, verification)).getId()), map, 7L, TimeUnit.DAYS);


        return Result.success(verification);
    }

    @Override
    public Result<String> getOldInvitationCode(Long userId) {

        Long familyId = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId)).getFamilyId();

        String inviteCode = baseMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getId, familyId)).getInviteCode();

        Map<String, Object> map = (Map<String, Object>) redisUtil.get(String.valueOf(familyId));

        if (Objects.equals(map.get("inviteCode"), inviteCode)) {
            return Result.success(inviteCode);
        }

        return Result.success();
    }

    @Override
    public Result<MyFamilyDataVo> create(CreateFamilyDto createFamilyDto) {

        try {
            log.info("createDto = {}", createFamilyDto);

            String inviteCode = sendVerificationCodeUtil.verificationFamilyCode();

            while (baseMapper.exists(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getInviteCode, inviteCode))) {
                inviteCode = sendVerificationCodeUtil.verificationFamilyCode();
            }



            // 创建家庭， 添加一个家庭记录
            save(FamilyGroup.builder().creatorId(createFamilyDto.getCreateUser()).familyName(createFamilyDto.getName()).inviteCode(inviteCode).build());

            // 自己加入上面创建的家庭
            FamilyGroup familyGroup = baseMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getCreatorId, createFamilyDto.getCreateUser()).eq(FamilyGroup::getFamilyName, createFamilyDto.getName()));

            familyMemberMapper.insert(FamilyMember.builder().familyId(familyGroup.getId()).userId(familyGroup.getCreatorId()).memberType(FamilyUserType.CREATOR).inviterId(familyGroup.getCreatorId()).joinTime(LocalDateTime.now()).build());
                // 获取家庭的id
            Long familyId = baseMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getCreatorId, createFamilyDto.getCreateUser()).eq(FamilyGroup::getFamilyName, createFamilyDto.getName())).getId();


            // 封装上面的 MyFamilyDataVo
            MyFamilyDataVo myFamilyDataVo = MyFamilyDataVo.builder()
                    .familyName(createFamilyDto.getName())
                    .familyType(FamilyUserType.CREATOR)
                    .familyId(familyId)
                    .familyUserLength(((Number) familyMemberMapper.selectList(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getId, familyId)).size()).longValue())
                    .build();

            Map<String, Object> map = new HashMap<>();
            map.put("inviteCode", inviteCode);
            map.put("inviteCodeUser", familyGroup.getCreatorId());
            // 邀请码放 Redis 里面 7 天，每次获取和使用都会和Redis里面的进行比较，除获取新邀请码以外
            redisUtil.set(String.valueOf(familyGroup.getId()), map, 7L, TimeUnit.DAYS);


            return Result.success(myFamilyDataVo);

        } catch (Exception e) {
            log.info("e = ", e);
            throw new BizException("参数有问题");
        }

    }
}
