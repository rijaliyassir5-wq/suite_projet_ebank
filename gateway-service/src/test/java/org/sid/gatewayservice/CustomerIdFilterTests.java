package org.sid.gatewayservice;

import org.junit.jupiter.api.Test;
import org.sid.gatewayservice.security.CustomerIdFilter;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Principal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/** Every request below carries a forged X-Customer-Id of 99. */
class CustomerIdFilterTests {

    private final AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();

    @Test
    void aClientIsTiedToTheCustomerInTheirToken() {
        filter(true, user("CLIENT", 1L));
        assertThat(forwardedCustomerIds()).containsExactly("1");
    }

    @Test
    void anAdviserIsNotRestricted() {
        filter(true, user("CONSEILLER", null));
        assertThat(forwardedCustomerIds()).isEmpty();
    }

    @Test
    void aClientWithoutACustomerIsRefused() {
        MockServerWebExchange exchange = filter(true, user("CLIENT", null));
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(forwarded.get()).isNull();
    }

    @Test
    void aForgedHeaderIsRemovedInDemoModeToo() {
        filter(false, null);
        assertThat(forwardedCustomerIds()).isEmpty();
    }

    private List<String> forwardedCustomerIds() {
        return forwarded.get().getRequest().getHeaders().getOrEmpty("X-Customer-Id");
    }

    private MockServerWebExchange filter(boolean secured, Principal principal) {
        var builder = MockServerWebExchange.builder(
                MockServerHttpRequest.get("/credit-service/credits").header("x-customer-id", "99"));
        if (principal != null) {
            builder.principal(principal);
        }
        MockServerWebExchange exchange = builder.build();
        new CustomerIdFilter(secured).filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();
        return exchange;
    }

    private Principal user(String role, Long customerId) {
        Jwt.Builder jwt = Jwt.withTokenValue("token").header("alg", "none").subject("someone");
        if (customerId != null) {
            jwt.claim("customerId", customerId);
        }
        return new JwtAuthenticationToken(jwt.build(), List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }
}
