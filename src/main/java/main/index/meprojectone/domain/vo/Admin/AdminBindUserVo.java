package main.index.meprojectone.domain.vo.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminBindUserVo {

    private Long id;
    private String username;
    private String email;
}
