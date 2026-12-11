package main.index.meprojectone.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员审批绑定申请。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminAuditDto {

    /** admin_bind_request 主键 */
    private Long requestId;

    /** true 同意，false 拒绝 */
    private Boolean agree;
}
