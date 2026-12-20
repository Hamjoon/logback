package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                // Simple stub implementation – not used in this test.
                return null;
            }
        };

        // Verify the converter is not started initially.
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Invoke the method under test.
        converter.start();

        // Verify that the started flag has been set to true.
        assertTrue("Converter should be started after start() is called", converter.isStarted());
    }
}
