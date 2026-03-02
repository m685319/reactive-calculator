package dev.maria.formatter;

import dev.maria.model.FunctionExecutionResult;

public interface ResultStreamFormatter {

    String formatUnordered(FunctionExecutionResult result);

    String formatOrdered(int iteration, FunctionExecutionResult r1, FunctionExecutionResult r2);

}
