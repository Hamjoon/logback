package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeConverter#getChildConverter()}.
 */
public class CompositeConverter_getChildConverter_2_STest {

    @Test
    public void testGetChildConverter() {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<Object> composite = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // Simple pass‑through implementation – not relevant for this test
                return in;
            }
        };

        // Initially no child converter should be set
        assertNull("Child converter should be null before being set", composite.getChildConverter());

        // Create a mock child converter
        @SuppressWarnings("unchecked")
        Converter<Object> mockChild = (Converter<Object>) Mockito.mock(Converter.class);

        // Set the mock as the child converter
        composite.setChildConverter(mockChild);

        // Verify that getChildConverter returns the same instance that was set
        assertSame("getChildConverter should return the previously set child converter",
                mockChild, composite.getChildConverter());
    }
}
