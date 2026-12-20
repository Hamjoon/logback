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

        // First mock context – should be set without problems
        Context firstContext = Mockito.mock(Context.class);
        converter.setContext(firstContext);
        assertSame("Context should be set to the first mock", firstContext, converter.getContext());

        // Second mock context – setting it again must fail with IllegalStateException
        Context secondContext = Mockito.mock(Context.class);
        try {
            converter.setContext(secondContext);
            fail("Expected IllegalStateException when setting context a second time");
        } catch (IllegalStateException e) {
            // expected – verify that the original context is still retained
            assertSame("Original context should remain unchanged after exception",
                       firstContext, converter.getContext());
        }
    }
}
