package main.index.meprojectone.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.index.meprojectone.enums.EmergencyContact;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Emergency {

    // 应急联系人的信息
    //    emergency: { name: '李四', relationship: 1, phone: '12345678901', mail: '' },
    private String name;
    private EmergencyContact relationship;
    private String phone;
    private String mail;
}
