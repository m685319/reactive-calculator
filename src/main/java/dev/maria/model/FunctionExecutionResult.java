package dev.maria.model;

public record FunctionExecutionResult(int iteration, int functionNumber, Double result, long executionTimeMs,
                                      String error) {

    public static FunctionExecutionResult success(int iteration, int functionNumber, double result, long time) {
        return new FunctionExecutionResult(iteration, functionNumber, result, time, null);
    }

    public static FunctionExecutionResult error(int iteration, int functionNumber, long time, String error) {
        return new FunctionExecutionResult(iteration, functionNumber, null, time, error);
    }

    public boolean hasError() {
        return error != null;
    }

}
