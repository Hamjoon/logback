package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#getContext()}.
 */
public class DynamicConverter_getContext_8_STest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context and a concrete DynamicConverter instance
        Context mockContext = Mockito.mock(Context.class);
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test
                return null;
            }
        };

        // Act & Assert: before a context is set, getContext() should return null
        assertNull("Context should be null before being set", converter.getContext());

        // Set the mock context
        converter.setContext(mockContext);

        // Verify that getContext() now returns the same instance that was set
        assertSame("getContext() should return the context that was set", mockContext, converter.getContext());
    }
}
