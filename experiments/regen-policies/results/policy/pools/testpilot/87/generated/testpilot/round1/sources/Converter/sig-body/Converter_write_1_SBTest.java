package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBTest {

    @Test
    public void testWrite() {
        // Create a concrete Converter that returns a predictable string
        Converter<String> converter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                return "converted:" + event;
            }
        };

        StringBuilder sb = new StringBuilder();
        converter.write(sb, "myEvent");

        // Verify that write appends the result of convert()
        assertEquals("converted:myEvent", sb.toString());
    }
}
