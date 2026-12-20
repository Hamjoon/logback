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
    public void testSetContextOnceAndRejectSecondSet() {
        // Arrange: create two mock Context instances and a concrete DynamicConverter
        Context firstContext = Mockito.mock(Context.class);
        Context secondContext = Mockito.mock(Context.class);

        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                // Stub implementation – not relevant for this test
                return null;
            }
        };

        // Pre‑condition: the converter should have no context initially
        assertNull("Context should be null before setContext is called", converter.getContext());

        // Act: set the first context
        converter.setContext(firstContext);

        // Assert: the stored context must be the one we supplied
        assertSame("Converter should retain the first context set", firstContext, converter.getContext());

        // Act & Assert: attempting to set a second context must fail with IllegalStateException
        try {
            converter.setContext(secondContext);
            fail("Expected IllegalStateException when setting a second context");
        } catch (IllegalStateException e) {
            // expected exception – verify the message matches the implementation
            assertEquals("Context has been already set", e.getMessage());
        }

        // The context should still be the first one after the failed second set
        assertSame("Converter should still retain the original context after failed second set",
                firstContext, converter.getContext());

        // Verify that setContext does not interact with the Context objects (no side‑effects)
        Mockito.verifyNoInteractions(firstContext, secondContext);
    }
}
