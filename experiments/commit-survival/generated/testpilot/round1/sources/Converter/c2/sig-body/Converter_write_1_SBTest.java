package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBTest {

    @Test
    public void testWrite() {
        // Create a concrete Converter that simply prefixes the event string.
        Converter<String> converter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return "converted:" + event;
            }
        };

        StringBuilder sb = new StringBuilder("prefix-");
        converter.write(sb, "myEvent");

        // The write method should have appended the result of convert(event).
        assertEquals("prefix-converted:myEvent", sb.toString());
    }
}
