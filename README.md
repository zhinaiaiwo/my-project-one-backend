# my-project-one-backend

智能健康管理分析系统后端，基于 **Spring Boot 4.0.8 + Java 25 + MyBatis-Plus + MySQL + Redis**。

完整项目说明、环境变量和前后端启动步骤见仓库根目录的 `README.md`。

## 启动

```bash
# 1. 确认 JDK 25/26
java -version

# 2. 编译 + 测试 + 打包
./mvnw clean package          # Windows: mvnw.cmd clean package

# 3. 启动
java -jar target/me-project-one-0.0.1-SNAPSHOT.jar
# 或
./mvnw spring-boot:run
```

默认端口 `8080`，接口文档：

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

启动时会自动执行 `src/main/resources/db/init.sql` 建表（幂等），请提前创建数据库：

```sql
CREATE DATABASE IF NOT EXISTS `my-project-one`
  DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;
```

## 配置

配置文件：`src/main/resources/application.yaml`。所有敏感项都支持环境变量覆盖，详见根目录 README 的环境变量表。

关键配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/my-project-one?...
  data:
    redis:
      host: localhost
      port: 6379
  mail:
    username: ${SPRING_MAIL_USER:}
    password: ${SPRING_MAIL_PASS:}

jwt-ps:
  acc-ttl: 1800000      # 30 分钟
  re-ttl: 604800000     # 7 天

deepseek:
  api-key: ${DEEPSEEK_API_KEY:}   # 不配置则使用本地规则模板
  api-url: ${DEEPSEEK_API_URL:https://api.deepseek.com/v1/chat/completions}

app:
  upload-dir: ${APP_UPLOAD_DIR:./uploads}
```

## 包结构

| 包 | 说明 |
| --- | --- |
| `common` | `Result`、`UserContext`、`AuthChecks`、token 返回结构 |
| `config` | `WebMvcConfig`（拦截器/静态资源/CORS）、`RedisConfig`、`JwtProperties`、`DeepSeekProperties`、`SecurityConfig`（BCrypt） |
| `controller` | 账号、家庭、健康数据、建议、报告、邀请码、绑定审批、上传 |
| `domain/entity` | 与数据库表一一对应 |
| `domain/dto` | 请求参数 |
| `domain/vo` | 响应对象 |
| `enums` | 用户角色、成员类型、绑定状态、邀请码状态、消息状态、应急联系人关系 |
| `interceptor` | `JwtInterceptor`、`@RequireAdmin` |
| `service` | 业务接口与实现 |
| `service/ai` | `HealthAnalyzer`（规则引擎）、`HealthReportTemplate`（HTML 模板）、`DeepSeekClient`（可选大模型） |
| `Utils` | `JwtUtil`、`RedisUtil`、`SendVerificationCodeUtil`、`HtmlSanitizer` |

## 鉴权流程

1. `POST /user/login` 校验密码/验证码，返回：
   ```json
   {
     "id": 1,
     "username": "张三",
     "type": "user",
     "accessToken": "...",
     "refreshToken": "...",
     "accessExpiresIn": 1800000,
     "refreshExpiresIn": 604800000
   }
   ```
2. 前端后续请求携带 `Authorization: Bearer <accessToken>`。
3. `JwtInterceptor` 校验 token，把当前用户写入 `UserContext`；请求结束后清理 ThreadLocal。
4. accessToken 过期时前端调用 `POST /user/refresh` 换新 token，失败则清理登录态并跳转登录页。
5. 管理端接口通过 `@RequireAdmin` 做角色校验。

## 健康报告生成

- 默认：`HealthAnalyzer` 对最近 40 条记录做规则分析（BMI、血压、血糖、心率、血氧、睡眠、体重趋势、症状），`HealthReportTemplate` 生成 HTML。
- 可选：配置 `DEEPSEEK_API_KEY` 后，把规则结论 + 原始记录交给大模型润色；调用失败、超时、返回为空时自动降级为本地模板。
- 报告入库前统一经 `HtmlSanitizer` 白名单过滤。
- 同一用户同一月份默认只生成一次；`?force=true` 可重新生成。

完整的取数、规则阈值、提示词、清洗和前端渲染说明见 [`docs/健康总结报告实现说明.md`](docs/健康总结报告实现说明.md)。

## 测试

```bash
./mvnw test
```

- `JwtUtilTest`：token 签发/校验/篡改拒绝
- `HealthAnalyzerTest`：健康指标异常识别与正常场景

## 注意事项

- `src/main/resources/db/schema.sql` 已被删除，唯一建表脚本是 `db/init.sql`。
- 上传文件默认保存到启动目录 `uploads/`，部署时请挂载可写目录或修改 `APP_UPLOAD_DIR`。
- 生产环境请覆盖全部 `JWT_*` 默认密钥，并配置真实 SMTP 账号。
