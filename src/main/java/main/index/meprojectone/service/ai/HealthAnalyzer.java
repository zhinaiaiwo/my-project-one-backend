package main.index.meprojectone.service.ai;

import main.index.meprojectone.Utils.HtmlSanitizer;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.entity.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 纯规则的健康数据分析器，不依赖 Spring，方便单元测试。
 * <p>
 * 规则覆盖：BMI、血压、血糖（区分空腹）、心率、血氧、睡眠、体重趋势、症状。
 */
public final class HealthAnalyzer {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Map<String, String> SYMPTOM_LABELS = Map.ofEntries(
            Map.entry("None", "无"),
            Map.entry("headache", "头痛"),
            Map.entry("dizziness", "头晕"),
            Map.entry("palpitations", "心悸"),
            Map.entry("fatigue", "乏力"),
            Map.entry("chest_tightness", "胸闷"),
            Map.entry("nausea", "恶心"),
            Map.entry("shortness_breath", "气短"),
            Map.entry("limb_numbness", "肢体麻木"),
            Map.entry("insomnia", "失眠"),
            Map.entry("others", "其他")
    );
    private static final Map<String, String> SLEEP_LABELS = Map.of(
            "Excellent", "优秀",
            "Good", "良好",
            "Poor", "较差"
    );

    private HealthAnalyzer() {
    }

    public static Analysis analyze(User user, List<HealthData> records) {
        if (records == null || records.isEmpty()) {
            return new Analysis("暂无健康数据。", List.of(), List.of(), List.of("请先录入健康数据后再生成报告。"), 0);
        }

        HealthData latest = records.get(records.size() - 1);
        List<Metric> metrics = new ArrayList<>();
        List<Finding> findings = new ArrayList<>();
        List<String> advice = new ArrayList<>();

        // ---------- BMI ----------
        BigDecimal bmi = latest.getBmi();
        if (bmi == null && latest.getHeight() != null && latest.getWeight() != null
                && latest.getHeight().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal m = latest.getHeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            bmi = latest.getWeight().divide(m.multiply(m), 2, RoundingMode.HALF_UP);
        }
        if (bmi != null) {
            String level;
            String evaluation;
            if (bmi.compareTo(BigDecimal.valueOf(28)) >= 0) {
                level = "warning";
                evaluation = "肥胖";
                findings.add(new Finding(level, "BMI 偏高", "当前 BMI " + fmt(bmi) + "，已达到肥胖范围（≥28）。"));
                addOnce(advice, "控制总热量摄入，减少高油高糖食物，每周至少 150 分钟中等强度运动。");
            } else if (bmi.compareTo(BigDecimal.valueOf(24)) >= 0) {
                level = "info";
                evaluation = "超重";
                findings.add(new Finding(level, "BMI 偏高", "当前 BMI " + fmt(bmi) + "，处于超重范围（24~27.9）。"));
                addOnce(advice, "注意控制体重，增加蔬菜和优质蛋白，保持规律运动。");
            } else if (bmi.compareTo(BigDecimal.valueOf(18.5)) < 0) {
                level = "warning";
                evaluation = "偏低";
                findings.add(new Finding(level, "BMI 偏低", "当前 BMI " + fmt(bmi) + "，低于正常范围（18.5）。"));
                addOnce(advice, "适当增加主食和优质蛋白摄入，如持续消瘦建议排查消耗性疾病。");
            } else {
                level = "normal";
                evaluation = "正常";
            }
            metrics.add(new Metric("BMI", fmt(bmi), "18.5~23.9", evaluation, level));
        }

        // ---------- 血压 ----------
        Integer systolic = latest.getSystolicPressure();
        Integer diastolic = latest.getDiastolicPressure();
        if (systolic != null && diastolic != null) {
            String level = "normal";
            String evaluation = "正常";
            if (systolic >= 160 || diastolic >= 100) {
                level = "danger";
                evaluation = "明显偏高";
                findings.add(new Finding(level, "血压明显偏高", "本次血压 " + systolic + "/" + diastolic
                        + " mmHg，达到 2 级及以上高血压范围，请尽快复测并就医。"));
                addOnce(advice, "尽快复测血压并到心内科就诊，遵医嘱用药，避免情绪激动和剧烈运动。");
            } else if (systolic >= 140 || diastolic >= 90) {
                level = "warning";
                evaluation = "偏高";
                findings.add(new Finding(level, "血压偏高", "本次血压 " + systolic + "/" + diastolic
                        + " mmHg，达到高血压范围（≥140/90）。"));
                addOnce(advice, "减少盐分摄入（每日＜5g），规律监测血压，必要时咨询医生。");
            } else if (systolic < 90 || diastolic < 60) {
                level = "warning";
                evaluation = "偏低";
                findings.add(new Finding(level, "血压偏低", "本次血压 " + systolic + "/" + diastolic
                        + " mmHg，低于正常范围，注意是否伴头晕乏力。"));
                addOnce(advice, "起身动作放缓，适量饮水，如反复头晕请就医。");
            }
            metrics.add(new Metric("血压", systolic + "/" + diastolic, "90~139/60~89", evaluation, level));
        }

        // ---------- 血糖 ----------
        BigDecimal sugar = latest.getBloodSugar();
        if (sugar != null) {
            boolean fasting = Boolean.TRUE.equals(latest.getIsFasting());
            String level;
            String evaluation;
            double highDanger = fasting ? 7.0 : 11.1;
            double highWarning = fasting ? 6.1 : 7.8;
            if (sugar.doubleValue() >= highDanger) {
                level = "danger";
                evaluation = "明显偏高";
                findings.add(new Finding(level, "血糖明显偏高", "本次" + (fasting ? "空腹" : "非空腹")
                        + "血糖 " + fmt(sugar) + " mmol/L，明显高于参考范围。"));
                addOnce(advice, "控制粥、面、甜食等精制碳水，按医嘱监测血糖并复诊。");
            } else if (sugar.doubleValue() > highWarning) {
                level = "warning";
                evaluation = "偏高";
                findings.add(new Finding(level, "血糖偏高", "本次" + (fasting ? "空腹" : "非空腹")
                        + "血糖 " + fmt(sugar) + " mmol/L，高于参考范围。"));
                addOnce(advice, "减少含糖饮料和甜点，主食粗细搭配，餐后适当活动。");
            } else if (sugar.doubleValue() < 3.9) {
                level = "warning";
                evaluation = "偏低";
                findings.add(new Finding(level, "血糖偏低", "本次血糖 " + fmt(sugar)
                        + " mmol/L，低于 3.9，注意低血糖风险。"));
                addOnce(advice, "随身携带糖果或饼干，出现心慌出汗时及时补充糖分并就医。");
            } else {
                level = "normal";
                evaluation = "正常";
            }
            metrics.add(new Metric("血糖", fmt(sugar), fasting ? "3.9~6.1（空腹）" : "3.9~7.8（非空腹）",
                    evaluation, level));
        }

        // ---------- 心率 ----------
        Integer heartRate = latest.getHeartRate();
        if (heartRate != null) {
            String level = "normal";
            String evaluation = "正常";
            if (heartRate > 100) {
                level = "warning";
                evaluation = "偏快";
                findings.add(new Finding(level, "心率偏快", "本次心率 " + heartRate + " 次/分，高于 100。"));
                addOnce(advice, "注意休息，避免咖啡因和熬夜；若持续心动过速建议做心电图。");
            } else if (heartRate < 60) {
                level = "warning";
                evaluation = "偏慢";
                findings.add(new Finding(level, "心率偏慢", "本次心率 " + heartRate + " 次/分，低于 60。"));
                addOnce(advice, "如伴乏力、头晕，建议到心内科检查；运动员静息心率偏低可属正常。");
            }
            metrics.add(new Metric("心率", heartRate + " 次/分", "60~100", evaluation, level));
        }

        // ---------- 血氧 ----------
        BigDecimal oxygen = latest.getBloodOxygen();
        if (oxygen != null) {
            String level;
            String evaluation;
            if (oxygen.compareTo(BigDecimal.valueOf(90)) < 0) {
                level = "danger";
                evaluation = "明显偏低";
                findings.add(new Finding(level, "血氧饱和度偏低", "本次血氧 " + fmt(oxygen)
                        + "%，低于 90%，如伴胸闷气促请立即就医。"));
                addOnce(advice, "如出现呼吸困难、口唇发紫，请立即就医或拨打急救电话。");
            } else if (oxygen.compareTo(BigDecimal.valueOf(95)) < 0) {
                level = "warning";
                evaluation = "偏低";
                findings.add(new Finding(level, "血氧饱和度偏低", "本次血氧 " + fmt(oxygen)
                        + "%，略低于正常范围。"));
                addOnce(advice, "保持室内通风，避免剧烈运动，持续偏低请就医检查。");
            } else {
                level = "normal";
                evaluation = "正常";
            }
            metrics.add(new Metric("血氧饱和度", fmt(oxygen) + "%", "95%~100%", evaluation, level));
        }

        // ---------- 睡眠 ----------
        BigDecimal avgSleep = average(records.stream().map(HealthData::getSleepTime).filter(Objects::nonNull).toList());
        if (avgSleep != null) {
            String level = "normal";
            String evaluation = "正常";
            if (avgSleep.doubleValue() < 6) {
                level = "warning";
                evaluation = "偏少";
                findings.add(new Finding(level, "睡眠不足", "最近记录的平均睡眠时长为 " + fmt(avgSleep) + " 小时。"));
                addOnce(advice, "固定作息时间，睡前减少手机使用，必要时咨询睡眠门诊。");
            } else if (avgSleep.doubleValue() < 7) {
                level = "info";
                evaluation = "略少";
                findings.add(new Finding(level, "睡眠略少", "最近记录的平均睡眠时长为 " + fmt(avgSleep) + " 小时。"));
                addOnce(advice, "建议成年人保持 7~8 小时睡眠，午休不超过 30 分钟。");
            } else if (avgSleep.doubleValue() > 10) {
                level = "info";
                evaluation = "偏多";
                findings.add(new Finding(level, "睡眠偏多", "最近记录的平均睡眠时长为 " + fmt(avgSleep) + " 小时。"));
                addOnce(advice, "白天适度活动，若长期嗜睡建议排查甲状腺、贫血等问题。");
            }
            metrics.add(new Metric("平均睡眠", fmt(avgSleep) + " 小时", "7~9 小时", evaluation, level));
        }

        // ---------- 体重趋势 ----------
        List<BigDecimal> weights = records.stream().map(HealthData::getWeight).filter(Objects::nonNull).toList();
        if (weights.size() >= 2) {
            BigDecimal delta = weights.get(weights.size() - 1).subtract(weights.get(0));
            if (delta.abs().compareTo(BigDecimal.valueOf(2)) >= 0) {
                String direction = delta.signum() > 0 ? "上升" : "下降";
                findings.add(new Finding("info", "体重变化",
                        "本周期体重" + direction + " " + fmt(delta.abs()) + " kg，建议关注饮食与运动变化。"));
            }
        }

        // ---------- 症状 ----------
        List<String> symptoms = latest.getSymptoms() == null ? List.of() : latest.getSymptoms();
        List<String> realSymptoms = symptoms.stream()
                .filter(s -> s != null && !"None".equalsIgnoreCase(s))
                .toList();
        if (!realSymptoms.isEmpty()) {
            String joined = String.join("、", realSymptoms.stream()
                    .map(s -> SYMPTOM_LABELS.getOrDefault(s, s)).toList());
            findings.add(new Finding("info", "存在不适症状", "最近一次记录有：" + joined + "。"));
            addOnce(advice, "症状持续或加重时，请及时到正规医院就诊，不要自行长期用药。");
        }

        // ---------- 数据量提示 ----------
        if (records.size() < 5) {
            findings.add(new Finding("info", "记录较少", "本次分析仅包含 " + records.size() + " 条记录，建议持续记录以获得更准确的趋势。"));
        }

        if (advice.isEmpty()) {
            advice.add("各项指标总体平稳，请继续保持规律作息、均衡饮食和适量运动。");
        }
        addOnce(advice, "建议每月记录一次健康数据，定期体检，出现明显不适及时就医。");

        // ---------- 总体评估 ----------
        long danger = findings.stream().filter(f -> "danger".equals(f.level())).count();
        long warning = findings.stream().filter(f -> "warning".equals(f.level())).count();
        String overview;
        if (danger > 0) {
            overview = "本次分析发现 " + danger + " 项需要尽快关注的指标，建议尽快复测并咨询医生。";
        } else if (warning > 0) {
            overview = "本次分析发现 " + warning + " 项需要关注的指标，建议调整生活方式并持续监测。";
        } else {
            overview = "各项主要指标处于正常范围，整体健康状况良好，请继续保持。";
        }

        String name = user == null ? "您" : HtmlSanitizer.escape(user.getUsername());
        String period = records.get(0).getRecordTime() != null && latest.getRecordTime() != null
                ? records.get(0).getRecordTime().format(DATE) + " 至 " + latest.getRecordTime().format(DATE)
                : "最近";
        String summary = name + "，本次报告基于 " + period + " 的 " + records.size()
                + " 条健康记录生成。" + overview;

        // 最近一次指标明细，用于模板表格
        metrics.add(0, new Metric("身高", latest.getHeight() == null ? "—" : fmt(latest.getHeight()) + " cm", "—", "—", "normal"));
        metrics.add(1, new Metric("体重", latest.getWeight() == null ? "—" : fmt(latest.getWeight()) + " kg", "按 BMI 判断", "—", "normal"));

        return new Analysis(summary, metrics, findings, advice, records.size());
    }

    private static void addOnce(List<String> advice, String item) {
        if (!advice.contains(item)) {
            advice.add(item);
        }
    }

    private static BigDecimal average(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return null;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    public static String fmt(BigDecimal value) {
        return value == null ? "—" : value.stripTrailingZeros().toPlainString();
    }

    public static String sleepQualityLabel(String quality) {
        return quality == null ? "—" : SLEEP_LABELS.getOrDefault(quality, quality);
    }

    public static String symptomLabels(List<String> symptoms) {
        if (symptoms == null || symptoms.isEmpty()) {
            return "无";
        }
        return String.join("、", symptoms.stream()
                .map(s -> SYMPTOM_LABELS.getOrDefault(s, s)).toList());
    }

    public record Metric(String name, String value, String reference, String evaluation, String level) {
    }

    public record Finding(String level, String title, String detail) {
    }

    public record Analysis(String overview, List<Metric> metrics, List<Finding> findings,
                           List<String> advice, int recordCount) {
    }
}
