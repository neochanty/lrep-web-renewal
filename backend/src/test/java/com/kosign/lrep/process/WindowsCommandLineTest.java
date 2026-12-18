package com.kosign.lrep.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The Microsoft C runtime quoting, checked on every OS (the real round trip runs in ProcessGatewayTest on Windows). */
class WindowsCommandLineTest {

    @Test
    void plainArgumentsStayAsTheyAre() {
        assertThat(WindowsCommandLine.quote("status")).isEqualTo("status");
        assertThat(WindowsCommandLine.quote("C:\\dir\\file")).isEqualTo("C:\\dir\\file");
    }

    @Test
    void spacesQuotesAndBackslashesAreEscaped() {
        assertThat(WindowsCommandLine.quote("")).isEqualTo("\"\"");
        assertThat(WindowsCommandLine.quote("a b")).isEqualTo("\"a b\"");
        assertThat(WindowsCommandLine.quote("say \"hi\"")).isEqualTo("\"say \\\"hi\\\"\"");
        assertThat(WindowsCommandLine.quote("dir\\ x\\")).isEqualTo("\"dir\\ x\\\\\"");
        assertThat(WindowsCommandLine.quote("x\\\"y")).isEqualTo("\"x\\\\\\\"y\"");
    }

    @Test
    void otherSystemsGetTheListUnchanged() {
        List<String> cmd = List.of("git", "a b", "say \"hi\"");
        assertThat(WindowsCommandLine.prepare(cmd, false)).isSameAs(cmd);
    }

    @Test
    void windowsQuotesEveryArgumentButNotTheExecutable() {
        assertThat(WindowsCommandLine.prepare(List.of("C:\\Program Files\\x.exe", "a b", "c"), true))
                .containsExactly("C:\\Program Files\\x.exe", "\"a b\"", "c");
    }

    @Test
    void batchFilesRefuseCmdMetacharacters() {
        assertThat(WindowsCommandLine.prepare(List.of("lrep.cmd", "status", "--ws"), true))
                .containsExactly("lrep.cmd", "status", "--ws");
        for (String bad : List.of("a&b", "a|b", "a>b", "a<b", "a^b", "%PATH%", "a!b", "\"x\"", "a\nb")) {
            assertThatThrownBy(() -> WindowsCommandLine.prepare(List.of("tool.BAT", bad), true))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
