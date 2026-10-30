package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.service.SendVerificationCodeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/code")
@RequiredArgsConstructor
public class SendVerificationCodeController {

    private final SendVerificationCodeService sendVerificationCodeService;


    @GetMapping("/GetLoginCode")
    public Result<String> GetLoginVerificationCode(@RequestParam("email") String email){
        return sendVerificationCodeService.GetLoginVerificationCode(email);
    }

    @GetMapping("/GetRegisterCode")
    public Result<String> GetRegisterVerificationCode(@RequestParam("email") String email){
        return sendVerificationCodeService.GetRegisterVerificationCode(email);
    }

}
