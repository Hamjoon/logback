package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract DynamicConverter
        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            protected String convert(String event) {
                // Simple pass‑through implementation; the actual conversion logic is irrelevant for this test
                return event;
            }
        };

        // 1. Before start() the converter must report not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // 2. After start() the converter must report started
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // 3. After stop() the converter must report not started again
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
