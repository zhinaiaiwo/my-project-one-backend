package main.index.meprojectone.domain.vo.Admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.index.meprojectone.enums.MessageStatus;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminMsgVo {

    // { id: 2, username: '李四', title: 'ahhhh', detail: 'fgdgdgfdfggggffdgfgdgrdg', SendTime: new Date().toISOString(), status: 1 },
    // { id: 3, username: '张三', title: 'ahhhh', detail: 'fgdgdgfdfggggffdgfgdgrdg', SendTime: new Date().toISOString(), status: 0 },

    private Long id;
    private String username;
    private String title;
    private String detail;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime SendTime;
    private MessageStatus status;
}
