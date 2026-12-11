package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.AdminBindRequestMapper;
import main.index.meprojectone.Mapper.HealthSuggestionMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.HtmlSanitizer;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.SendMsgDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.domain.entity.HealthSuggestion;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.Admin.AdminMsgVo;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.enums.BindStatus;
import main.index.meprojectone.enums.MessageStatus;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IHealthSuggestionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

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
public class HealthSuggestionServiceImpl extends ServiceImpl<HealthSuggestionMapper, HealthSuggestion>
        implements IHealthSuggestionService {

    private final AdminBindRequestMapper adminBindRequestMapper;
    private final UserMapper userMapper;

    @Override
    public Result<List<AdminMsgVo>> getMsgAll(Long adminId) {

        List<HealthSuggestion> suggestions = baseMapper.selectList(new LambdaQueryWrapper<HealthSuggestion>()
                .eq(HealthSuggestion::getAdminId, adminId)
                .orderByDesc(HealthSuggestion::getId));

        Map<Long, String> names = loadNames(suggestions.stream()
                .map(HealthSuggestion::getUserId).collect(Collectors.toSet()));

        List<AdminMsgVo> adminMsgVos = suggestions.stream()
                .map(m -> AdminMsgVo.builder()
                        .id(m.getId())
                        .username(names.getOrDefault(m.getUserId(), "未知用户"))
                        .title(m.getTitle())
                        .detail(m.getContent())
                        .SendTime(m.getSendTime())
                        .status(m.getIsRead())
                        .build())
                .toList();

        return Result.success(adminMsgVos);
    }

    @Override
    public Result<String> sendMsg(Long adminId, SendMsgDto sendMsgDto) {

        if (sendMsgDto == null || sendMsgDto.getUserId() == null) {
            throw new BizException("请选择接收用户");
        }
        if (!StringUtils.hasText(sendMsgDto.getTitle())) {
            throw new BizException("建议标题不能为空");
        }
        if (sendMsgDto.getTitle().trim().length() > 100) {
            throw new BizException("建议标题不能超过 100 个字符");
        }
        if (!StringUtils.hasText(sendMsgDto.getDetail())) {
            throw new BizException("建议内容不能为空");
        }

        User admin = userMapper.selectById(adminId);
        if (admin == null || admin.getRole() != UserType.ADMIN) {
            throw new BizException("只有健康管理员可以发送建议");
        }
        User user = userMapper.selectById(sendMsgDto.getUserId());
        if (user == null) {
            throw new BizException("接收用户不存在");
        }
        boolean bound = adminBindRequestMapper.exists(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getAdminId, adminId)
                .eq(AdminBindRequest::getUserId, sendMsgDto.getUserId())
                .eq(AdminBindRequest::getStatus, BindStatus.AGREED));
        if (!bound) {
            throw new BizException("该用户还不是您的已绑定用户");
        }

        String content = HtmlSanitizer.cleanRichText(sendMsgDto.getDetail());
        if (!StringUtils.hasText(content)) {
            throw new BizException("建议内容不能为空");
        }

        HealthSuggestion msg = HealthSuggestion.builder()
                .adminId(adminId)
                .userId(sendMsgDto.getUserId())
                .title(sendMsgDto.getTitle().trim())
                .content(content)
                .isRead(MessageStatus.UNREAD)
                .sendTime(LocalDateTime.now())
                .build();

        try {
            save(msg);
            return Result.success("发送成功");
        } catch (Exception e) {
            throw new BizException("建议发送失败");
        }
    }

    @Override
    public Result<MsgVo> getMsgById(Long id, Long userId) {

        HealthSuggestion healthSuggestion = baseMapper.selectById(id);
        if (healthSuggestion == null) {
            throw new BizException("建议不存在或已被删除");
        }
        if (!Objects.equals(healthSuggestion.getUserId(), userId)) {
            throw new BizException("无权查看该条建议");
        }

        MsgVo msgVo = MsgVo.builder()
                .id(healthSuggestion.getId())
                .data(healthSuggestion.getSendTime())
                .title(healthSuggestion.getTitle())
                .details(healthSuggestion.getContent())
                .build();

        baseMapper.update(null, new LambdaUpdateWrapper<HealthSuggestion>()
                .eq(HealthSuggestion::getId, id)
                .set(HealthSuggestion::getIsRead, MessageStatus.READ));

        return Result.success(msgVo);
    }

    @Override
    public Result<List<MsgVo>> getMsgList(Long userId) {

        AdminBindRequest binding = adminBindRequestMapper.selectOne(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getUserId, userId)
                .eq(AdminBindRequest::getStatus, BindStatus.AGREED)
                .orderByDesc(AdminBindRequest::getId)
                .last("limit 1"));

        if (binding == null) {
            // 未绑定管理员时返回空列表，前端显示空状态即可
            return Result.success(List.of());
        }

        List<HealthSuggestion> healthSuggestions = baseMapper.selectList(new LambdaQueryWrapper<HealthSuggestion>()
                .eq(HealthSuggestion::getUserId, userId)
                .eq(HealthSuggestion::getAdminId, binding.getAdminId())
                .orderByDesc(HealthSuggestion::getId));

        List<MsgVo> listVos = healthSuggestions.stream()
                .map(o -> MsgVo.builder()
                        .id(o.getId())
                        .data(o.getSendTime())
                        .title(o.getTitle())
                        .details(o.getContent())
                        .build())
                .toList();

        return Result.success(listVos);
    }

    @Override
    public Result<List<MsgListVo>> getListMsg(Long userId, Long adminId) {

        List<HealthSuggestion> healthSuggestions = baseMapper.selectList(new LambdaQueryWrapper<HealthSuggestion>()
                .eq(HealthSuggestion::getUserId, userId)
                .eq(HealthSuggestion::getAdminId, adminId)
                .orderByDesc(HealthSuggestion::getId));

        List<MsgListVo> listVos = healthSuggestions.stream()
                .map(o -> MsgListVo.builder()
                        .id(o.getId())
                        .receivedTime(o.getSendTime())
                        .status(o.getIsRead())
                        .title(o.getTitle())
                        .build())
                .toList();

        return Result.success(listVos);
    }

    private Map<Long, String> loadNames(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername, (a, b) -> a));
    }
}
