package ru.simis.summary;

import java.util.Arrays;

/** Immutable statistics for a non-empty list of numbers. */
public record NumberSummary(int count, double sum, double min, double max, double average) {
    public static NumberSummary of(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Укажите хотя бы одно число");
        }
        double sum = 0;
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Допускаются только конечные числа");
            }
            sum += value;
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        return new NumberSummary(values.length, sum, min, max, sum / values.length);
    }

    public String toJson() {
        return String.format(java.util.Locale.ROOT,
                "{\"count\":%d,\"sum\":%s,\"min\":%s,\"max\":%s,\"average\":%s}",
                count, sum, min, max, average);
    }

    @Override
    public String toString() {
        return toJson();
    }
}
