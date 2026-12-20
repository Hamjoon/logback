package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DynamicConverter_getContext_8_STest {

    @Test
    public void testGetContext() {
        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Concrete implementation of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            protected String convert(Object event) {
                // No conversion needed for this test
                return null;
            }
        };

        // Initially, the context should be null
        assertNull("Context should be null before it is set", converter.getContext());

        // Set the mock context
        converter.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the context that was set", mockContext, converter.getContext());
    }
}
