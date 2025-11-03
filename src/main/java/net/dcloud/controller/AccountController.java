package net.dcloud.controller;

import net.dcloud.controller.req.AccountLoginReq;
import net.dcloud.controller.req.AccountRegisterReq;
import net.dcloud.dto.AccountDTO;
import net.dcloud.interceptor.LoginInterceptor;
import net.dcloud.service.AccountService;
import net.dcloud.util.JsonData;
import net.dcloud.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/account/v1")
public class AccountController {


    @Autowired
    private AccountService accountService;

    /**
     * 注册接口
     */
    @PostMapping("register")
    public JsonData register(@RequestBody AccountRegisterReq req){
        accountService.register(req);
        return JsonData.buildSuccess();
    }

    /**
     * 头像上传接口
     */
    @PostMapping("upload_avatar")
    public JsonData uploadAvatar(@RequestParam("file") MultipartFile file){

        String url = accountService.uploadAvatar(file);

        return JsonData.buildSuccess(url);
    }


    /**
     * 登录模块
     */
    @PostMapping("login")
    public JsonData login(@RequestBody AccountLoginReq req){

        AccountDTO accountDTO = accountService.login(req);

        //生成token jwt ssm  一般前端存储在localStorage里面，或 sessionStorage里面
        String token = JwtUtil.geneLoginJWT(accountDTO);

        return JsonData.buildSuccess(token);
    }


    /**
     * 获取用户详情接口
     */
    @GetMapping("detail")
    public JsonData detail(){

        AccountDTO accountDTO = accountService.queryDetail(LoginInterceptor.threadLocal.get().getId());

        return JsonData.buildSuccess(accountDTO);
    }



}