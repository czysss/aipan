package net.dcloud.service;

import net.dcloud.controller.req.AccountLoginReq;
import net.dcloud.controller.req.AccountRegisterReq;
import net.dcloud.dto.AccountDTO;
import org.springframework.web.multipart.MultipartFile;

public interface AccountService {
    void register(AccountRegisterReq req);

    String uploadAvatar(MultipartFile file);

    AccountDTO login(AccountLoginReq req);

    AccountDTO queryDetail(Long id);
}
