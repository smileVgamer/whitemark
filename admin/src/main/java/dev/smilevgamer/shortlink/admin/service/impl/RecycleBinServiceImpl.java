package dev.smilevgamer.shortlink.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import dev.smilevgamer.shortlink.admin.common.biz.user.UserContext;
import dev.smilevgamer.shortlink.admin.common.convention.exception.ClientException;
import dev.smilevgamer.shortlink.admin.common.convention.exception.ServiceException;
import dev.smilevgamer.shortlink.admin.common.convention.result.Result;
import dev.smilevgamer.shortlink.admin.dao.entity.GroupDO;
import dev.smilevgamer.shortlink.admin.dao.mapper.GroupMapper;
import dev.smilevgamer.shortlink.admin.dto.req.RecycleBinRecoverReqDTO;
import dev.smilevgamer.shortlink.admin.remote.ShortLinkActualRemoteService;
import dev.smilevgamer.shortlink.admin.remote.dto.req.ShortLinkRecycleBinPageReqDTO;
import dev.smilevgamer.shortlink.admin.remote.dto.resp.ShortLinkPageRespDTO;
import dev.smilevgamer.shortlink.admin.service.RecycleBinService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * URL 回收站接口实现层

 */
@Service(value = "recycleBinServiceImplByAdmin")
@RequiredArgsConstructor
public class RecycleBinServiceImpl implements RecycleBinService {

    private final ShortLinkActualRemoteService shortLinkActualRemoteService;
    private final GroupMapper groupMapper;

    @Override
    public Result<Page<ShortLinkPageRespDTO>> pageRecycleBinShortLink(ShortLinkRecycleBinPageReqDTO requestParam) {
        // 已删分组的 gid 一并纳入查询：删除分组时组内短链接已移入回收站，回收站页面仍需可见、可彻底删除
        LambdaQueryWrapper<GroupDO> queryWrapper = Wrappers.lambdaQuery(GroupDO.class)
                .eq(GroupDO::getUsername, UserContext.getUsername());
        List<GroupDO> groupDOList = groupMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(groupDOList)) {
            throw new ServiceException("用户无分组信息");
        }
        requestParam.setGidList(groupDOList.stream().map(GroupDO::getGid).toList());
        return shortLinkActualRemoteService.pageRecycleBinShortLink(requestParam.getGidList(), requestParam.getCurrent(), requestParam.getSize());
    }

    @Override
    public void recoverRecycleBin(RecycleBinRecoverReqDTO requestParam) {
        // 恢复支持选择目标分组，缺省恢复回原分组；校验对象为目标分组
        String targetGid = StrUtil.blankToDefault(requestParam.getTargetGid(), requestParam.getGid());
        // 恢复要求目标分组仍存在：短链接若恢复进已删除的分组，将重新变成不可见但仍可访问的幽灵数据
        LambdaQueryWrapper<GroupDO> queryWrapper = Wrappers.lambdaQuery(GroupDO.class)
                .eq(GroupDO::getUsername, UserContext.getUsername())
                .eq(GroupDO::getGid, targetGid)
                .eq(GroupDO::getDelFlag, 0);
        Long groupCount = groupMapper.selectCount(queryWrapper);
        if (groupCount == null || groupCount == 0) {
            throw new ClientException("目标分组不存在或已被删除，无法恢复该短链接");
        }
        shortLinkActualRemoteService.recoverRecycleBin(requestParam);
    }
}
