package dev.maria.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CalculationConfig {

    @NotBlank
    private String function1;

    @NotBlank
    private String function2;

    @Min(1)
    private int interval;

}
