package main.index.meprojectone.service.ai;

import main.index.meprojectone.Utils.HtmlSanitizer;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.entity.User;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 本地规则报告模板：不依赖大模型也能生成结构完整的 HTML 报告。
 */
public final class HealthReportTemplate {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private HealthReportTemplate() {
    }

    public static String build(User user, HealthAnalyzer.Analysis analysis, List<HealthData> records) {

        StringBuilder html = new StringBuilder(4096);
        html.append("<h2>一、总体评估</h2>");
        html.append("<p>").append(analysis.overview()).append("</p>");

        if (user != null) {
            html.append("<p class=\"report-meta\">")
                    .append("姓名：").append(escape(user.getUsername()))
                    .append("　性别：").append(escape(user.getGender() == null ? "未填写" : user.getGender()))
                    .append("　年龄：").append(user.getAge() == null ? "未填写" : user.getAge() + " 岁")
                    .append("</p>");
        }

        html.append("<h2>二、最近一次健康指标</h2>");
        html.append("<table><thead><tr><th>指标</th><th>数值</th><th>参考范围</th><th>评估</th></tr></thead><tbody>");
        for (HealthAnalyzer.Metric metric : analysis.metrics()) {
            html.append("<tr class=\"metric-").append(escape(metric.level())).append("\">")
                    .append("<td>").append(escape(metric.name())).append("</td>")
                    .append("<td>").append(escape(metric.value())).append("</td>")
                    .append("<td>").append(escape(metric.reference())).append("</td>")
                    .append("<td>").append(escape(metric.evaluation())).append("</td>")
                    .append("</tr>");
        }
        html.append("</tbody></table>");

        html.append("<h2>三、近期记录概览</h2>");
        html.append("<table><thead><tr><th>记录日期</th><th>体重</th><th>血压</th><th>血糖</th><th>睡眠</th><th>症状</th></tr></thead><tbody>");
        List<HealthData> recent = records.size() > 7 ? records.subList(records.size() - 7, records.size()) : records;
        for (HealthData record : recent) {
            html.append("<tr>")
                    .append("<td>").append(record.getRecordTime() == null ? "—" : record.getRecordTime().format(DATE)).append("</td>")
                    .append("<td>").append(HealthAnalyzer.fmt(record.getWeight())).append(" kg</td>")
                    .append("<td>").append(record.getSystolicPressure() == null ? "—" : record.getSystolicPressure())
                    .append("/").append(record.getDiastolicPressure() == null ? "—" : record.getDiastolicPressure()).append(" mmHg</td>")
                    .append("<td>").append(HealthAnalyzer.fmt(record.getBloodSugar())).append(" mmol/L</td>")
                    .append("<td>").append(HealthAnalyzer.fmt(record.getSleepTime())).append(" h（")
                    .append(escape(HealthAnalyzer.sleepQualityLabel(record.getSleepQuality()))).append("）</td>")
                    .append("<td>").append(escape(HealthAnalyzer.symptomLabels(record.getSymptoms()))).append("</td>")
                    .append("</tr>");
        }
        html.append("</tbody></table>");

        html.append("<h2>四、风险提示</h2>");
        if (analysis.findings().isEmpty()) {
            html.append("<p>本次分析未发现明显异常指标，请继续保持良好的生活习惯。</p>");
        } else {
            html.append("<ul class=\"risk-list\">");
            for (HealthAnalyzer.Finding finding : analysis.findings()) {
                html.append("<li class=\"risk-").append(escape(finding.level())).append("\">")
                        .append("<strong>").append(escape(finding.title())).append("：</strong>")
                        .append(escape(finding.detail()))
                        .append("</li>");
            }
            html.append("</ul>");
        }

        html.append("<h2>五、健康建议</h2><ol>");
        for (String item : analysis.advice()) {
            html.append("<li>").append(escape(item)).append("</li>");
        }
        html.append("</ol>");

        html.append("<p class=\"report-footer\">本报告由系统根据最近 ")
                .append(analysis.recordCount())
                .append(" 条健康记录自动生成，仅用于健康管理参考，不能替代医生的诊断与治疗建议。</p>");

        return html.toString();
    }

    /** 给大模型的提示词：把规则分析结果和原始数据一起交给模型润色。 */
    public static String buildPrompt(User user, HealthAnalyzer.Analysis analysis, List<HealthData> records) {
        StringBuilder prompt = new StringBuilder(4096);
        prompt.append("请根据以下健康数据，用简体中文生成一份结构清晰、语气温和的健康总结报告。\n")
                .append("要求：\n")
                .append("1. 只输出 HTML 片段（可使用 h2、h3、p、ul、ol、li、table、thead、tbody、tr、th、td、strong），不要输出 <html>、<body>、Markdown 代码块或解释性文字。\n")
                .append("2. 报告包含：总体评估、关键指标、风险提示、生活方式建议、就医提醒。\n")
                .append("3. 不要编造数据，不要做明确诊断，不要推荐具体药物剂量。\n")
                .append("4. 建议具体、可执行，适合老年人阅读。\n")
                .append("5. 结尾注明“本报告仅供健康管理参考，不能替代医生诊断”。\n\n");

        if (user != null) {
            prompt.append("用户信息：姓名 ").append(user.getUsername())
                    .append("，性别 ").append(user.getGender() == null ? "未知" : user.getGender())
                    .append("，年龄 ").append(user.getAge() == null ? "未知" : user.getAge())
                    .append("\n");
        }
        prompt.append("规则分析结论：").append(analysis.overview()).append("\n");
        prompt.append("异常项：\n");
        if (analysis.findings().isEmpty()) {
            prompt.append("- 无明显异常\n");
        } else {
            for (HealthAnalyzer.Finding finding : analysis.findings()) {
                prompt.append("- [").append(finding.level()).append("] ")
                        .append(finding.title()).append("：").append(finding.detail()).append("\n");
            }
        }
        prompt.append("\n最近健康记录（按时间升序）：\n");
        for (HealthData record : records) {
            prompt.append(record.getRecordTime() == null ? "未知时间" : record.getRecordTime().format(DATE))
                    .append("：身高 ").append(HealthAnalyzer.fmt(record.getHeight())).append("cm")
                    .append("，体重 ").append(HealthAnalyzer.fmt(record.getWeight())).append("kg")
                    .append("，BMI ").append(HealthAnalyzer.fmt(record.getBmi()))
                    .append("，血压 ").append(record.getSystolicPressure()).append("/").append(record.getDiastolicPressure()).append("mmHg")
                    .append("，血糖 ").append(HealthAnalyzer.fmt(record.getBloodSugar())).append("mmol/L")
                    .append("，心率 ").append(record.getHeartRate()).append("次/分")
                    .append("，血氧 ").append(HealthAnalyzer.fmt(record.getBloodOxygen())).append("%")
                    .append("，睡眠 ").append(HealthAnalyzer.fmt(record.getSleepTime())).append("小时")
                    .append("，睡眠质量 ").append(HealthAnalyzer.sleepQualityLabel(record.getSleepQuality()))
                    .append("，症状 ").append(HealthAnalyzer.symptomLabels(record.getSymptoms()))
                    .append("，是否服药 ").append(Boolean.TRUE.equals(record.getIsMedicationTaken()) ? "是" : "否")
                    .append("\n");
        }
        return prompt.toString();
    }

    private static String escape(String text) {
        return HtmlSanitizer.escape(text == null ? "" : text);
    }
}
