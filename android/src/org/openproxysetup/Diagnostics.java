package org.openproxysetup;

import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import android.os.SystemClock;

final class Diagnostics {
    static String probe(String address) {
        HttpsURLConnection c = null;
        long start = SystemClock.elapsedRealtime();
        try {
            c = (HttpsURLConnection)new URL(address).openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            c.setUseCaches(false);
            c.setRequestMethod("HEAD");
            int code = c.getResponseCode();
            if (code < 100) return "响应异常";
            return "HTTPS 已连接 · " + (SystemClock.elapsedRealtime()-start) + " ms\n证书有效 · HTTP " + code
                    + (code >= 400 ? "（请检查访问限制或服务状态）" : "");
        } catch (javax.net.ssl.SSLException e) { return "TLS 失败，请检查证书和系统时间"; }
        catch (java.net.UnknownHostException e) { return "解析失败，请检查 DNS"; }
        catch (Exception e) { return "连接失败，请检查网络或代理"; }
        finally { if(c!=null)c.disconnect(); }
    }

    static String advice(String reason,int phase) {
        if(reason.contains("429")) return "请求过于频繁，请稍后重试。";
        if(reason.contains("401") || reason.contains("403")) return "请核对授权账户和对应服务的写入权限。";
        if(reason.contains("冲突")) return "请核对同名 CNAME、A 和 AAAA 记录。";
        if(reason.contains("超时") || reason.contains("连接")) return "请检查网络后继续原部署。";
        if(phase==2)return "请检查 KV 配额与权限。";
        if(phase==3)return "请在 Pages 控制台查看发布日志。";
        if(phase==4)return "请核对域名和 DNSHE 凭据后重试。";
        return "请核对账户或重新授权。";
    }
}
