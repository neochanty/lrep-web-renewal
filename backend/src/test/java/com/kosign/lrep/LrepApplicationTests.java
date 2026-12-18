package com.kosign.lrep;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/** The application starts with the S1-02 configuration. */
@SpringBootTest
class LrepApplicationTests {

    @Autowired
    ApplicationContext context;

    @Value("${server.address}")
    String address;

    @Value("${server.error.include-stacktrace}")
    String stacktrace;

    @Value("${management.endpoints.web.exposure.include}")
    String exposed;

    @Test
    void startsBoundToLoopbackWithHealthOnly() {
        assertThat(context.getBean(com.kosign.lrep.process.ProcessGateway.class)).isNotNull();
        assertThat(address).isEqualTo("127.0.0.1");
        assertThat(stacktrace).isEqualTo("never");
        assertThat(exposed).isEqualTo("health");
    }

    @Test
    void mainMethodIsPresent() throws NoSuchMethodException {
        assertThat(LrepApplication.class.getMethod("main", String[].class)).isNotNull();
    }
}
