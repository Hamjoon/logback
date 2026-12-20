package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_STest {

    // Simple concrete Converter for testing purposes
    private static class TestConverter extends Converter<Object> {
        private final String conversionResult;

        TestConverter(String conversionResult) {
            this.conversionResult = conversionResult;
        }

        @Override
        public String convert(Object event) {
            return conversionResult;
        }
    }

    @Test
    public void testWrite() {
        // ---- Scenario 1: convert() returns a non‑null string ----
        TestConverter nonNullConverter = new TestConverter("hello");
        StringBuilder sb1 = new StringBuilder();
        nonNullConverter.write(sb1, new Object()); // event value is irrelevant for this test
        assertEquals("hello", sb1.toString());

        // ---- Scenario 2: convert() returns null (buffer will contain the literal "null") ----
        TestConverter nullConverter = new TestConverter(null);
        StringBuilder sb2 = new StringBuilder("unchanged");
        nullConverter.write(sb2, new Object());
        // The current implementation of Converter.write appends the string "null" when
        // convert() returns null, so we assert that behaviour.
        assertEquals("unchangednull", sb2.toString());
    }
}
