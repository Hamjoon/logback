package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBDTest {

    @Test
    public void testWrite() {
        // Create a concrete Converter that simply prefixes the event string.
        Converter<String> converter = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "converted:" + event;
            }
        };

        // Initialise a StringBuilder with some existing content.
        StringBuilder sb = new StringBuilder("prefix-");

        // Invoke the method under test.
        converter.write(sb, "myEvent");

        // Verify that the converter appended the expected text.
        assertEquals("prefix-converted:myEvent", sb.toString());
    }
}
