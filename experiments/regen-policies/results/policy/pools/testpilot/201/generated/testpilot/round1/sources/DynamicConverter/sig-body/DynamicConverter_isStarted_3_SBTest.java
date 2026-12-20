package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_isStarted_3_SBTest {

    // Minimal concrete implementation of DynamicConverter for testing purposes
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // conversion logic is irrelevant for this test
        }
    }

    @Test
    public void testIsStarted() {
        // Arrange: create a converter instance
        TestConverter converter = new TestConverter();

        // By default the converter should not be started
        assertFalse("Converter should be not started initially", converter.isStarted());

        // Act: start the converter
        converter.start();

        // Assert: after start() the converter reports started
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Act: stop the converter
        converter.stop();

        // Assert: after stop() the converter reports not started again
        assertFalse("Converter should be not started after stop()", converter.isStarted());
    }
}
