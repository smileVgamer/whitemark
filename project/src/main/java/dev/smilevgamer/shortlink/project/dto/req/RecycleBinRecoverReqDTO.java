package dev.smilevgamer.shortlink.project.dto.req;

import lombok.Data;

/**
 * 回收站恢复功能

 */
@Data
public class RecycleBinRecoverReqDTO {

    /**
     * 短链接当前所在分组标识
     */
    private String gid;

    /**
     * 恢复目标分组标识，缺省时恢复回原分组
     */
    private String targetGid;

    /**
     * 全部短链接
     */
    private String fullShortUrl;
}
