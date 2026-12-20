package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBDTest {

    @Test
    public void testWrite() {
        // A simple Converter that upper‑cases the supplied event string.
        Converter<String> upperConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return event == null ? null : event.toUpperCase();
            }
        };

        // Verify that write appends the converted value to the buffer.
        StringBuilder sb = new StringBuilder("prefix-");
        upperConverter.write(sb, "test");
        assertEquals("prefix-TEST", sb.toString());

        // Subsequent calls should continue appending.
        upperConverter.write(sb, "ing");
        assertEquals("prefix-TESTING", sb.toString());

        // A Converter that deliberately returns null.
        Converter<String> nullConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return null;
            }
        };

        // StringBuilder.append(null) yields the literal "null".
        StringBuilder sb2 = new StringBuilder("start");
        nullConverter.write(sb2, "anything");
        assertEquals("startnull", sb2.toString());
    }
}
