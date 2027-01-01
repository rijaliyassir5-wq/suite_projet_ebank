package org.sid.gatewayservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.config.GlobalCorsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${ebank.security.enabled:false}")
    private boolean securityEnabled;

    @Bean
    SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http, GlobalCorsProperties corsProperties) {
        http.csrf(ServerHttpSecurity.CsrfSpec::disable);
        if (!securityEnabled) {
            http.authorizeExchange(ex -> ex.anyExchange().permitAll());
            return http.build();
        }
        // Security answers 401/403 before the gateway adds its CORS headers, so it needs them too.
        UrlBasedCorsConfigurationSource cors = new UrlBasedCorsConfigurationSource();
        cors.setCorsConfigurations(corsProperties.getCorsConfigurations());
        http.cors(c -> c.configurationSource(cors));
        http.authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        // Internal endpoints: MCP tools skip the role checks below, H2 exposes the database.
                        .pathMatchers("/*/mcp/**", "/*/h2-console/**").denyAll()
                        // All a CLIENT may do. CustomerIdFilter limits it to their own data.
                        .pathMatchers(HttpMethod.GET, "/ebank-service/accounts/**", "/credit-service/credits/**")
                                .hasAnyRole("CLIENT", "CONSEILLER")
                        .pathMatchers(HttpMethod.POST, "/credit-service/credits").hasAnyRole("CLIENT", "CONSEILLER")
                        .anyExchange().hasRole("CONSEILLER"))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakRealmRoleConverter())));
        return http.build();
    }
}
