package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeConverter#getChildConverter()}.
 */
public class CompositeConverter_getChildConverter_2_SBTest {

    /**
     * A simple concrete subclass that exposes a setter for the protected {@code childConverter}
     * field so that we can control its value in the test.
     */
    private static class TestCompositeConverter<E> extends CompositeConverter<E> {
        void setChild(Converter<E> child) {
            this.childConverter = child;
        }

        @Override
        protected String transform(E event, String in) {
            // Simple pass‑through implementation for testing purposes.
            return in;
        }
    }

    @Test
    public void testGetChildConverter() {
        // Arrange: create a concrete instance and a mock child converter
        TestCompositeConverter<Object> converter = new TestCompositeConverter<>();
        @SuppressWarnings("unchecked")
        Converter<Object> mockChild = (Converter<Object>) Mockito.mock(Converter.class);

        // Act: inject the mock child and retrieve it via the method under test
        converter.setChild(mockChild);
        Converter<Object> retrieved = converter.getChildConverter();

        // Assert: the retrieved instance must be the same as the one we set
        assertSame("getChildConverter should return the exact child converter that was set",
                mockChild, retrieved);
    }
}
