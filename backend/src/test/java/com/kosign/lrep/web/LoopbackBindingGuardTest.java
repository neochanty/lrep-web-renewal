package com.kosign.lrep.web;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.env.MockEnvironment;

/** The server refuses to start on anything but loopback (REQ-NF-SEC-001). */
class LoopbackBindingGuardTest {

    private final LoopbackBindingGuard guard = new LoopbackBindingGuard();

    @ParameterizedTest
    @ValueSource(strings = {"127.0.0.1", "127.0.0.2", "::1", "[::1]"})
    void loopbackAddressesAreAccepted(String address) {
        assertThatCode(() -> guard.verify(address)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "0.0.0.0", "::", "192.168.1.5", "10.0.0.1", "localhost", "evil.example", "999.1.1.1"})
    void anythingElseStopsTheStart(String address) {
        assertThatThrownBy(() -> guard.verify(address)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void configurationChecksServerAddress() {
        WebGuardConfig config = new WebGuardConfig();
        assertThatThrownBy(() -> config.loopbackBindingGuard(new MockEnvironment().withProperty("server.address", "0.0.0.0")))
                .isInstanceOf(IllegalStateException.class);
        assertThatCode(() -> config.loopbackBindingGuard(new MockEnvironment().withProperty("server.address", "127.0.0.1")))
                .doesNotThrowAnyException();
    }
}
