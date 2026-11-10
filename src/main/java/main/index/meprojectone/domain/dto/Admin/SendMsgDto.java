package main.index.meprojectone.domain.dto.Admin;

import lombok.Data;

@Data
public class SendMsgDto {
    Long userId;
    String username;
    String title;
    String detail;
}
