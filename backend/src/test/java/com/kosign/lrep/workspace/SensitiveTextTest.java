package com.kosign.lrep.workspace;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** ADR-002 SC-02: the log masking pattern. */
class SensitiveTextTest {

    @Test
    void emailAddressesAreMasked() {
        assertThat(SensitiveText.mask("by kim.minji+x@kosign.co.kr and lee@example.com"))
                .isEqualTo("by <e-mail> and <e-mail>");
    }

    @Test
    void otherTextIsKept() {
        assertThat(SensitiveText.mask("docs/DEC-001.md @mention a@b")).isEqualTo("docs/DEC-001.md @mention a@b");
        assertThat(SensitiveText.mask(null)).isNull();
    }
}
