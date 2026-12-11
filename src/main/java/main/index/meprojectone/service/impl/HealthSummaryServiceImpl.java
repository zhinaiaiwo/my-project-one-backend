package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.HealthDataMapper;
import main.index.meprojectone.Mapper.HealthSummaryMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.HtmlSanitizer;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.entity.HealthSummary;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IHealthSummaryService;
import main.index.meprojectone.service.ai.DeepSeekClient;
import main.index.meprojectone.service.ai.HealthAnalyzer;
import main.index.meprojectone.service.ai.HealthReportTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * <p>
 * 健康总结报告表 服务实现类，AI 生成
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthSummaryServiceImpl extends ServiceImpl<HealthSummaryMapper, HealthSummary>
        implements IHealthSummaryService {

    /** 参与分析的最大记录数 */
    private static final int MAX_RECORDS = 40;

    private final HealthDataMapper healthDataMapper;
    private final UserMapper userMapper;
    private final DeepSeekClient deepSeekClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createNewSummary(Long userId, boolean force) {

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        HealthSummary existing = baseMapper.selectOne(new LambdaQueryWrapper<HealthSummary>()
                .eq(HealthSummary::getUserId, userId)
                .ge(HealthSummary::getCreateTime, monthStart)
                .orderByDesc(HealthSummary::getId)
                .last("limit 1"));
        if (existing != null && !force) {
            return Result.success("本月健康报告已生成，可在右侧报告列表中查看");
        }

        List<HealthData> records = healthDataMapper.selectList(new LambdaQueryWrapper<HealthData>()
                .eq(HealthData::getUserId, userId)
                .orderByDesc(HealthData::getId)
                .last("limit " + MAX_RECORDS));
        if (records.isEmpty()) {
            throw new BizException("暂无健康数据，请先录入健康信息后再生成报告");
        }
        Collections.reverse(records);

        HealthAnalyzer.Analysis analysis = HealthAnalyzer.analyze(user, records);

        String content;
        String source = "local";
        if (deepSeekClient.enabled()) {
            String prompt = HealthReportTemplate.buildPrompt(user, analysis, records);
            Optional<String> aiContent = deepSeekClient.generateReport(prompt);
            String sanitized = aiContent.map(HtmlSanitizer::cleanReport).orElse("");
            if (!sanitized.isBlank()) {
                content = sanitized;
                source = "deepseek";
            } else {
                content = HtmlSanitizer.cleanReport(HealthReportTemplate.build(user, analysis, records));
            }
        } else {
            content = HtmlSanitizer.cleanReport(HealthReportTemplate.build(user, analysis, records));
        }

        if (content.isBlank()) {
            throw new BizException("报告生成失败，请稍后重试");
        }

        LocalDate now = LocalDate.now();
        HealthSummary summary = HealthSummary.builder()
                .userId(userId)
                .title(now.getYear() + " 年 " + now.getMonthValue() + " 月健康总结报告")
                .content(content)
                .createTime(LocalDateTime.now())
                .build();
        save(summary);

        log.info("用户 {} 生成健康报告成功，来源：{}，记录数：{}", userId, source, records.size());
        return Result.success("报告生成成功");
    }

    @Override
    public Result<MsgVo> getMsgDetails(Long msgId, Long userId) {

        HealthSummary healthSummary = baseMapper.selectById(msgId);
        if (healthSummary == null) {
            throw new BizException("报告不存在或已被删除");
        }
        if (!Objects.equals(healthSummary.getUserId(), userId)) {
            throw new BizException("无权查看该报告");
        }

        MsgVo msgVo = MsgVo.builder()
                .id(healthSummary.getId())
                .data(healthSummary.getCreateTime())
                .title(healthSummary.getTitle())
                .details(healthSummary.getContent())
                .build();
        return Result.success(msgVo);
    }

    @Override
    public Result<List<MsgVo>> getMsgList(Long userId) {

        List<HealthSummary> healthSummaries = baseMapper.selectList(new LambdaQueryWrapper<HealthSummary>()
                .eq(HealthSummary::getUserId, userId)
                .orderByDesc(HealthSummary::getCreateTime)
                .orderByDesc(HealthSummary::getId));

        List<MsgVo> msgVos = new ArrayList<>();
        for (HealthSummary summary : healthSummaries) {
            msgVos.add(MsgVo.builder()
                    .id(summary.getId())
                    .data(summary.getCreateTime())
                    .title(summary.getTitle())
                    .details(summary.getContent())
                    .build());
        }
        return Result.success(msgVos);
    }
}
