package dev.maria.formatter.impl;

import dev.maria.model.FunctionExecutionResult;
import dev.maria.formatter.ResultStreamFormatter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class CsvResultStreamFormatter implements ResultStreamFormatter {

    private static final String STATUS_OK = "0";

    @Override
    public String formatUnordered(FunctionExecutionResult r) {
        return r.hasError() ? csv(r.iteration(), r.functionNumber(), escape(r.error()))
                : csv(r.iteration(), r.functionNumber(), r.result(), r.executionTimeMs());
    }

    @Override
    public String formatOrdered(int iteration, FunctionExecutionResult r1, FunctionExecutionResult r2) {
        return csv(iteration, resolveValue(r1), r1.executionTimeMs(), STATUS_OK, resolveValue(r2), r2.executionTimeMs(), STATUS_OK);
    }

    private String resolveValue(FunctionExecutionResult r) {
        return r.hasError() ? escape(r.error()) : String.valueOf(r.result());
    }

    private String csv(Object... values) {
        return Arrays.stream(values)
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.contains(",") ? "\"" + value + "\"" : value;
    }

}
