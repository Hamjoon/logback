package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests that {@link DynamicConverter#addWarn(String, Throwable)} correctly delegates
 * to its internal {@code ContextAwareBase} instance.
 */
public class DynamicConverter_addWarn_13_SBTest {

    /**
     * A minimal concrete subclass of {@link DynamicConverter} so that we can instantiate it.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        // Provide a trivial implementation of the abstract {@code convert} method.
        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
    }

    @Test
    public void testAddWarn() throws Exception {
        // Arrange: create the converter and replace its internal ContextAwareBase (cab) with a mock.
        TestConverter converter = new TestConverter();

        // Obtain the private 'cab' field declared in DynamicConverter.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);

        // Create a mock ContextAwareBase and inject it.
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);
        cabField.set(converter, mockCab);

        // Act: invoke addWarn on the converter.
        String warningMessage = "test warning";
        Throwable cause = new RuntimeException("test cause");
        converter.addWarn(warningMessage, cause);

        // Assert: verify that the mock's addWarn method was called with the same arguments.
        verify(mockCab, times(1)).addWarn(warningMessage, cause);
    }
}
