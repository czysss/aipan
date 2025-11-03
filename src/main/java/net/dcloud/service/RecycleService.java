package net.dcloud.service;

import net.dcloud.controller.req.RecycleDelReq;
import net.dcloud.controller.req.RecycleRestoreReq;
import net.dcloud.dto.AccountFileDTO;

import java.util.List;

public interface RecycleService {
    List<AccountFileDTO> listRecycleFiles(Long accountId);

    void delete(RecycleDelReq req);

    void restore(RecycleRestoreReq req);
}
