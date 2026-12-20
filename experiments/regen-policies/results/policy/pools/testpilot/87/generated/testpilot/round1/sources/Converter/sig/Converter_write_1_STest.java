package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_STest {

    // Simple concrete implementation of the abstract Converter for testing purposes.
    private static class TestConverter extends Converter<String> {
        private final String conversionResult;

        TestConverter(String conversionResult) {
            this.conversionResult = conversionResult;
        }

        @Override
        protected String convert(String event) {
            // Ignore the event; just return the preset result.
            return conversionResult;
        }
    }

    @Test
    public void testWrite() {
        // Scenario 1: convert() returns a non‑null string – it should be appended.
        StringBuilder sb1 = new StringBuilder("prefix-");
        Converter<String> conv1 = new TestConverter("value");
        conv1.write(sb1, "anyEvent");
        assertEquals("prefix-value", sb1.toString());

        // Scenario 2: convert() returns null – the buffer must remain unchanged.
        StringBuilder sb2 = new StringBuilder("start-");
        Converter<String> conv2 = new TestConverter(null);
        conv2.write(sb2, "anyEvent");
        assertEquals("start-", sb2.toString());
    }
}
