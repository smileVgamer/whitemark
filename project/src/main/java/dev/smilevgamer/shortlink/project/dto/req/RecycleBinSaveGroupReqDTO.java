package dev.smilevgamer.shortlink.project.dto.req;

import lombok.Data;

/**
 * 分组内全部短链接移入回收站请求
 */
@Data
public class RecycleBinSaveGroupReqDTO {

    /**
     * 分组标识
     */
    private String gid;
}
