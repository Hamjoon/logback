package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#getContext()}.
 */
public class DynamicConverter_getContext_8_STest {

    /**
     * Verifies that {@code getContext()} returns the {@link Context} that was
     * previously set via {@code setContext(Context)} and that the default
     * value is {@code null} before any context is assigned.
     */
    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Initially the context should be null.
        assertNull("Context should be null before being set", converter.getContext());

        // Mock a Context and assign it to the converter.
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);

        // The getter must return the exact same instance that was set.
        assertSame("getContext() should return the Context that was set", mockContext, converter.getContext());
    }
}
