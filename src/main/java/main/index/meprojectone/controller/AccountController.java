package main.index.meprojectone.controller;

import main.index.meprojectone.DTO.LoginDto;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.VO.UserInfo;
import main.index.meprojectone.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @GetMapping("/test")
    Result<String> test(){
        return Result.success("adsadds");
    }

    @PostMapping("/login")
    Result<UserInfo> userlogin(@RequestBody LoginDto loginDto){
        return accountService.login(loginDto);
    }

}
