package dev.maria.executor;

import dev.maria.executor.impl.JavaScriptFunctionExecutor;
import dev.maria.model.FunctionExecutionResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = JavaScriptFunctionExecutor.class)
class JavaScriptFunctionExecutorTest {

    @Autowired
    private JavaScriptFunctionExecutor executor;

    @Test
    void givenValidFunction_whenExecuted_thenReturnsComputedResult() {
        // Given
        String function = "(x) => x * x";
        int iteration = 2;
        int functionNumber = 1;
        // When
        Mono<FunctionExecutionResult> resultMono = executor.execute(function, iteration, functionNumber);
        // Then
        StepVerifier.create(resultMono).assertNext(result -> {
            assertFalse(result.hasError());
            assertEquals(4.0, result.result());
        }).verifyComplete();
    }

    @Test
    void givenInvalidJavaScript_whenExecuted_thenReturnsErrorResult() {
        // Given
        String invalidFunction = "(x) => { invalid syntax }";
        // When
        Mono<FunctionExecutionResult> resultMono = executor.execute(invalidFunction, 2, 1);
        // Then
        StepVerifier.create(resultMono).assertNext(result -> {
            assertTrue(result.hasError());
            assertNull(result.result());
        }).verifyComplete();
    }

    @Test
    void givenNonNumericReturn_whenExecuted_thenResultIsNull() {
        // Given
        String functionReturningString = "(x) => 'hello'";
        // When
        Mono<FunctionExecutionResult> resultMono = executor.execute(functionReturningString, 2, 1);
        // Then
        StepVerifier.create(resultMono).assertNext(result -> {
            assertTrue(result.hasError());
            assertNull(result.result());
        }).verifyComplete();
    }

    @Test
    void givenExecutableFunction_whenExecuted_thenExecutionTimeIsRecorded() {
        // Given
        String function = "(x) => x + 10";
        // When
        Mono<FunctionExecutionResult> resultMono = executor.execute(function, 5, 2);
        // Then
        StepVerifier.create(resultMono).assertNext(result -> assertTrue(result.executionTimeMs() >= 0)).verifyComplete();
    }

}
