package dev.maria.controller;

import dev.maria.service.CalculatorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(CalculatorController.class)
class CalculatorControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CalculatorService calculatorService;

    @Test
    void givenValidRequest_whenCalculateCalled_thenStreamsResults() {
        // Given
        when(calculatorService.calculate(3, false)).thenReturn(Flux.just("r1", "r2", "r3"));
        // When
        Flux<String> response = webTestClient.get()
                .uri("/api/calculate?count=3")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(String.class)
                .getResponseBody();
        // Then
        StepVerifier.create(response)
                .expectNext("r1", "r2", "r3")
                .verifyComplete();
    }

    @Test
    void givenDefaultParameters_whenCalculateCalled_thenUsesDefaults() {
        // Given
        when(calculatorService.calculate(10, false)).thenReturn(Flux.just("default"));
        // When
        webTestClient.get()
                .uri("/api/calculate")
                .exchange();
        // Then
        verify(calculatorService).calculate(10, false);
    }

    @Test
    void givenInvalidCount_whenCalculateCalled_thenReturnsBadRequest() {
        // Given and When and Then
        webTestClient.get()
                .uri("/api/calculate?count=0")
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void givenOrderedRequest_whenCalculateCalled_thenDelegatesCorrectly() {
        // Given
        when(calculatorService.calculate(5, true)).thenReturn(Flux.just("ordered"));
        // When
        webTestClient.get()
                .uri("/api/calculate?count=5&ordered=true")
                .exchange();
        // Then
        verify(calculatorService).calculate(5, true);
    }

}
