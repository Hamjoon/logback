package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBDTest {

    /**
     * Simple concrete Converter that returns the upper‑cased representation
     * of the supplied event (or the literal string "null" for a null event).
     */
    private static class UpperCaseConverter extends Converter<String> {
        @Override
        protected String convert(String event) {
            return event == null ? "null" : event.toUpperCase();
        }
    }

    @Test
    public void testWrite() {
        // 1️⃣ Verify that write appends the converted value to a non‑empty buffer.
        StringBuilder sb = new StringBuilder("start-");
        Converter<String> converter = new UpperCaseConverter();
        converter.write(sb, "hello");
        assertEquals("start-HELLO", sb.toString());

        // 2️⃣ Verify that write works with an empty buffer.
        StringBuilder sbEmpty = new StringBuilder();
        converter.write(sbEmpty, "world");
        assertEquals("WORLD", sbEmpty.toString());

        // 3️⃣ Verify behaviour when the event is null (our converter returns "null").
        converter.write(sbEmpty, null);
        assertEquals("WORLDnull", sbEmpty.toString());
    }
}
