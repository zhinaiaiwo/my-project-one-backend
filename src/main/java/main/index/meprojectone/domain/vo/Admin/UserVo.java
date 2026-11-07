package main.index.meprojectone.domain.vo.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserVo {
    private Long id;
    private Long userId;
    private String username;
    private String  phone;
    private String email;
    private LocalDateTime bindTime;
}
