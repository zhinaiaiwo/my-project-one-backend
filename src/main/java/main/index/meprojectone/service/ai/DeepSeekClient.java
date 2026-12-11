package main.index.meprojectone.service.ai;

import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.config.DeepSeekProperties;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DeepSeek（OpenAI 兼容）调用封装。
 * 未配置 api-key 或调用失败时返回 Optional.empty()，由上层降级为本地模板。
 */
@Slf4j
@Component
public class DeepSeekClient {

    private final DeepSeekProperties properties;
    private final RestClient restClient;

    public DeepSeekClient(DeepSeekProperties properties) {
        this.properties = properties;
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
        factory.setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds()));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public boolean enabled() {
        return properties.enabled();
    }

    /**
     * 调用大模型生成报告 HTML。
     */
    public Optional<String> generateReport(String prompt) {
        if (!enabled()) {
            return Optional.empty();
        }

        Map<String, Object> request = Map.of(
                "model", properties.model(),
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "你是一名严谨、温和的老年健康管理师，擅长把健康指标解读成通俗易懂的建议。"),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.3,
                "max_tokens", 2000,
                "stream", false
        );

        try {
            Map<?, ?> response = restClient.post()
                    .uri(properties.apiUrl())
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            String content = extractContent(response);
            if (content == null || content.isBlank()) {
                log.warn("DeepSeek 返回内容为空，使用本地模板生成报告");
                return Optional.empty();
            }
            return Optional.of(cleanMarkdownFence(content));
        } catch (Exception e) {
            log.warn("调用 DeepSeek 失败，降级为本地模板: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String extractContent(Map<?, ?> response) {
        if (response == null) {
            return null;
        }
        Object choices = response.get("choices");
        if (!(choices instanceof List<?> list) || list.isEmpty()) {
            return null;
        }
        Object first = list.get(0);
        if (!(first instanceof Map<?, ?> choice)) {
            return null;
        }
        Object message = choice.get("message");
        if (!(message instanceof Map<?, ?> messageMap)) {
            return null;
        }
        Object content = messageMap.get("content");
        return content instanceof String text ? text : null;
    }

    private String cleanMarkdownFence(String content) {
        String text = content.trim();
        if (text.startsWith("```")) {
            int firstNewline = text.indexOf('\n');
            if (firstNewline >= 0) {
                text = text.substring(firstNewline + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
        }
        return text.trim();
    }
}
