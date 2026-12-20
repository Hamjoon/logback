package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // simple stub implementation
                return "";
            }
        };

        // Initially the converter should not be started
        assertFalse("Converter should be not started before start()", converter.isStarted());

        // Start the converter and verify the state
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter and verify the state again
        converter.stop();
        assertFalse("Converter should be not started after stop()", converter.isStarted());
    }
}
