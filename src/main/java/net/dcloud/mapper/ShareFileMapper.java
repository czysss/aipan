package net.dcloud.mapper;

import net.dcloud.model.ShareFileDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;


public interface ShareFileMapper extends BaseMapper<ShareFileDO> {

    void insertBatch(List<ShareFileDO> shareFileDOS);
}
