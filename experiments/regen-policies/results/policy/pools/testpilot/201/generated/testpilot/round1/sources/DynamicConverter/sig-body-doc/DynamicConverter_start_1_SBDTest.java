package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link DynamicConverter#start()} method.
 */
public class DynamicConverter_start_1_SBDTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            protected Object convert(Object event) {
                // No conversion logic needed for this test.
                return null;
            }
        };

        // Before start() the component must not be marked as started.
        assertFalse("Converter should be not started before start()", converter.isStarted());

        // Provide a mock Context to avoid NPEs if the implementation accesses it.
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        // Invoke the method under test.
        converter.start();

        // After start() the started flag must be true.
        assertTrue("Converter should be started after start()", converter.isStarted());
    }
}
