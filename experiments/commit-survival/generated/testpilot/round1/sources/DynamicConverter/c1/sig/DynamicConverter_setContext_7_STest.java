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
        // Arrange: create a mock Context and a concrete DynamicConverter instance
        Context firstContext = Mockito.mock(Context.class);
        Context secondContext = Mockito.mock(Context.class);

        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                // simple stub implementation – not relevant for this test
                return null;
            }
        };

        // Pre‑condition: the converter should have no context initially
        assertNull("Context should be null before setContext is called", converter.getContext());

        // Act: set the first context
        converter.setContext(firstContext);

        // Assert: the stored context must be the one we supplied
        assertSame("Converter should retain the first context set", firstContext, converter.getContext());

        // Act: replace it with a second context
        converter.setContext(secondContext);

        // Assert: the stored context must now be the second one
        assertSame("Converter should retain the most recently set context", secondContext, converter.getContext());

        // Verify that setContext does not interact with the Context objects (no side‑effects)
        Mockito.verifyNoInteractions(firstContext, secondContext);
    }
}
