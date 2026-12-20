package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeConverter#getChildConverter()}.
 */
public class CompositeConverter_getChildConverter_2_STest {

    /**
     * Simple concrete subclass that allows us to set the protected {@code childConverter}
     * field for testing purposes.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        /** Allows the test to inject a child converter. */
        void setChild(Converter<Object> child) {
            this.childConverter = child;
        }

        /**
         * {@inheritDoc}
         *
         * The {@code transform} method is not relevant for this test, so we simply
         * return the input unchanged.
         */
        @Override
        protected String transform(Object event, String in) {
            return in;
        }
    }

    @Test
    public void testGetChildConverter() {
        // Create the test instance
        TestCompositeConverter converter = new TestCompositeConverter();

        // Initially the child converter should be null
        assertNull("Child converter should be null before being set", converter.getChildConverter());

        // Create a mock child converter
        @SuppressWarnings("unchecked")
        Converter<Object> mockChild = (Converter<Object>) Mockito.mock(Converter.class);

        // Set the mock as the child converter
        converter.setChild(mockChild);

        // Verify that getChildConverter returns the same instance that was set
        assertSame("getChildConverter should return the previously set child converter",
                mockChild, converter.getChildConverter());
    }
}
