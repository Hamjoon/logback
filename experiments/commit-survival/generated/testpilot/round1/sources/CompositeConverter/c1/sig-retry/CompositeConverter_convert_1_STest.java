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
        // concrete instance that simply returns the concatenated child output
        TestCompositeConverter converter = new TestCompositeConverter();

        // mock two child converters
        @SuppressWarnings("unchecked")
        Converter<String> child1 = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> child2 = (Converter<String>) Mockito.mock(Converter.class);

        // define their behaviour
        Mockito.when(child1.convert("msg")).thenReturn("Hello");
        Mockito.when(child2.convert("msg")).thenReturn("World");

        // add the mocked children to the composite converter
        converter.addChild(child1);
        converter.addChild(child2);

        // invoke the method under test
        String result = converter.convert("msg");

        // the expected result is the simple concatenation of the two child outputs
        assertEquals("HelloWorld", result);
    }

    /**
     * Minimal concrete implementation of {@link CompositeConverter}.
     * The {@code transform} method simply returns the input unchanged,
     * allowing us to verify that {@code convert} correctly concatenates
     * the results of its child converters.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // identity transformation – just return the concatenated child output
            return in;
        }

        // expose a convenient method for adding child converters
        void addChild(Converter<String> child) {
            // CompositeConverter already provides a protected addChildConverter method.
            // Calling it directly (without super) works because the method is inherited.
            addChildConverter(child);
        }
    }
}
