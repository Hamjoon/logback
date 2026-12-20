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
            public String convert(Object event) {
                // Simple implementation sufficient for the test
                return "converted";
            }
        };

        // Before start() the converter must not be marked as started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Invoke start() – this should set the internal started flag to true
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Calling start() again must leave the started flag true (idempotent behaviour)
        converter.start();
        assertTrue("Converter should remain started after a second start()", converter.isStarted());
    }
}
