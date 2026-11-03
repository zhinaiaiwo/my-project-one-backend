package main.index.meprojectone.domain.dto;

import lombok.Builder;
import lombok.Data;

@Data
public class CreateFamilyDto {
    private String name;
    private Long createUser;
}
