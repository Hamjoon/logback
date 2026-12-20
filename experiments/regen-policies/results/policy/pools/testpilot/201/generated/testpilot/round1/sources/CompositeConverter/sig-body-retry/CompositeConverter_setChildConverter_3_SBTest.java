package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.core.pattern.Converter;

/**
 * Tests for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_SBTest {

    /**
     * Concrete subclass of {@link CompositeConverter} that exposes the protected
     * {@code childConverter} field via a public getter.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        /**
         * Simple implementation – the conversion logic is irrelevant for this test.
         * The method must be overridden because {@link CompositeConverter} declares it
         * as abstract.
         */
        @Override
        protected String transform(String event, String in) {
            // Just return the input string; the actual value is not used in the test.
            return in;
        }

        public Converter<String> getChildConverter() {
            return this.childConverter;
        }
    }

    @Test
    public void testSetChildConverter() {
        // Arrange
        TestCompositeConverter converter = new TestCompositeConverter();
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = (Converter<String>) Mockito.mock(Converter.class);

        // Act – set a non‑null child converter
        converter.setChildConverter(mockChild);

        // Assert – the internal field must reference the same instance
        assertSame("The childConverter field should reference the supplied converter",
                mockChild, converter.getChildConverter());

        // Act – set the child converter to null
        converter.setChildConverter(null);

        // Assert – the internal field should now be null
        assertNull("The childConverter field should be null after setting null",
                converter.getChildConverter());
    }
}
