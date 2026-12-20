package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CompositeConverter_getChildConverter_2_SBTest {

    @Test
    public void testGetChildConverter() {
        // Create a mock child converter
        Converter<Object> mockChild = Mockito.mock(Converter.class);

        // Instantiate a concrete CompositeConverter via an anonymous subclass
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion logic needed for this test
                return null;
            }

            @Override
            protected String transform(Object event, String in) {
                // No transformation logic needed for this test
                return null;
            }
        };

        // Initially, the child converter should be null
        assertNull("Child converter should be null before being set", converter.getChildConverter());

        // Set the mock child converter
        converter.setChildConverter(mockChild);

        // Verify that getChildConverter returns the same instance that was set
        assertSame("getChildConverter should return the previously set child converter",
                mockChild, converter.getChildConverter());
    }
}
