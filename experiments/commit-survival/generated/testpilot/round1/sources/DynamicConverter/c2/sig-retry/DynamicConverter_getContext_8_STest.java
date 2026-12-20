package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link DynamicConverter#getContext()} and {@link DynamicConverter#setContext(Context)}.
 *
 * The original test failed because the anonymous subclass attempted to override
 * {@code convert(E)} with a weaker (protected) access level. The method in the
 * superclass is {@code public}, so the override must also be {@code public}.
 */
public class DynamicConverter_getContext_8_STest {

    @Test
    public void testGetContext() {
        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Concrete implementation of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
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
