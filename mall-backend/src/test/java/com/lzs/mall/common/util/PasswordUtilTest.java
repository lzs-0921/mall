package com.lzs.mall.common.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordUtilTest {

    @Test
    void encode_should_return_bcrypt_hash() {
        String hash = PasswordUtil.encode("123456");
        assertThat(hash).startsWith("$2a$").hasSizeGreaterThan(50);
    }

    @Test
    void matches_returns_true_for_correct_password() {
        String hash = PasswordUtil.encode("hello");
        assertThat(PasswordUtil.matches("hello", hash)).isTrue();
    }

    @Test
    void matches_returns_false_for_wrong_password() {
        String hash = PasswordUtil.encode("hello");
        assertThat(PasswordUtil.matches("world", hash)).isFalse();
    }

    @Test
    void same_password_produces_different_hashes() {
        assertThat(PasswordUtil.encode("x")).isNotEqualTo(PasswordUtil.encode("x"));
    }
}
