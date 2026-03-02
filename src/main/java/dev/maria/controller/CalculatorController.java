package dev.maria.controller;

import dev.maria.service.CalculatorService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Validated
@RequiredArgsConstructor
@RequestMapping("/api")
@RestController
public class CalculatorController {

    private final CalculatorService calculatorService;

    @GetMapping(value = "/calculate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> calculate(@Min(value = 1, message = "Count must be greater than or equal to 1")
                                  @Max(value = 100_000, message = "Count must be less than or equal to 100,000")
                                  @RequestParam(defaultValue = "10") int count,
                                  @RequestParam(defaultValue = "false") boolean ordered) {
        return calculatorService.calculate(count, ordered);
    }

}
