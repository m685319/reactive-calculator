package dev.maria.executor.impl;

import dev.maria.executor.FunctionExecutor;
import dev.maria.model.FunctionExecutionResult;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
public class JavaScriptFunctionExecutor implements FunctionExecutor {

    private static final Duration EXECUTION_TIMEOUT = Duration.ofSeconds(5);

    @Override
    public Mono<FunctionExecutionResult> execute(String functionCode, int iteration, int functionNumber) {
        return Mono.fromCallable(() -> executeFunction(functionCode, iteration, functionNumber))
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(EXECUTION_TIMEOUT)
                .onErrorResume(ex -> Mono.just(timeoutResult(iteration, functionNumber, ex)));
    }

    private FunctionExecutionResult executeFunction(String functionCode, int iteration, int functionNumber) {
        long start = System.nanoTime();
        try (Context context = Context.newBuilder("js")
                .allowHostAccess(HostAccess.NONE)
                .allowHostClassLookup(s -> false)
                .allowIO(false).allowCreateThread(false)
                .build()) {
            Value function = context.eval("js", "(" + functionCode + ")");
            Value result = function.execute(iteration);
            long time = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            Double value = null;
            if (result.fitsInDouble()) {
                value = result.asDouble();
            }
            return FunctionExecutionResult.success(iteration, functionNumber, value, time);
        } catch (Exception ex) {
            long time = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            return FunctionExecutionResult.error(iteration, functionNumber, time, "Error: " + ex.getMessage());
        }
    }

    private FunctionExecutionResult timeoutResult(int iteration, int functionNumber, Throwable ex) {
        return FunctionExecutionResult.error(iteration, functionNumber, EXECUTION_TIMEOUT.toNanos(), "Execution timeout: " + ex.getMessage());
    }

}
