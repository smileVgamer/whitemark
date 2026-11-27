package dev.smilevgamer.shortlink.project.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import dev.smilevgamer.shortlink.project.common.biz.user.UserContext;
import dev.smilevgamer.shortlink.project.common.convention.exception.ServiceException;
import dev.smilevgamer.shortlink.project.dao.entity.GroupDO;
import dev.smilevgamer.shortlink.project.dao.entity.ShortLinkDO;
import dev.smilevgamer.shortlink.project.dao.entity.ShortLinkGotoDO;
import dev.smilevgamer.shortlink.project.dao.mapper.LinkGroupMapper;
import dev.smilevgamer.shortlink.project.dao.mapper.ShortLinkGotoMapper;
import dev.smilevgamer.shortlink.project.dao.mapper.ShortLinkMapper;
import dev.smilevgamer.shortlink.project.dto.req.RecycleBinRecoverReqDTO;
import dev.smilevgamer.shortlink.project.dto.req.RecycleBinRemoveReqDTO;
import dev.smilevgamer.shortlink.project.dto.req.RecycleBinSaveGroupReqDTO;
import dev.smilevgamer.shortlink.project.dto.req.RecycleBinSaveReqDTO;
import dev.smilevgamer.shortlink.project.dto.req.ShortLinkRecycleBinPageReqDTO;
import dev.smilevgamer.shortlink.project.dto.resp.ShortLinkPageRespDTO;
import dev.smilevgamer.shortlink.project.service.RecycleBinService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static dev.smilevgamer.shortlink.project.common.constant.RedisKeyConstant.GOTO_IS_NULL_SHORT_LINK_KEY;
import static dev.smilevgamer.shortlink.project.common.constant.RedisKeyConstant.GOTO_SHORT_LINK_KEY;

/**
 * 回收站管理接口实现层

 */
@Service
@RequiredArgsConstructor
public class RecycleBinServiceImpl extends ServiceImpl<ShortLinkMapper, ShortLinkDO> implements RecycleBinService {

    private final LinkGroupMapper linkGroupMapper;
    private final ShortLinkGotoMapper shortLinkGotoMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void saveRecycleBin(RecycleBinSaveReqDTO requestParam) {
        LambdaUpdateWrapper<ShortLinkDO> updateWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                .eq(ShortLinkDO::getFullShortUrl, requestParam.getFullShortUrl())
                .eq(ShortLinkDO::getGid, requestParam.getGid())
                .eq(ShortLinkDO::getEnableStatus, 0)
                .eq(ShortLinkDO::getDelFlag, 0);
        ShortLinkDO shortLinkDO = ShortLinkDO.builder()
                .enableStatus(1)
                .build();
        baseMapper.update(shortLinkDO, updateWrapper);
        stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, requestParam.getFullShortUrl()));
    }

    @Override
    public void saveGroupRecycleBin(RecycleBinSaveGroupReqDTO requestParam) {
        checkGroupBelongToUser(requestParam.getGid());
        LambdaQueryWrapper<ShortLinkDO> queryWrapper = Wrappers.lambdaQuery(ShortLinkDO.class)
                .select(ShortLinkDO::getFullShortUrl)
                .eq(ShortLinkDO::getGid, requestParam.getGid())
                .eq(ShortLinkDO::getEnableStatus, 0)
                .eq(ShortLinkDO::getDelFlag, 0);
        List<ShortLinkDO> shortLinkDOList = baseMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(shortLinkDOList)) {
            return;
        }
        LambdaUpdateWrapper<ShortLinkDO> updateWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                .eq(ShortLinkDO::getGid, requestParam.getGid())
                .eq(ShortLinkDO::getEnableStatus, 0)
                .eq(ShortLinkDO::getDelFlag, 0);
        baseMapper.update(ShortLinkDO.builder().enableStatus(1).build(), updateWrapper);
        // 先查出短链接全集再置回收站态，保证缓存清理覆盖所有受影响短链接；
        // 跳转 GOTO 缓存的值直接为原始链接，缓存命中时不查库直接重定向，必须一并清理，否则移入回收站后短链接仍可访问
        stringRedisTemplate.delete(shortLinkDOList.stream()
                .map(each -> String.format(GOTO_SHORT_LINK_KEY, each.getFullShortUrl()))
                .toList());
    }

    @Override
    public IPage<ShortLinkPageRespDTO> pageShortLink(ShortLinkRecycleBinPageReqDTO requestParam) {
        IPage<ShortLinkDO> resultPage = baseMapper.pageRecycleBinLink(requestParam);
        return resultPage.convert(each -> {
            ShortLinkPageRespDTO result = BeanUtil.toBean(each, ShortLinkPageRespDTO.class);
            result.setDomain("http://" + result.getDomain());
            return result;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverRecycleBin(RecycleBinRecoverReqDTO requestParam) {
        // 目标分组缺省时恢复回短链接当前所在分组
        String targetGid = StrUtil.blankToDefault(requestParam.getTargetGid(), requestParam.getGid());
        checkGroupBelongToUser(targetGid);
        if (StrUtil.equals(targetGid, requestParam.getGid())) {
            LambdaUpdateWrapper<ShortLinkDO> updateWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                    .eq(ShortLinkDO::getFullShortUrl, requestParam.getFullShortUrl())
                    .eq(ShortLinkDO::getGid, requestParam.getGid())
                    .eq(ShortLinkDO::getEnableStatus, 1)
                    .eq(ShortLinkDO::getDelFlag, 0);
            ShortLinkDO shortLinkDO = ShortLinkDO.builder()
                    .enableStatus(0)
                    .build();
            baseMapper.update(shortLinkDO, updateWrapper);
        } else {
            recoverToOtherGroup(requestParam, targetGid);
        }
        // 清理回收站期间跳转探测写入的空值缓存，恢复后短链接跳转立即生效
        stringRedisTemplate.delete(String.format(GOTO_IS_NULL_SHORT_LINK_KEY, requestParam.getFullShortUrl()));
    }

    /**
     * 恢复到其他分组：t_link 以 gid 为分片键，无法原地修改分组归属，
     * 需软删原行并以目标分组重新落库；软删同时腾出 (full_short_url, del_time) 唯一键供新行使用
     */
    private void recoverToOtherGroup(RecycleBinRecoverReqDTO requestParam, String targetGid) {
        LambdaQueryWrapper<ShortLinkDO> queryWrapper = Wrappers.lambdaQuery(ShortLinkDO.class)
                .eq(ShortLinkDO::getFullShortUrl, requestParam.getFullShortUrl())
                .eq(ShortLinkDO::getGid, requestParam.getGid())
                .eq(ShortLinkDO::getEnableStatus, 1)
                .eq(ShortLinkDO::getDelFlag, 0);
        ShortLinkDO shortLinkDO = baseMapper.selectOne(queryWrapper);
        if (shortLinkDO == null) {
            throw new ServiceException("短链接不存在或已不在回收站中");
        }
        LambdaUpdateWrapper<ShortLinkDO> delWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                .eq(ShortLinkDO::getFullShortUrl, requestParam.getFullShortUrl())
                .eq(ShortLinkDO::getGid, requestParam.getGid())
                .eq(ShortLinkDO::getEnableStatus, 1)
                .eq(ShortLinkDO::getDelFlag, 0)
                .eq(ShortLinkDO::getDelTime, 0L);
        ShortLinkDO delShortLinkDO = ShortLinkDO.builder()
                .delTime(System.currentTimeMillis())
                .build();
        delShortLinkDO.setDelFlag(1);
        baseMapper.update(delShortLinkDO, delWrapper);
        ShortLinkDO newShortLinkDO = BeanUtil.toBean(shortLinkDO, ShortLinkDO.class);
        newShortLinkDO.setId(null);
        newShortLinkDO.setGid(targetGid);
        newShortLinkDO.setEnableStatus(0);
        newShortLinkDO.setDelFlag(0);
        newShortLinkDO.setDelTime(0L);
        newShortLinkDO.setUpdateTime(null);
        // 复制原行并改写分组后重新落库，create_time 保留原值体现真实创建时间，update_time 由插入填充器刷新
        baseMapper.insert(newShortLinkDO);
        // t_link_goto 以 full_short_url 为分片键，可直接修改其分组指向
        LambdaUpdateWrapper<ShortLinkGotoDO> gotoWrapper = Wrappers.lambdaUpdate(ShortLinkGotoDO.class)
                .eq(ShortLinkGotoDO::getFullShortUrl, requestParam.getFullShortUrl())
                .eq(ShortLinkGotoDO::getGid, requestParam.getGid());
        shortLinkGotoMapper.update(ShortLinkGotoDO.builder().gid(targetGid).build(), gotoWrapper);
        // 分组归属变化后原有 GOTO 缓存与现库不一致，一并清理待跳转时重建
        stringRedisTemplate.delete(String.format(GOTO_SHORT_LINK_KEY, requestParam.getFullShortUrl()));
    }

    @Override
    public void removeRecycleBin(RecycleBinRemoveReqDTO requestParam) {
        LambdaUpdateWrapper<ShortLinkDO> updateWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                .eq(ShortLinkDO::getFullShortUrl, requestParam.getFullShortUrl())
                .eq(ShortLinkDO::getGid, requestParam.getGid())
                .eq(ShortLinkDO::getEnableStatus, 1)
                .eq(ShortLinkDO::getDelTime, 0L)
                .eq(ShortLinkDO::getDelFlag, 0);
        ShortLinkDO delShortLinkDO = ShortLinkDO.builder()
                .delTime(System.currentTimeMillis())
                .build();
        delShortLinkDO.setDelFlag(1);
        baseMapper.update(delShortLinkDO, updateWrapper);
    }

    private void checkGroupBelongToUser(String gid) {
        String username = Optional.ofNullable(UserContext.getUsername())
                .orElseThrow(() -> new ServiceException("用户未登录"));
        LambdaQueryWrapper<GroupDO> queryWrapper = Wrappers.lambdaQuery(GroupDO.class)
                .eq(GroupDO::getGid, gid)
                .eq(GroupDO::getUsername, username)
                .eq(GroupDO::getDelFlag, 0);
        List<GroupDO> groupDOList = linkGroupMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(groupDOList)) {
            throw new ServiceException("分组不存在或已被删除");
        }
    }
}
