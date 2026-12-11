package main.index.meprojectone.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import main.index.meprojectone.enums.MessageStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class MsgListVo {

//    { id: 1, title: "8月建议", receivedTime: new Date().toISOString(), status: 0 }

    private Long id;
    private String title;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receivedTime;
    private MessageStatus status;

}
