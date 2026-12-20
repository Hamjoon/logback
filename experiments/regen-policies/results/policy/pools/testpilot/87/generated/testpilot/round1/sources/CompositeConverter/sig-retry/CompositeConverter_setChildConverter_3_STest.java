package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_STest {

    /**
     * Concrete subclass exposing the required abstract method.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        /**
         * {@inheritDoc}
         * <p>
         * For the purpose of this test the implementation simply returns the
         * supplied input unchanged.
         * </p>
         */
        @Override
        protected String transform(String event, String in) {
            return in;
        }
    }

    @Test
    public void testSetChildConverter() {
        // Arrange: create a concrete CompositeConverter and a mock child converter.
        TestCompositeConverter composite = new TestCompositeConverter();
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = (Converter<String>) Mockito.mock(Converter.class);

        // Act: set the child converter.
        composite.setChildConverter(mockChild);

        // Assert: the internal childConverter reference is the same mock instance.
        assertSame("The child converter should be set to the mock instance",
                mockChild, composite.getChildConverter());
    }
}
