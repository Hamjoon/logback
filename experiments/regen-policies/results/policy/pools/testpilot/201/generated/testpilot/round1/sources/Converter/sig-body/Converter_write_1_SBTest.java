package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBTest {

    @Test
    public void testWrite() {
        // A simple concrete Converter that returns the event's toString()
        // (or null if the event itself is null).
        class TestConverter extends Converter<Object> {
            @Override
            protected String convert(Object event) {
                return event == null ? null : event.toString();
            }
        }

        TestConverter converter = new TestConverter();

        // ---- Normal (non‑null) event ----
        StringBuilder sb = new StringBuilder("prefix-");
        String event = "value";
        converter.write(sb, event);
        assertEquals("prefix-value", sb.toString());

        // ---- Null event (append \"null\") ----
        StringBuilder sbNull = new StringBuilder();
        converter.write(sbNull, null);
        assertEquals("null", sbNull.toString());
    }
}
