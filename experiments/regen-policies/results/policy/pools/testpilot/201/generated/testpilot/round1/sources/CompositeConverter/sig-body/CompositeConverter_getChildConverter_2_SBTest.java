package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeConverter#getChildConverter()}.
 */
public class CompositeConverter_getChildConverter_2_SBTest {

    /**
     * Simple concrete subclass of {@link CompositeConverter} that allows us to set the
     * {@code childConverter} field directly.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        // expose a setter for the protected field
        void setChildConverter(Converter<Object> child) {
            this.childConverter = child;
        }

        // CompositeConverter is abstract; provide a trivial implementation.
        @Override
        protected String transform(Object event, String in) {
            return in;
        }
    }

    @Test
    public void testGetChildConverter() {
        // Arrange: create a mock child converter
        @SuppressWarnings("unchecked")
        Converter<Object> mockChild = (Converter<Object>) Mockito.mock(Converter.class);

        // Create the concrete test instance
        TestCompositeConverter converter = new TestCompositeConverter();

        // Initially the child should be null
        assertNull("Child converter should be null before being set", converter.getChildConverter());

        // Act: set the child converter
        converter.setChildConverter(mockChild);

        // Assert: getChildConverter returns the same instance we set
        assertSame("getChildConverter should return the previously set child converter",
                mockChild, converter.getChildConverter());
    }
}
