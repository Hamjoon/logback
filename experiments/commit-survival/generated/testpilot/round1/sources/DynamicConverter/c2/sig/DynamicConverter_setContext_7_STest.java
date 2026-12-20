package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DynamicConverter#setContext(Context)}.
 */
public class DynamicConverter_setContext_7_STest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it. The {@code convert} method is irrelevant for this test.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create the objects we need
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        Converter<String> mockInnerConverter = (Converter<String>) Mockito.mock(Converter.class);

        TestDynamicConverter outer = new TestDynamicConverter();

        // Inject the mock inner converter into the protected 'converter' field
        Field converterField = DynamicConverter.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(outer, mockInnerConverter);

        // Act: call the method under test
        outer.setContext(mockContext);

        // Assert: the outer converter should now hold the supplied context
        assertSame("Context should be stored in the outer DynamicConverter", mockContext, outer.getContext());

        // Verify that the inner converter received the same context
        verify(mockInnerConverter, times(1)).setContext(mockContext);
        verifyNoMoreInteractions(mockInnerConverter);
    }
}
