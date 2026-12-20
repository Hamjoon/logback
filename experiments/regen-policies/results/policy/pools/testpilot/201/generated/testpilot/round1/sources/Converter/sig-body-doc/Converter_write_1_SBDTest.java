package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_write_1_SBDTest {

    @Test
    public void testWrite() {
        // Arrange: a StringBuilder with some initial content
        StringBuilder sb = new StringBuilder("initial-");

        // A concrete Converter that simply appends "-converted" to the event string
        Converter<String> converter = new Converter<String>() {
            @Override
            protected String convert(String event) {
                // The conversion logic we want to verify is used by write()
                return event + "-converted";
            }
        };

        // Act: invoke the method under test
        converter.write(sb, "myEvent");

        // Assert: the StringBuilder should contain the original content plus the conversion result
        assertEquals("initial-myEvent-converted", sb.toString());
    }
}
