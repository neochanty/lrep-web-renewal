package com.kosign.lrep.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * The real server, on a real socket: it listens on 127.0.0.1 only and refuses a foreign Host header (TM-001,
 * REQ-NF-SEC-001). Raw HTTP is used because HTTP clients do not let a test choose the Host header.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoopbackBindingIT {

    @LocalServerPort
    int port;

    private String request(String host, String path) throws IOException {
        try (Socket s = new Socket("127.0.0.1", port)) {
            s.setSoTimeout(10_000);
            OutputStream out = s.getOutputStream();
            out.write(("GET " + path + " HTTP/1.1\r\nHost: " + host + "\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            InputStream in = s.getInputStream();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void answersOnLoopback() throws IOException {
        String r = request("127.0.0.1:" + port, "/actuator/health");
        assertThat(r).startsWith("HTTP/1.1 200").contains("{\"status\":\"UP\"}");
    }

    @Test
    void refusesAForeignHostHeader() throws IOException {
        String r = request("evil.example", "/actuator/health");
        assertThat(r).startsWith("HTTP/1.1 403")
                .contains("{\"error\":\"LREP only accepts requests on localhost.\"}")
                .doesNotContain("Exception");
    }

    @Test
    void doesNotListenOnOtherInterfaces() throws IOException {
        Optional<InetAddress> lan = NetworkInterface.networkInterfaces()
                .filter(ni -> {
                    try {
                        return ni.isUp() && !ni.isLoopback();
                    } catch (IOException e) {
                        return false;
                    }
                })
                .flatMap(NetworkInterface::inetAddresses)
                .filter(a -> !a.isLoopbackAddress() && !a.isLinkLocalAddress())
                .findFirst();
        assumeTrue(lan.isPresent(), "this machine has no non-loopback address");
        assertThatThrownBy(() -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(lan.get(), port), 3000);
            }
        }).isInstanceOf(IOException.class);
    }
}
