package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#getContext()}.
 */
public class DynamicConverter_getContext_8_SBTest {

    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            protected String convert(Object event) {
                // Simple stub implementation – not used in this test
                return "";
            }
        };

        // Before any context is set, getContext() should return null
        assertNull("Context should be null before being set", converter.getContext());

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Set the mocked context on the converter
        converter.setContext(mockContext);

        // After setting, getContext() must return the same instance that was set
        assertSame("getContext() should return the context that was set", mockContext, converter.getContext());
    }
}
