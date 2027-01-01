package org.sid.gatewayservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${ebank.security.enabled:false}")
    private boolean securityEnabled;

    @Bean
    SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http.csrf(ServerHttpSecurity.CsrfSpec::disable);
        if (!securityEnabled) {
            http.authorizeExchange(ex -> ex.anyExchange().permitAll());
            return http.build();
        }
        http.authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        // Internal endpoints: MCP tools skip the role checks below, H2 exposes the database.
                        .pathMatchers("/*/mcp/**", "/*/h2-console/**").denyAll()
                        .pathMatchers("/analytics-service/**").hasRole("CONSEILLER")
                        // The assistant can read every customer and approve credits.
                        .pathMatchers("/ebank-bot/**").hasRole("CONSEILLER")
                        .pathMatchers(HttpMethod.PUT, "/credit-service/credits/*/approve").hasRole("CONSEILLER")
                        .pathMatchers(HttpMethod.PUT, "/credit-service/credits/*/reject").hasRole("CONSEILLER")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakRealmRoleConverter())));
        return http.build();
    }
}
