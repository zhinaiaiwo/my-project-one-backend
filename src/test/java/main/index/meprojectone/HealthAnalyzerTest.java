package main.index.meprojectone;

import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.service.ai.HealthAnalyzer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealthAnalyzerTest {

    private static HealthData.HealthDataBuilder sample(double weight, int systolic, int diastolic,
                                                      double sugar, int heartRate, double oxygen) {
        return HealthData.builder()
                .userId(1L)
                .recorderId(1L)
                .recordTime(LocalDateTime.now())
                .height(BigDecimal.valueOf(170))
                .weight(BigDecimal.valueOf(weight))
                .bmi(BigDecimal.valueOf(weight / (1.7 * 1.7)))
                .systolicPressure(systolic)
                .diastolicPressure(diastolic)
                .bloodSugar(BigDecimal.valueOf(sugar))
                .heartRate(heartRate)
                .bloodOxygen(BigDecimal.valueOf(oxygen))
                .sleepTime(BigDecimal.valueOf(7.5))
                .sleepQuality("Good")
                .symptoms(List.of("None"))
                .isMedicationTaken(false)
                .isFasting(true);
    }

    private final User user = User.builder().id(1L).username("测试用户").gender("男").age(66).build();

    @Test
    void highBloodPressureAndGlucoseAreFlagged() {
        List<HealthData> records = List.of(
                sample(70, 120, 80, 5.2, 72, 98).build(),
                sample(71, 165, 102, 7.8, 88, 97).build()
        );

        HealthAnalyzer.Analysis analysis = HealthAnalyzer.analyze(user, records);

        assertTrue(analysis.findings().stream()
                        .anyMatch(f -> f.title().contains("血压") && "danger".equals(f.level())),
                "应识别出明显偏高的血压");
        assertTrue(analysis.findings().stream()
                        .anyMatch(f -> f.title().contains("血糖") && "danger".equals(f.level())),
                "应识别出明显偏高的血糖");
        assertFalse(analysis.advice().isEmpty());
        assertEquals(2, analysis.recordCount());
        assertTrue(analysis.overview().contains("需要尽快关注"));
    }

    @Test
    void normalRecordsProduceNoWarning() {
        List<HealthData> records = List.of(
                sample(65, 118, 76, 5.1, 72, 98).build(),
                sample(65, 120, 78, 5.3, 75, 98).build()
        );

        HealthAnalyzer.Analysis analysis = HealthAnalyzer.analyze(user, records);

        assertTrue(analysis.findings().stream()
                .noneMatch(f -> "danger".equals(f.level()) || "warning".equals(f.level())));
    }

    @Test
    void emptyRecordsProduceHint() {
        HealthAnalyzer.Analysis analysis = HealthAnalyzer.analyze(user, List.of());
        assertEquals(0, analysis.recordCount());
        assertFalse(analysis.advice().isEmpty());
    }
}
