package main.index.meprojectone.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.index.meprojectone.common.Emergency;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
//@Builder
public class ProFileDto {

//    id: 1,
//    name: '张三',
//    mail: '123456789@163.com',
//    gender: '男', // 性别
//    age: '', // 年龄
//    phone: '132',
//    DateOfBirth: '',   // 出生日期
//
//    emergency: { name: '李四', relationship: 1, phone: '12345678901', mail: '' },   // 应急联系人
//
//    createTime: new Date().toISOString(),  // 注册时间（只读）
//    updateTime: new Date().toISOString(),  // 更新时间 (每次更新自动填写)

    private Long id;
    private String name;
    private String mail;
    private String gender;
    private Integer age;
    private String phone;
    private LocalDate dateOfBirth;
    // 应急联系人
    private Emergency emergency;
//    private LocalDateTime createTime;
//    private LocalDateTime updateTime;


}
