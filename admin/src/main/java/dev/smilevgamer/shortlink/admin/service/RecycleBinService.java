package dev.smilevgamer.shortlink.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import dev.smilevgamer.shortlink.admin.common.convention.result.Result;
import dev.smilevgamer.shortlink.admin.dto.req.RecycleBinRecoverReqDTO;
import dev.smilevgamer.shortlink.admin.remote.dto.req.ShortLinkRecycleBinPageReqDTO;
import dev.smilevgamer.shortlink.admin.remote.dto.resp.ShortLinkPageRespDTO;

/**
 * URL 回收站接口层

 */
public interface RecycleBinService {

    /**
     * 分页查询回收站短链接
     *
     * @param requestParam 请求参数
     * @return 返回参数包装
     */
    Result<Page<ShortLinkPageRespDTO>> pageRecycleBinShortLink(ShortLinkRecycleBinPageReqDTO requestParam);

    /**
     * 从回收站恢复短链接
     *
     * @param requestParam 请求参数
     */
    void recoverRecycleBin(RecycleBinRecoverReqDTO requestParam);
}
