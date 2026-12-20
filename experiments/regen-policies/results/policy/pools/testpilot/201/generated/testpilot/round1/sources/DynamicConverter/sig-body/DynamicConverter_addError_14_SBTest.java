package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests that {@link DynamicConverter#addError(String)} correctly delegates to its internal
 * {@link ContextAwareBase} instance.
 */
public class DynamicConverter_addError_14_SBTest {

    /**
     * Verifies that calling {@code addError} on a {@link DynamicConverter} results in a call to
     * {@code addError} on the internal {@code ContextAwareBase} (field name {@code cab}).
     */
    @Test
    public void testAddError() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // Replace the private 'cab' field with a Mockito mock.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);
        cabField.set(converter, mockCab);

        // The message we will pass to addError.
        String errorMessage = "test error message";

        // Invoke the method under test.
        converter.addError(errorMessage);

        // Verify that the mock's addError method was called exactly once with the same message.
        verify(mockCab, times(1)).addError(errorMessage);
    }
}
