package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // Simple stub implementation – not used in this test
                return null;
            }
        };

        // Before start() the converter must not be marked as started
        assertFalse("Converter should not be started before calling start()", converter.isStarted());

        // Invoke the method under test
        converter.start();

        // After start() the started flag must be true
        assertTrue("Converter should be started after calling start()", converter.isStarted());
    }
}
