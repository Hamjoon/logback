package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// ch.qos.logback.core.pattern.DynamicConverter
// public boolean isStarted()
public class DynamicConverter_isStarted_3_STest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @Test
    public void testIsStarted() {
        // Arrange: create a mock Context and a concrete converter instance
        Context mockContext = Mockito.mock(Context.class);
        TestConverter converter = new TestConverter();

        // Act & Assert: initially the converter must not be started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start the converter
        converter.setContext(mockContext);
        converter.start();

        // Verify that isStarted() now returns true
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter
        converter.stop();

        // Verify that isStarted() returns false again
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
