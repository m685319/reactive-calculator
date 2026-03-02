package dev.maria.service.impl;

import dev.maria.config.CalculationConfigLoader;
import dev.maria.executor.FunctionExecutor;
import dev.maria.model.CalculationConfig;
import dev.maria.model.FunctionExecutionResult;
import dev.maria.service.CalculatorService;
import dev.maria.formatter.ResultStreamFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RequiredArgsConstructor
@Service
public class CalculatorServiceImpl implements CalculatorService {

    private final CalculationConfigLoader calculationConfigLoader;
    private final FunctionExecutor functionExecutor;
    private final ResultStreamFormatter resultStreamFormatter;

    public Flux<String> calculate(int count, boolean ordered) {
        CalculationConfig calculatorConfig = calculationConfigLoader.getConfig();
        Flux<Long> iterations = Flux.interval(Duration.ZERO, Duration.ofMillis(calculatorConfig.getInterval()))
                                        .take(count);
        return ordered ? executeOrdered(iterations, calculatorConfig) : executeUnordered(iterations, calculatorConfig);
    }

    private Flux<String> executeOrdered(Flux<Long> iterations, CalculationConfig calculatorConfig) {
        return iterations.concatMap(i -> executeAndFormatOrdered(calculatorConfig, i));
    }

    private Flux<String> executeAndFormatOrdered(CalculationConfig config, Long index) {
        int iteration = index.intValue();
        return Mono.zip(functionExecutor.execute(config.getFunction1(), iteration, 1), functionExecutor.execute(config.getFunction2(), iteration, 2))
                .map(tuple -> resultStreamFormatter.formatOrdered(iteration, tuple.getT1(), tuple.getT2()))
                .flux();
    }

    private Flux<String> executeUnordered(Flux<Long> iterations, CalculationConfig calculatorConfig) {
        return iterations.flatMap(i -> executeFunctions(calculatorConfig, i))
                .map(resultStreamFormatter::formatUnordered);
    }

    private Flux<FunctionExecutionResult> executeFunctions(CalculationConfig calculatorConfig, Long index) {
        int iteration = index.intValue();
        Mono<FunctionExecutionResult> f1 = functionExecutor.execute(calculatorConfig.getFunction1(), iteration, 1);
        Mono<FunctionExecutionResult> f2 = functionExecutor.execute(calculatorConfig.getFunction2(), iteration, 2);
        return Flux.merge(f1, f2);
    }

}
