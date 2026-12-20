package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#setContext(Context)}.
 */
public class DynamicConverter_setContext_7_STest {

    @Test
    public void testSetContext() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                // Simple pass‑through implementation for testing purposes
                return event;
            }
        };

        // Initially the context should be null
        assertNull("Context should be null before setContext is called", converter.getContext());

        // First mock context
        Context firstContext = Mockito.mock(Context.class);
        converter.setContext(firstContext);
        assertSame("Context should be set to the first mock", firstContext, converter.getContext());

        // Second mock context – verify that the context can be replaced
        Context secondContext = Mockito.mock(Context.class);
        converter.setContext(secondContext);
        assertSame("Context should be replaced with the second mock", secondContext, converter.getContext());
    }
}
