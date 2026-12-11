package main.index.meprojectone.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * DeepSeek（OpenAI 兼容）大模型配置。
 * 未配置 api-key 时，健康总结报告会自动降级为本地规则 + 模板生成。
 *
 * @param apiKey          API Key，可通过环境变量 DEEPSEEK_API_KEY 注入
 * @param apiUrl          chat/completions 地址
 * @param model           模型名
 * @param timeoutSeconds  超时时间（秒）
 */
@ConfigurationProperties(prefix = "deepseek")
public record DeepSeekProperties(
        String apiKey,
        String apiUrl,
        String model,
        Integer timeoutSeconds
) {

    public DeepSeekProperties {
        apiUrl = apiUrl == null || apiUrl.isBlank()
                ? "https://api.deepseek.com/v1/chat/completions"
                : apiUrl;
        model = model == null || model.isBlank() ? "deepseek-chat" : model;
        timeoutSeconds = timeoutSeconds == null || timeoutSeconds <= 0 ? 30 : timeoutSeconds;
    }

    public boolean enabled() {
        return apiKey != null && !apiKey.isBlank();
    }
}
