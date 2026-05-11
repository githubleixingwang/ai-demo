package com.ai.demo.util;

import org.jasypt.encryption.StringEncryptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link JasyptUtil} 单元测试。
 */
class JasyptUtilTest {

    private StringEncryptor stringEncryptor;
    private JasyptUtil jasyptUtil;

    @BeforeEach
    void setUp() {
        stringEncryptor = mock(StringEncryptor.class);
        jasyptUtil = new JasyptUtil();
        // 通过反射注入 mock 的 StringEncryptor
        try {
            java.lang.reflect.Field field = JasyptUtil.class.getDeclaredField("stringEncryptor");
            field.setAccessible(true);
            field.set(jasyptUtil, stringEncryptor);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ========== encrypt ==========

    @Test
    void encrypt_shouldWrapWithEncPrefix() {
        when(stringEncryptor.encrypt("hello")).thenReturn("abc123");

        String result = jasyptUtil.encrypt("hello");

        assertEquals("ENC(abc123)", result);
        verify(stringEncryptor).encrypt("hello");
    }

    @Test
    void encrypt_shouldReturnNull_whenInputIsNull() {
        String result = jasyptUtil.encrypt(null);
        assertNull(result);
    }

    @Test
    void encrypt_shouldReturnEmpty_whenInputIsEmpty() {
        String result = jasyptUtil.encrypt("");
        assertEquals("", result);
    }

    // ========== decrypt ==========

    @Test
    void decrypt_shouldRemoveEncPrefixAndDecrypt() {
        when(stringEncryptor.decrypt("abc123")).thenReturn("hello");

        String result = jasyptUtil.decrypt("ENC(abc123)");

        assertEquals("hello", result);
        verify(stringEncryptor).decrypt("abc123");
    }

    @Test
    void decrypt_shouldReturnPlainText_whenNoEncPrefix() {
        String result = jasyptUtil.decrypt("plain-text");

        assertEquals("plain-text", result);
        verifyNoInteractions(stringEncryptor);
    }

    @Test
    void decrypt_shouldReturnNull_whenInputIsNull() {
        String result = jasyptUtil.decrypt(null);
        assertNull(result);
    }

    @Test
    void decrypt_shouldReturnEmpty_whenInputIsEmpty() {
        String result = jasyptUtil.decrypt("");
        assertEquals("", result);
    }

    @Test
    void decrypt_shouldTrimAndRemoveEncPrefix() {
        when(stringEncryptor.decrypt("abc123")).thenReturn("hello");

        String result = jasyptUtil.decrypt("  ENC(abc123)  ");

        assertEquals("hello", result);
        verify(stringEncryptor).decrypt("abc123");
    }
}
