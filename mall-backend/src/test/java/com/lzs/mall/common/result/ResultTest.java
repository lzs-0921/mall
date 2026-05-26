package com.lzs.mall.common.result;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    @Test
    void success_should_return_code_0_and_data() {
        Result<String> r = Result.success("hello");
        assertThat(r.getCode()).isEqualTo(0);
        assertThat(r.getMessage()).isEqualTo("ok");
        assertThat(r.getData()).isEqualTo("hello");
        assertThat(r.getTimestamp()).isNotNull();
    }

    @Test
    void fail_should_use_result_code() {
        Result<Void> r = Result.fail(ResultCode.PARAM_INVALID);
        assertThat(r.getCode()).isEqualTo(40001);
        assertThat(r.getMessage()).isEqualTo(ResultCode.PARAM_INVALID.getMessage());
        assertThat(r.getData()).isNull();
    }

    @Test
    void fail_with_custom_message_should_override() {
        Result<Void> r = Result.fail(ResultCode.PARAM_INVALID, "username is blank");
        assertThat(r.getCode()).isEqualTo(40001);
        assertThat(r.getMessage()).isEqualTo("username is blank");
    }
}
