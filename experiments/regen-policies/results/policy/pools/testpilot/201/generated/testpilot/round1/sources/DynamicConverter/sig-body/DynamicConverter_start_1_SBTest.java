package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete implementation of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test
                return null;
            }
        };

        // Before start, the converter should not be marked as started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Invoke the start method under test
        converter.start();

        // After start, the converter must report that it is started
        assertTrue("Converter should be started after calling start()", converter.isStarted());
    }
}
