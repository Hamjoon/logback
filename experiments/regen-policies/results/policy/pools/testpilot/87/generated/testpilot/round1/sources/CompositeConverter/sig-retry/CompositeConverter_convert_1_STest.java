package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Arrange – create two mock child converters
        @SuppressWarnings("unchecked")
        Converter<String> child1 = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> child2 = (Converter<String>) Mockito.mock(Converter.class);

        // Define the behaviour of the mocks
        Mockito.when(child1.convert("event")).thenReturn("Hello");
        Mockito.when(child2.convert("event")).thenReturn("World");

        // Create a concrete CompositeConverter instance and add the mocks as children
        CompositeConverter<String> composite = new CompositeConverter<String>() {
            {
                // CompositeConverter keeps its children in the protected list `childConverters`.
                // Adding the mocks directly avoids the need for a non‑existent `addConverter` method.
                childConverters.add(child1);
                childConverters.add(child2);
            }

            // The abstract `transform` method must be implemented. The default behaviour of a
            // CompositeConverter is to return the concatenated output of its children, which is
            // provided to this method as the `in` argument.
            @Override
            protected String transform(String event, String in) {
                return in;
            }
        };

        // Act – invoke the method under test
        String result = composite.convert("event");

        // Assert – the result should be the concatenation of the child converters' output
        assertEquals("HelloWorld", result);

        // Verify that each child converter was invoked exactly once with the same event
        Mockito.verify(child1, Mockito.times(1)).convert("event");
        Mockito.verify(child2, Mockito.times(1)).convert("event");
    }
}
