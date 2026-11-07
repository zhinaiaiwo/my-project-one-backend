package main.index.meprojectone.domain.dto.Admin;


import lombok.Data;
import main.index.meprojectone.enums.BindStatus;

@Data
public class BindStatusConditionDto {

   private String username;
   private BindStatus status;

}
