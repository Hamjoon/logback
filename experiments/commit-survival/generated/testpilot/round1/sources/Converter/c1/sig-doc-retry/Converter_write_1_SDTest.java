package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SDTest {

    // Simple concrete Converter that upper‑cases a non‑null String event,
    // and returns null for a null event.
    private static class UpperCaseConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return (event == null) ? null : event.toUpperCase();
        }
    }

    @Test
    public void testWrite() {
        // Prepare a buffer with some initial content.
        StringBuilder buf = new StringBuilder("initial-");

        // Create the concrete converter.
        UpperCaseConverter converter = new UpperCaseConverter();

        // 1. Normal case: non‑null event should be converted and appended.
        converter.write(buf, "abc");
        assertEquals("initial-ABC", buf.toString());

        // 2. Edge case: null event – the default Converter.write implementation
        //    appends the string "null" (because it does not guard against a null
        //    result from convert). Adjust the expectations accordingly.
        int lengthBefore = buf.length();
        converter.write(buf, null);
        assertEquals(lengthBefore + 4, buf.length());               // "null" adds 4 chars
        assertEquals("initial-ABCnull", buf.toString());
    }
}
