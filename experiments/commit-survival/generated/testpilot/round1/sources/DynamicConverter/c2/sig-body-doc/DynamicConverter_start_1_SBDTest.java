package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_start_1_SBDTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            protected String convert(Object event) {
                // Simple stub implementation – not relevant for the start() test
                return null;
            }
        };

        // Before start() the converter must not be marked as started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Invoke the method under test
        converter.start();

        // After start() the started flag must be true
        assertTrue("Converter should be started after calling start()", converter.isStarted());

        // Re‑invoking start() must leave the state unchanged (still started)
        converter.start();
        assertTrue("Converter should remain started after a second start()", converter.isStarted());
    }
}
