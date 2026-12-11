package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.AdminBindRequestMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.SendMsgDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.domain.entity.HealthSuggestion;
import main.index.meprojectone.Mapper.HealthSuggestionMapper;
import main.index.meprojectone.domain.vo.Admin.AdminMsgVo;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.enums.BindStatus;
import main.index.meprojectone.enums.MessageStatus;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IHealthSuggestionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 健康建议表（管理员 → 用户） 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@RequiredArgsConstructor
public class HealthSuggestionServiceImpl extends ServiceImpl<HealthSuggestionMapper, HealthSuggestion> implements IHealthSuggestionService {

    private final AdminBindRequestMapper adminBindRequestMapper;
    private final UserMapper userMapper;

    @Override
    public Result<List<AdminMsgVo>> getMsgAll(Long adminId) {

        List<AdminMsgVo> adminMsgVos = baseMapper.selectList(new LambdaQueryWrapper<HealthSuggestion>().eq(HealthSuggestion::getAdminId, adminId).orderByDesc(HealthSuggestion::getId)).stream().map(m -> {
            return AdminMsgVo.builder().id(m.getId()).username(userMapper.selectById(m.getUserId()).getUsername()).title(m.getTitle()).detail(m.getContent()).SendTime(m.getSendTime()).status(m.getIsRead()).build();
        }).toList();

        return Result.success(adminMsgVos);
    }

    @Override
    public Result<String> sendMsg(Long adminId, SendMsgDto sendMsgDto) {

        HealthSuggestion Msg = HealthSuggestion.builder().adminId(adminId).userId(sendMsgDto.getUserId()).title(sendMsgDto.getTitle()).content(sendMsgDto.getDetail()).isRead(MessageStatus.UNREAD).sendTime(LocalDateTime.now()).build();
        try {
            save(Msg);
            return Result.success("发送成功");
        } catch (Exception e) {
            throw new BizException("建议发送失败");
        }
    }

    @Override
    public Result<MsgVo> getMsgById(Long id) {

        HealthSuggestion healthSuggestion = baseMapper.selectById(id);
        MsgVo msgVo = MsgVo.builder()
                .id(healthSuggestion.getId())
                .data(healthSuggestion.getSendTime())
                .title(healthSuggestion.getTitle())
                .details(healthSuggestion.getContent())
                .build();

        baseMapper.update(new LambdaUpdateWrapper<HealthSuggestion>().eq(HealthSuggestion::getId, id).set(HealthSuggestion::getIsRead, MessageStatus.READ));

        return Result.success(msgVo);
    }

    @Override
    public Result<List<MsgVo>> getMsgList(Long userId) {

        Page<AdminBindRequest> page = Page.of(1, 1);
//        List<HealthSuggestion> healthSuggestions = baseMapper.selectPage(page, new LambdaQueryWrapper<HealthSuggestion>().eq(HealthSuggestion::getUserId, userId).orderByDesc(HealthSuggestion::getId)).getRecords();
        List<AdminBindRequest> tList = adminBindRequestMapper.selectPage(page, new LambdaQueryWrapper<AdminBindRequest>().eq(AdminBindRequest::getUserId, userId).orderByDesc(AdminBindRequest::getId)).getRecords();

        if (!(tList.isEmpty())) {
            if (Objects.equals(tList.getFirst().getStatus(), BindStatus.AGREED)) {
                List<HealthSuggestion> healthSuggestions = baseMapper.selectList(new LambdaQueryWrapper<HealthSuggestion>().eq(HealthSuggestion::getUserId, userId).eq(HealthSuggestion::getAdminId, tList.getFirst().getAdminId()).orderByDesc(HealthSuggestion::getId));

                List<MsgVo> listVos = new ArrayList<MsgVo>();
                if (!(healthSuggestions.isEmpty())) {
                    listVos = healthSuggestions.stream().map(o -> {
                        return MsgVo.builder()
                                .id(o.getId())
                                .data(o.getSendTime())
                                .title(o.getTitle())
                                .details(o.getContent())
                                .build();
                    }).toList();

                }
                return Result.success(listVos);
            }
        }

        throw new BizException("为选择管理员或管理员未通过");
    }

    @Override
    public Result<List<MsgListVo>> getListMsg(Long userId, Long adminId) {
        List<HealthSuggestion> healthSuggestions = baseMapper.selectList(new LambdaQueryWrapper<HealthSuggestion>().eq(HealthSuggestion::getUserId, userId).eq(HealthSuggestion::getAdminId, adminId).orderByDesc(HealthSuggestion::getId));


        List<MsgListVo> listVos = new ArrayList<MsgListVo>();
        if (!(healthSuggestions.isEmpty())) {
            listVos = healthSuggestions.stream().map(o -> {
                return MsgListVo.builder()
                        .id(o.getId())
                        .receivedTime(o.getSendTime())
                        .status(o.getIsRead())
                        .title(o.getTitle())
                        .build();
            }).toList();

        }

        return Result.success(listVos);
    }
}
