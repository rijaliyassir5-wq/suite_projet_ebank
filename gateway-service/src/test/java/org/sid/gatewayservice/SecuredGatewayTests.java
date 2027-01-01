package org.sid.gatewayservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

/** No service is running behind the gateway here, so an allowed call ends in 404 instead of 401/403. */
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "ebank.security.enabled=true",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost/unused"})
@AutoConfigureWebTestClient
class SecuredGatewayTests {

    @Autowired WebTestClient web;

    @Test
    void anonymousCallsAreRefused() {
        web.get().uri("/credit-service/credits").exchange().expectStatus().isUnauthorized();
    }

    /** Without these headers the browser hides the status, and the site cannot tell what went wrong. */
    @Test
    void refusalsCarryCorsHeaders() {
        web.get().uri("http://localhost:9999/credit-service/credits").header("Origin", "http://localhost:4200").exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().exists("Access-Control-Allow-Origin");
    }

    @ParameterizedTest
    @CsvSource({
            "GET,  /credit-service/credits,                     404, 404",
            "POST, /credit-service/credits,                     404, 404",
            "PUT,  /credit-service/credits/1/approve,           403, 404",
            "GET,  /ebank-service/accounts,                     404, 404",
            "POST, /ebank-service/accounts,                     403, 404",
            "GET,  /customer-service/customers,                 403, 404",
            "GET,  /credit-service/actuator/env,                403, 404",
            "PUT,  /credit-service/credits/1/reject,            403, 404",
            "GET,  /analytics-service/api/analytics/dashboard,  403, 404",
            "GET,  /ebank-bot/chat?query=approuve,              403, 404",
            "POST, /credit-service/mcp,                         403, 403",
            "GET,  /credit-service/h2-console/login.do,         403, 403"
    })
    void rolesAreEnforced(String method, String uri, int client, int conseiller) {
        call(method, uri, "CLIENT").expectStatus().isEqualTo(client);
        call(method, uri, "CONSEILLER").expectStatus().isEqualTo(conseiller);
    }

    private WebTestClient.ResponseSpec call(String method, String uri, String role) {
        return web.mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_" + role)))
                .method(HttpMethod.valueOf(method)).uri(uri).exchange();
    }
}
