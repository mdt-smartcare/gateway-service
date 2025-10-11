package org.mdl.smartcare.gateway.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;

class JwtValidationFilterTest {

    private JwtValidationFilter jwtValidationFilter;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtValidationFilter = new JwtValidationFilter();
        jwtUtil = Mockito.mock(JwtUtil.class);
        ReflectionTestUtils.setField(jwtValidationFilter, "jwtUtil", jwtUtil);
    }

    @Test
    void optionsRequestsBypassJwtValidation() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.options("/secured").build()
        );
        GatewayFilterChain chain = Mockito.mock(GatewayFilterChain.class);
        Mockito.when(chain.filter(exchange)).thenReturn(Mono.empty());

        GatewayFilter filter = jwtValidationFilter.apply(new JwtValidationFilter.Config());
        filter.filter(exchange, chain).block();

        Mockito.verify(chain).filter(exchange);
        Mockito.verifyNoInteractions(jwtUtil);
    }
}

