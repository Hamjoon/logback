package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.verify;

/**
 * Tests the {@link DynamicConverter#addError(String)} method.
 * The method should delegate the call to its internal {@code ContextAwareBase}
 * instance (field {@code cab}).
 */
public class DynamicConverter_addError_14_SBTest {

    /**
     * A minimal concrete subclass of {@link DynamicConverter} so that we can
     * instantiate it. The generic type parameter is {@code Object} because the
     * converter does not use it in this test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    @Test
    public void testAddError() throws Exception {
        // Arrange: create the converter and replace its internal ContextAwareBase with a mock.
        TestConverter converter = new TestConverter();

        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        String errorMessage = "sample error";

        // Act: invoke the method under test.
        converter.addError(errorMessage);

        // Assert: verify that the call was delegated to the mock ContextAwareBase.
        verify(mockCab).addError(errorMessage);
    }
}
