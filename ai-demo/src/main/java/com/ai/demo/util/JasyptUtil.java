package com.ai.demo.util;

import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Jasypt 加解密工具类。
 * <p>
 * 提供明文与密文之间的转换能力：
 * <ul>
 *   <li>{@link #encrypt(String)} — 明文 → ENC(密文)</li>
 *   <li>{@link #decrypt(String)} — ENC(密文) → 明文</li>
 * </ul>
 * 加密后的密文可直接用于 application.yml，格式为 {@code ENC(xxx)}。
 * <p>
 * <b>使用示例：</b>
 * <pre>
 *   // 加密
 *   String cipher = JasyptUtil.encrypt("my-password");
 *   // 输出：ENC(AbCdEfGhIjKlMnOpQrStUvWxYz==)
 *
 *   // 解密
 *   String plain = JasyptUtil.decrypt("ENC(AbCdEfGhIjKlMnOpQrStUvWxYz==)");
 *   // 输出：my-password
 * </pre>
 */
@Component
public class JasyptUtil {

    @Autowired
    private  StringEncryptor stringEncryptor;


    /**
     * 将明文加密为 ENC(...) 格式的密文。
     *
     * @param plainText 明文
     * @return ENC(密文)
     */
    public  String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        return "ENC(" + stringEncryptor.encrypt(plainText) + ")";
    }

    /**
     * 将 ENC(...) 格式的密文解密为明文。
     *
     * @param cipherText ENC(密文)
     * @return 明文
     */
    public  String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            return cipherText;
        }
        String trimmed = cipherText.trim();
        if (trimmed.startsWith("ENC(") && trimmed.endsWith(")")) {
            String inner = trimmed.substring(4, trimmed.length() - 1);
            return stringEncryptor.decrypt(inner);
        }
        // 如果不是 ENC(...) 格式，直接返回原值
        return cipherText;
    }

}
