package dev.smilevgamer.shortlink.project.toolkit;

import cn.hutool.core.util.StrUtil;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URL;
import java.util.Arrays;

/**
 * URL 抓取安全工具：服务端按用户提供的 URL 抓取标题 / 图标前的 SSRF 防护。
 *
 * <p>防护规则：仅放行 http/https 协议、默认端口（80/443）、无 userinfo 的公网地址；主机名经 DNS 解析后逐一校验，
 * 命中环回 / 私网 / 链路本地 / CGNAT / 保留地址段一律拒绝；抓取过程关闭自动重定向并逐跳重新校验，防止公网页面经 302 跳向内网。</p>
 *
 * <p>局限：校验与连接是两次独立解析，理论上存在 DNS Rebinding 窗口；当前单机部署、无内网元数据服务的形态下风险可接受。</p>
 */
public final class UrlSecurityUtil {

    private static final int MAX_REDIRECT = 3;
    private static final int FETCH_TIMEOUT_MILLIS = 5000;

    private UrlSecurityUtil() {
    }

    /**
     * 判断 URL 是否为允许服务端抓取的公网 http(s) 地址
     */
    public static boolean isSafeFetchUrl(String rawUrl) {
        try {
            URL url = new URL(rawUrl);
            // 仅放行 http/https，杜绝 file:、ftp: 等协议
            if (!StrUtil.equalsAnyIgnoreCase(url.getProtocol(), "http", "https")) {
                return false;
            }
            // 仅放行默认端口，防止借标题 / 图标抓取探测内网服务端口
            int port = url.getPort();
            if (port != -1 && port != 80 && port != 443) {
                return false;
            }
            // 带 userinfo 的地址（如 http://user@host）直接拒绝，防混淆绕过
            if (StrUtil.isNotBlank(url.getUserInfo())) {
                return false;
            }
            String host = url.getHost();
            if (StrUtil.isBlank(host)) {
                return false;
            }
            // 主机名（含十进制 / 八进制等特殊 IP 写法）解析出的全部地址都必须是公网地址
            InetAddress[] addresses = InetAddress.getAllByName(host);
            return Arrays.stream(addresses).allMatch(UrlSecurityUtil::isPublicAddress);
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * 判断地址是否为公网地址：环回 / 私网 / 链路本地 / 唯一本地 / CGNAT / 组播 / 保留段均视为非公网
     */
    public static boolean isPublicAddress(InetAddress address) {
        if (address == null) {
            return false;
        }
        if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isMulticastAddress()) {
            return false;
        }
        byte[] bytes = address.getAddress();
        if (address instanceof Inet4Address) {
            return isPublicV4(bytes);
        }
        if (address instanceof Inet6Address) {
            // 唯一本地地址 fc00::/7
            if ((bytes[0] & 0xFE) == 0xFC) {
                return false;
            }
            // IPv4 映射地址 ::ffff:a.b.c.d，按内嵌 IPv4 再判
            boolean v4Mapped = bytes[0] == 0 && bytes[1] == 0 && bytes[2] == 0 && bytes[3] == 0
                    && bytes[4] == 0 && bytes[5] == 0 && bytes[6] == 0 && bytes[7] == 0
                    && bytes[8] == 0 && bytes[9] == 0 && (bytes[10] & 0xFF) == 0xFF && (bytes[11] & 0xFF) == 0xFF;
            if (v4Mapped) {
                return isPublicV4(Arrays.copyOfRange(bytes, 12, 16));
            }
        }
        return true;
    }

    /**
     * 安全抓取页面文档：抓取前校验，重定向逐跳重新校验，仅最终 200 视为成功
     */
    public static Document fetchDocument(String url) throws IOException {
        String currentUrl = url;
        for (int hop = 0; hop <= MAX_REDIRECT; hop++) {
            if (!isSafeFetchUrl(currentUrl)) {
                throw new IOException("目标地址不在允许抓取范围内");
            }
            Connection.Response response = Jsoup.connect(currentUrl)
                    .followRedirects(false)
                    .timeout(FETCH_TIMEOUT_MILLIS)
                    .execute();
            int statusCode = response.statusCode();
            if (statusCode >= 300 && statusCode < 400) {
                String location = response.header("Location");
                if (StrUtil.isBlank(location)) {
                    throw new IOException("重定向响应缺少 Location 头");
                }
                currentUrl = new URL(new URL(currentUrl), location).toString();
                continue;
            }
            if (statusCode == HttpURLConnection.HTTP_OK) {
                return response.parse();
            }
            throw new IOException("目标站点响应异常，状态码：" + statusCode);
        }
        throw new IOException("重定向次数超出上限");
    }

    private static boolean isPublicV4(byte[] bytes) {
        int first = bytes[0] & 0xFF;
        int second = bytes[1] & 0xFF;
        // 0.0.0.0/8、10.0.0.0/8、127.0.0.0/8 与保留段 240.0.0.0/4
        if (first == 0 || first == 10 || first == 127 || first >= 240) {
            return false;
        }
        // CGNAT 100.64.0.0/10
        if (first == 100 && (second & 0xC0) == 64) {
            return false;
        }
        // 链路本地 169.254.0.0/16
        if (first == 169 && second == 254) {
            return false;
        }
        // 私网 172.16.0.0/12
        if (first == 172 && (second & 0xF0) == 16) {
            return false;
        }
        // 私网 192.168.0.0/16
        return !(first == 192 && second == 168);
    }
}
