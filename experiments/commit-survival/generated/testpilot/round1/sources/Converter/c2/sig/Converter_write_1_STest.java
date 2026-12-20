package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_STest {

    @Test
    public void testWrite() {
        // Converter that simply returns the event string
        Converter<String> echoConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return event;
            }
        };

        StringBuilder sb1 = new StringBuilder();
        echoConverter.write(sb1, "hello");
        assertEquals("hello", sb1.toString());

        // Converter that returns null (should leave the buffer unchanged)
        Converter<String> nullConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return null;
            }
        };

        StringBuilder sb2 = new StringBuilder("prefix");
        nullConverter.write(sb2, "any-event");
        assertEquals("prefix", sb2.toString());
    }
}
