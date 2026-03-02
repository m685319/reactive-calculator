package dev.maria.service;

import dev.maria.config.CalculationConfigLoader;
import dev.maria.executor.FunctionExecutor;
import dev.maria.formatter.ResultStreamFormatter;
import dev.maria.model.CalculationConfig;
import dev.maria.model.FunctionExecutionResult;
import dev.maria.service.impl.CalculatorServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = CalculatorServiceImpl.class)
class CalculatorServiceTest {

    @Autowired
    private CalculatorServiceImpl calculatorService;

    @MockitoBean
    private CalculationConfigLoader calculationConfigLoader;

    @MockitoBean
    private FunctionExecutor functionExecutor;

    @MockitoBean
    private ResultStreamFormatter resultStreamFormatter;

    @Test
    void givenUnorderedExecution_whenCalculateCalled_thenStreamsAllResults() {
        // Given
        CalculationConfig config = new CalculationConfig("(x)=>x*x", "(x)=>x+10", 1);
        when(calculationConfigLoader.getConfig()).thenReturn(config);
        when(functionExecutor.execute(anyString(), anyInt(), anyInt())).thenReturn(Mono.just(FunctionExecutionResult.success(0, 1, 4.0, 1)));
        when(resultStreamFormatter.formatUnordered(any())).thenReturn("formatted");
        // When
        Flux<String> result = calculatorService.calculate(5, false);
        // Then
        StepVerifier.create(result).expectNextCount(10).verifyComplete();
    }

    @Test
    void givenOrderedExecution_whenCalculateCalled_thenEmitsOrderedResults() {
        // Given
        CalculationConfig config = new CalculationConfig("(x)=>x*x", "(x)=>x+10", 1);
        when(calculationConfigLoader.getConfig()).thenReturn(config);
        when(functionExecutor.execute(anyString(), anyInt(), anyInt())).thenReturn(Mono.just(FunctionExecutionResult.success(1, 1, 1.0, 1)));
        when(resultStreamFormatter.formatOrdered(anyInt(), any(), any())).thenReturn("ordered");
        // When
        Flux<String> result = calculatorService.calculate(3, true);
        // Then
        StepVerifier.create(result).expectNextCount(3).verifyComplete();
    }

    @Test
    void givenExecutorFailure_whenCalculateCalled_thenStreamContinues() {
        // Given
        CalculationConfig config = new CalculationConfig("(x)=>x*x", "(x)=>x+10", 1);
        when(calculationConfigLoader.getConfig()).thenReturn(config);
        when(functionExecutor.execute(anyString(), anyInt(), anyInt())).thenReturn(Mono.just(FunctionExecutionResult.error(1, 1, 1, "execution error")));
        when(resultStreamFormatter.formatUnordered(any())).thenReturn("error");
        // When
        Flux<String> result = calculatorService.calculate(2, false);
        // Then
        StepVerifier.create(result).expectNextCount(4).verifyComplete();
    }

}