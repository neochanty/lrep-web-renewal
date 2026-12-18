package com.kosign.lrep.web;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;

/** Registers the request guard and checks the bind address at start-up (REQ-NF-SEC-001). */
@Configuration(proxyBeanMethods = false)
public class WebGuardConfig {

    /**
     * The legacy guards API routes only (pages are not guarded there); the renewal also guards the actuator.
     * Highest precedence, so nothing else sees a refused request.
     */
    @Bean
    FilterRegistrationBean<LoopbackRequestFilter> loopbackRequestFilter() {
        FilterRegistrationBean<LoopbackRequestFilter> reg = new FilterRegistrationBean<>(new LoopbackRequestFilter());
        reg.addUrlPatterns("/api/*", "/actuator/*");
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE);
        reg.setName("loopbackRequestFilter");
        return reg;
    }

    @Bean
    LoopbackBindingGuard loopbackBindingGuard(Environment env) {
        LoopbackBindingGuard guard = new LoopbackBindingGuard();
        guard.verify(env.getProperty("server.address"));
        return guard;
    }
}
