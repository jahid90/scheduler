package io.jahiduls.scheduler.handlers;

import io.jahiduls.scheduler.config.RestCallScheduleRouter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class RestCallScheduleHandlerTest {

    private RestCallScheduleHandler handler;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        handler = new RestCallScheduleHandler();
        RouterFunction<ServerResponse> router = new RestCallScheduleRouter().routes(handler);
        webTestClient = WebTestClient.bindToRouterFunction(router).build();
    }

    @Test
    void getAllScheduledRestCallsReturnsOkAndPlainText() {
        MockServerRequest request = MockServerRequest.builder().build();

        StepVerifier.create(handler.getAllScheduledRestCalls(request))
                .assertNext(response -> {
                    assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.headers().getContentType()).isEqualTo(MediaType.TEXT_PLAIN);
                })
                .verifyComplete();
    }

    @Test
    void routerServesScheduledRestCallsForTextPlain() {
        webTestClient.get()
                .uri("/schedule/rest")
                .accept(MediaType.TEXT_PLAIN)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class).isEqualTo("All the scheduled rest calls!");
    }

    @Test
    void routerRejectsUnsupportedAcceptHeader() {
        webTestClient.get()
                .uri("/schedule/rest")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void routerReturnsNotFoundForUnknownRoute() {
        webTestClient.get()
                .uri("/schedule/unknown")
                .accept(MediaType.TEXT_PLAIN)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void routerReturnsNotFoundForPostMethod() {
        webTestClient.post()
                .uri("/schedule/rest")
                .accept(MediaType.TEXT_PLAIN)
                .exchange()
                .expectStatus().isNotFound();
    }
}
