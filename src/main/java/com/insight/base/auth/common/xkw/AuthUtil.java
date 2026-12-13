package com.insight.base.auth.common.xkw;

import com.insight.base.auth.common.dto.CallbackDto;
import com.insight.utils.EnvUtil;
import com.insight.utils.Json;
import com.insight.utils.Util;
import com.insight.utils.common.ContextHolder;
import com.insight.utils.http.HttpClient;
import com.insight.utils.pojo.base.BusinessException;
import com.insight.utils.redis.HashOps;

import java.util.SortedMap;
import java.util.TreeMap;

/**
 * @author 宣炳刚
 * @date 2025/8/23
 * @remark 学科网Auth模块通用工具类
 */
public class AuthUtil {

    /**
     * 读取学科网相关配置
     *
     * @param key 配置Key
     * @return 配置值
     */
    private static String getEnv(String key) {
        return ContextHolder.getContext().getBean(EnvUtil.class).getValue(key);
    }

    /**
     * 获取组卷网URL
     *
     * @param dto 回调参数
     * @return 组卷网URL
     */
    public static String getZjseUrl(CallbackDto dto) {
        var params = new TreeMap<String, Object>();
        params.put("_m", "https://bk.huixue-bao.com");
        params.put("_n", getEnv("xkw.redirectUri"));
        params.put("_callbackmode", 1);
        params.put("_pmm", 1);
        params.put("_openid", dto.getAuthId());

        var url = dto.getService();
        if ("https://zjse.xkw.com".equals(url)) {
            var subjectId = dto.getSubjectId();
            if (subjectId != null) {
                var path = HashOps.get("xkw:path", subjectId);
                if (Util.isNotEmpty(path)) {
                    url = url + "/" + path + "/zj0";
                }
            }
        }

        return HttpClient.buildUrl(url, params);
    }

    /**
     * 获取学科网授权URL
     *
     * @param dto 回调参数
     * @return 授权URL
     */
    public static String getAuthUrl(CallbackDto dto) {
        dto.setAppSecret(getEnv("xkw.appSecret"));
        var redirectUrl = getEnv("xkw.redirectUri") + "?service=" + dto.getService();
        var subjectId = dto.getSubjectId();
        if (subjectId != null){
            redirectUrl += "&subject_id=" + subjectId;
        }

        var params = new TreeMap<String, Object>();
        params.put("client_id", getEnv("xkw.appKey"));
        params.put("extra", dto.getExtra());
        params.put("open_id", dto.getOpenId());
        params.put("redirect_uri", redirectUrl);
        params.put("service", dto.getService());
        params.put("timespan", dto.getTimespan());

        var signature = generateSignature(params);
        params.put("signature", signature);

        var url = getEnv("xkw.authUrl") + "/oauth2/authorize";
        return HttpClient.buildUrl(url, params);
    }

    /**
     * 获取学科网OpenId
     *
     * @param code 授权码
     * @return OpenId
     */
    public static String getOpenId(String code) {
        var token = getAccessToken(code);
        return getProfile(token);
    }

    /**
     * 获取学科网AccessToken
     *
     * @param code 授权码
     * @return AccessToken
     */
    private static String getAccessToken(String code) {
        var params = new TreeMap<String, Object>();
        params.put("client_id", getEnv("xkw.appKey"));
        params.put("code", code);
        params.put("redirect_uri", getEnv("xkw.redirectUri"));

        var signature = generateSignature(params);
        params.put("signature", signature);

        var url = HttpClient.buildUrl(getEnv("xkw.authUrl") + "/oauth2/accessToken", params);
        var data = HttpClient.get(url);

        var token = Json.toBean(data, AccessToken.class);
        if (token == null) {
            throw new BusinessException("获取AccessToken失败");
        } else if (Util.isEmpty(token.getToken())) {
            throw new BusinessException("获取AccessToken失败: " + token.getError());
        }

        return token.getToken();
    }

    /**
     * 获取授权用户信息
     *
     * @param token 授权令牌
     * @return OpenId
     */
    private static String getProfile(String token) {
        var url = getEnv("xkw.authUrl") + "/oauth2/profile?access_token=" + token;
        var data = HttpClient.get(url);

        var profile = Json.toBean(data, Profile.class);
        if (profile == null) {
            throw new BusinessException("获取授权用户信息失败");
        } else if (Util.isEmpty(profile.getOpenId())) {
            throw new BusinessException("获取授权用户信息失败: " + profile.getError());
        }

        return profile.getOpenId();
    }

    /**
     * 根据SortMap类型参数和secret获取签名
     *
     * @param param SortMap类型参数
     * @return 签名
     */
    private static String generateSignature(SortedMap<String, Object> param) {
        var sb = new StringBuilder();
        for (var entry : param.entrySet()) {
            sb.append(entry.getValue());
        }

        sb.append(getEnv("xkw.appSecret"));
        return Util.md5(sb.toString());
    }
}
