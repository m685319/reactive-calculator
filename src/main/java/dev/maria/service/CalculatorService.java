package dev.maria.service;

import reactor.core.publisher.Flux;

public interface CalculatorService {

    Flux<String> calculate(int count, boolean ordered);

}
