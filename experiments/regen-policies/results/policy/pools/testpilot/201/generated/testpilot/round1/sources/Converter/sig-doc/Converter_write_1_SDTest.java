package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SDTest {

    @Test
    public void testWrite() {
        // Converter that simply returns the event string
        Converter<String> echoConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return event;
            }
        };

        StringBuilder sb1 = new StringBuilder("prefix-");
        echoConverter.write(sb1, "value");
        assertEquals("prefix-value", sb1.toString());

        // Converter that returns null (should leave the buffer unchanged)
        Converter<String> nullConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return null;
            }
        };

        StringBuilder sb2 = new StringBuilder("start");
        nullConverter.write(sb2, "anything");
        assertEquals("start", sb2.toString());
    }
}
