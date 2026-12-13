package com.insight.base.auth.common.util;

import com.insight.utils.Util;
import com.insight.utils.common.Base64Encryptor;
import com.insight.utils.pojo.base.BusinessException;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * @author 宣炳刚
 * @date 2025/8/23
 * @remark 学科网接口参数加密工具。保持 AES/ECB/PKCS5Padding + 原始字符串密钥的既有协议，
 * 不再使用 utils 中已移除的 AesUtil。
 */
public final class AesUtil {

    private static final String CIPHER = "AES/ECB/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";

    private AesUtil() {
    }

    /**
     * AES加密
     *
     * @param content 明文
     * @param key     密钥
     * @return Base64编码的密文
     */
    public static String aesEncrypt(String content, String key) {
        if (Util.isEmpty(content)) {
            return "";
        }

        try {
            var cipher = Cipher.getInstance(CIPHER);
            var secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), KEY_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            var bytes = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64Encryptor.encode(bytes);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }
}
