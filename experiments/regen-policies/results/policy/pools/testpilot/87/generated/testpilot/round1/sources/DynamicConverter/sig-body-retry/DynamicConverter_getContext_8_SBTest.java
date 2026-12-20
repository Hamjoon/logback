package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link DynamicConverter#getContext()}.
 */
public class DynamicConverter_getContext_8_SBTest {

    @Test
    public void testGetContext() throws Exception {
        // Create a real DynamicConverter instance (anonymous subclass because it's abstract)
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test
                return null;
            }
        };

        // Mock Context and ContextAwareBase
        Context mockContext = Mockito.mock(Context.class);
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);
        Mockito.when(mockCab.getContext()).thenReturn(mockContext);

        // Use reflection to replace the protected 'cab' field inside DynamicConverter
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Invoke getContext() and verify it returns the mocked Context
        Context returnedContext = converter.getContext();
        assertSame(
                "DynamicConverter#getContext() should return the Context supplied by its internal ContextAwareBase",
                mockContext,
                returnedContext);
    }
}
