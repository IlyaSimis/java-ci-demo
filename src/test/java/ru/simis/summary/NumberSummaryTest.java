package ru.simis.summary;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NumberSummaryTest {
    @Test
    void calculatesAllStatistics() {
        NumberSummary result = NumberSummary.of(new double[]{2, 4, 8, 16});
        assertEquals(4, result.count());
        assertEquals(30, result.sum());
        assertEquals(2, result.min());
        assertEquals(16, result.max());
        assertEquals(7.5, result.average());
    }

    @Test
    void supportsNegativeAndFractionalValues() {
        NumberSummary result = NumberSummary.of(new double[]{-2.5, 0, 2.5});
        assertEquals(0, result.sum());
        assertEquals(-2.5, result.min());
        assertEquals(2.5, result.max());
        assertEquals(0, result.average());
    }

    @Test
    void rejectsEmptyInput() {
        assertThrows(IllegalArgumentException.class, () -> NumberSummary.of(new double[0]));
    }

    @Test
    void rejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException.class,
                () -> NumberSummary.of(new double[]{1, Double.NaN}));
    }

    @Test
    void serializesToJson() {
        assertEquals("{\"count\":2,\"sum\":3.0,\"min\":1.0,\"max\":2.0,\"average\":1.5}",
                NumberSummary.of(new double[]{1, 2}).toJson());
    }
}
