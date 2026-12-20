package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SDTest {

    @Test
    public void testWrite() {
        // A simple concrete Converter that treats the event as a String.
        Converter<Object> converter = new Converter<Object>() {
            @Override
            protected String convert(Object event) {
                // Return the event cast to String (may be null)
                return (String) event;
            }
        };

        // 1. Normal (non‑null) conversion – the string should be appended.
        StringBuilder sb = new StringBuilder();
        converter.write(sb, "logback");
        assertEquals("logback", sb.toString());

        // 2. Null conversion – write should leave the buffer unchanged.
        sb.setLength(0); // clear the buffer
        converter.write(sb, null);
        assertEquals("", sb.toString());
    }
}
