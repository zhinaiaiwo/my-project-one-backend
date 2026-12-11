package main.index.meprojectone.domain.vo.Admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.index.meprojectone.enums.BindStatus;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindStatusVo {

//    { id: 1, userId: 2, username: '张三', status: 'WAITING', applyTime: '2026-10-21 09:12:00', auditTime: '' },
   private Long id;
   private Long userId;
   private String username;
   private BindStatus status;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
   private LocalDateTime applyTime;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
   private LocalDateTime auditTime;
}
