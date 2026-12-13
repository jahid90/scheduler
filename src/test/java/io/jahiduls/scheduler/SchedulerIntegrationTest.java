package io.jahiduls.scheduler;

import io.jahiduls.scheduler.handlers.RestCallScheduleHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SchedulerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private RestCallScheduleHandler handler;

    @Autowired
    private RouterFunction<ServerResponse> routes;

    @Test
    void contextProvidesHandlerAndRouterBeans() {
        assertThat(handler).isNotNull();
        assertThat(routes).isNotNull();
    }

    @Test
    void getScheduledRestCallsEndpointReturnsExpectedBody() {
        webTestClient.get()
                .uri("/schedule/rest")
                .accept(MediaType.TEXT_PLAIN)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class).isEqualTo("All the scheduled rest calls!");
    }

    @Test
    void unknownEndpointReturnsNotFound() {
        webTestClient.get()
                .uri("/does-not-exist")
                .accept(MediaType.TEXT_PLAIN)
                .exchange()
                .expectStatus().isNotFound();
    }
}
