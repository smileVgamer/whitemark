package dev.smilevgamer.shortlink.project.service.impl;

import cn.hutool.core.util.StrUtil;
import dev.smilevgamer.shortlink.project.service.UrlTitleService;
import dev.smilevgamer.shortlink.project.toolkit.UrlSecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

/**
 * URL 标题接口实现层

 */
@Slf4j
@Service
public class UrlTitleServiceImpl implements UrlTitleService {

    private static final String TITLE_FETCH_FAILED = "获取网站标题失败，请手动填写";

    @Override
    public String getTitleByUrl(String url) {
        try {
            Document document = UrlSecurityUtil.fetchDocument(url);
            String title = document.title();
            return StrUtil.isBlank(title) ? TITLE_FETCH_FAILED : title;
        } catch (Exception ex) {
            // 抓取失败不应阻断创建流程，返回占位文案由用户手动填写
            log.warn("获取网站标题失败，URL：{}，原因：{}", url, ex.getMessage());
            return TITLE_FETCH_FAILED;
        }
    }
}
