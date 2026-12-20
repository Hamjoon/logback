package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBTest {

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

        // Converter that returns null (StringBuilder.append(null) yields the literal "null")
        Converter<String> nullConverter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return null;
            }
        };
        StringBuilder sb2 = new StringBuilder();
        nullConverter.write(sb2, "ignored");
        assertEquals("null", sb2.toString());
    }
}
