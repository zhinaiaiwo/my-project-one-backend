package main.index.meprojectone.domain.vo;


import lombok.Builder;
import lombok.Data;
import main.index.meprojectone.enums.FamilyUserType;

import java.time.LocalDateTime;

@Data
@Builder
public class FamilyUserVo {
    // { id: 1, name: '张三', type: 0, JoinTime: new Date().toISOString(), Inviter: 1 },
    // { id: 2, name: '李四', type: 1, JoinTime: new Date().toISOString(), Inviter: 1 },
    // { id: 3, name: '王五', type: 1, JoinTime: new Date().toISOString(), Inviter: 1 },

    private Long id;
    private String name;
    private FamilyUserType type;
    private LocalDateTime joinTime;
    private Long inviter;
}
