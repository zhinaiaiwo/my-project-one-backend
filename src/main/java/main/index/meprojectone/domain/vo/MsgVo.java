package main.index.meprojectone.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MsgVo {

    //     { id: 1, data: new Date().toISOString(), title: '消息1', details: '多角色协同健康管理模型创新\n将系统角色划分为普通用户、家庭监护人、健康管理员三类，构建“家庭内部协同监护 + 外部专业健康指导”的双层管理闭环。通过家庭组、管理员绑定审批等机制，解决家庭成员之间健康数据共享、代录、趋势跟踪以及专业指导对接不便的问题。\n规则校验与大模型融合的健康分析机制\n系统先通过 HealthRule 对血糖、体重等健康指标进行阈值规则校验，识别异常项；再调用 DeepSeek 大模型接口，结合规则校验结果生成个性化健康总结报告。该方式兼顾了规则引擎的确定性判断和大模型的自然语言分析能力，提高了健康分析的实用性与可解释性。\n可选中间件条件加载与本地降级设计\n针对 RabbitMQ、阿里云 OSS 等非必需组件，系统采用 @ConditionalOnProperty、@ConditionalOnExpression 等条件加载机制。未配置 RabbitMQ 时不影响主业务启动，未配置 OSS 时自动降级为本地文件存储。该设计提升了系统在开发、测试和生产环境中的可移植性与部署灵活性。\n多中间件协同的性能与安全架构\n系统集成 Redis、RabbitMQ、JWT、MyBatis-Plus 等组件：Redis 缓存登录 Token、邮箱验证码和防刷锁；RabbitMQ 异步处理健康预警通知；JWT 实现无状态身份认证；RBAC 实现角色权限控制。该组合在提升并发性能的同时，增强了系统的安全性和可维护性。\n家庭组邀请码与管理员绑定审批机制\n家庭组创建后生成 8 位 UUID 邀请码，有效期 7 天且有效期内不限次使用；管理员注册需授权码或 8 位邀请码，邀请码 24 小时有效且单次使用。用户向管理员发起绑定申请后，管理员需审批同意或拒绝，并防止重复绑定。该机制在保证便捷性的同时强化了权限边界。\n健康数据全流程管理与可视化跟踪\n系统支持体征、运动、睡眠等健康数据的录入、编辑、删除、查询，卡路里可按步数自动计算，监护人可代录被监护成员数据；前端使用 ECharts 绘制体重、血压、步数、睡眠等趋势图。该设计实现了个人与家庭健康数据的持续追踪和可视化分析。\n' },
    private Long id;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime data;             // sendTime
    private String title;
    private String details;                 // content

}
