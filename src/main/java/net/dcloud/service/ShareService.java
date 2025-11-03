package net.dcloud.service;

import net.dcloud.controller.req.*;
import net.dcloud.dto.AccountFileDTO;
import net.dcloud.dto.ShareDTO;
import net.dcloud.dto.ShareDetailDTO;
import net.dcloud.dto.ShareSimpleDTO;

import java.util.List;

public interface ShareService {

    List<ShareDTO> listShare();

    ShareDTO createShare(ShareCreateReq req);

    void cancelShare(ShareCancelReq req);

    ShareSimpleDTO simpleDetail(Long shareId);

    String checkShareCode(ShareCheckReq req);

    ShareDetailDTO detail(Long shareId);

    List<AccountFileDTO> listShareFile(ShareFileQueryReq req);

    void transferShareFile(ShareFileTransferReq req);
}
