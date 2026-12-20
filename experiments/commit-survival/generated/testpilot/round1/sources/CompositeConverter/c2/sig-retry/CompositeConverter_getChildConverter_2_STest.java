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
        CompositeConverter<String> composite = new CompositeConverter<String>() {
            @Override
            public String convert(String event) {
                // No conversion logic needed for this test
                return null;
            }

            @Override
            protected String transform(String event, String in) {
                // No transformation logic needed for this test
                return null;
            }
        };

        // Initially the child converter should be null
        assertNull("Child converter should be null before being set", composite.getChildConverter());

        // Create a mock child converter
        Converter<String> mockChild = Mockito.mock(Converter.class);

        // Set the mock as the child converter
        composite.setChildConverter(mockChild);

        // Verify that getChildConverter returns the same instance that was set
        assertSame("getChildConverter should return the converter that was set",
                mockChild, composite.getChildConverter());
    }
}
