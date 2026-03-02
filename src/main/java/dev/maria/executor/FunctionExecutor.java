package dev.maria.executor;

import dev.maria.model.FunctionExecutionResult;
import reactor.core.publisher.Mono;

public interface FunctionExecutor {

    Mono<FunctionExecutionResult> execute(String functionCode, int iteration, int functionNumber);

}
