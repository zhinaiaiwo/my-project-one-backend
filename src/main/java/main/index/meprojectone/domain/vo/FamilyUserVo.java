package main.index.meprojectone.domain.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import main.index.meprojectone.enums.FamilyUserType;

import java.time.LocalDateTime;

@Data
@Builder
public class FamilyUserVo {
    private Long id;
    private String name;
    private FamilyUserType type;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime joinTime;
    private Long inviter;
    private String inviterName;
}
