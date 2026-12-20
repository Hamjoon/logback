package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DynamicConverter_setContext_7_SBTest {

    @Test
    public void testSetContext() {
        // Arrange: create a mock Context and a concrete DynamicConverter instance
        Context mockContext = Mockito.mock(Context.class);
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            protected String convert(Object event) {
                return null; // no conversion needed for this test
            }
        };

        // Pre‑condition: the converter should have no context initially
        assertNull(((ContextAware) converter).getContext());

        // Act: set a non‑null context
        converter.setContext(mockContext);

        // Assert: the context is correctly delegated to the internal ContextAwareBase
        assertSame("Context should be set on the converter via its ContextAwareBase",
                mockContext, ((ContextAware) converter).getContext());

        // Act: set a null context
        converter.setContext(null);

        // Assert: the context should now be null
        assertNull("Context should be cleared when null is passed", ((ContextAware) converter).getContext());
    }
}
