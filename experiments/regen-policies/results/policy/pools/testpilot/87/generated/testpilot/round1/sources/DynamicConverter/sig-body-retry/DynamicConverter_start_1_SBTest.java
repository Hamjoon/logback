package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_start_1_SBTest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test
            return null;
        }
    }

    @Test
    public void testStart() {
        TestConverter converter = new TestConverter();

        // Before start() the converter must report not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Invoke the method under test
        converter.start();

        // After start() the converter must report started
        assertTrue("Converter should be started after start()", converter.isStarted());
    }
}
