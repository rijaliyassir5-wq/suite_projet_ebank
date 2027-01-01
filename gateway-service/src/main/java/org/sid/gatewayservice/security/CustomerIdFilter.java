package org.sid.gatewayservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Principal;
import java.util.Optional;

/**
 * Tells the services which customer a CLIENT is, through the X-Customer-Id header, so they only
 * return that customer's data. An adviser gets no header, which means "no restriction". A header
 * sent by the caller is always removed.
 */
@Component
public class CustomerIdFilter implements GlobalFilter {

    private static final String HEADER = "X-Customer-Id";

    private final boolean securityEnabled;

    public CustomerIdFilter(@Value("${ebank.security.enabled:false}") boolean securityEnabled) {
        this.securityEnabled = securityEnabled;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return exchange.getPrincipal()
                .map(Optional::of)
                .defaultIfEmpty(Optional.empty())
                .flatMap(principal -> {
                    if (!securityEnabled || isConseiller(principal)) {
                        return chain.filter(withCustomerId(exchange, null));
                    }
                    Object customerId = customerId(principal);
                    if (customerId == null) {
                        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                        return exchange.getResponse().setComplete();
                    }
                    return chain.filter(withCustomerId(exchange, customerId.toString()));
                });
    }

    private static ServerWebExchange withCustomerId(ServerWebExchange exchange, String customerId) {
        return exchange.mutate().request(request -> request.headers(headers -> {
            headers.remove(HEADER);
            if (customerId != null) {
                headers.set(HEADER, customerId);
            }
        })).build();
    }

    private static boolean isConseiller(Optional<Principal> principal) {
        return principal.orElse(null) instanceof JwtAuthenticationToken token
                && token.getAuthorities().stream().anyMatch(a -> "ROLE_CONSEILLER".equals(a.getAuthority()));
    }

    private static Object customerId(Optional<Principal> principal) {
        return principal.orElse(null) instanceof JwtAuthenticationToken token
                ? token.getTokenAttributes().get("customerId") : null;
    }
}
