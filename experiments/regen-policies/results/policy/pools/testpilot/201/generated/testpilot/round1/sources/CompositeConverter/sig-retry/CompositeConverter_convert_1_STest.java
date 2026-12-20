package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_STest {

    @Test
    public void testConvert() throws Exception {
        // Arrange – create two mock child converters
        @SuppressWarnings("unchecked")
        Converter<String> child1 = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> child2 = (Converter<String>) Mockito.mock(Converter.class);

        // Define their behaviour
        Mockito.when(child1.convert("event")).thenReturn("Hello");
        Mockito.when(child2.convert("event")).thenReturn("World");

        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<String> composite = new CompositeConverter<String>() {
            // The transform method simply returns the concatenated string produced by the children.
            @Override
            protected String transform(String event, String in) {
                return in;
            }
        };

        // Inject the mock child converters via reflection (the field is protected)
        Field childField = CompositeConverter.class.getDeclaredField("childConverters");
        childField.setAccessible(true);
        List<Converter<String>> children = Arrays.asList(child1, child2);
        childField.set(composite, children);

        // Act – invoke the method under test
        String result = composite.convert("event");

        // Assert – the result should be the concatenation of the child outputs
        assertThat(result, is("HelloWorld"));

        // Verify that each child converter was invoked exactly once with the same event
        Mockito.verify(child1, Mockito.times(1)).convert("event");
        Mockito.verify(child2, Mockito.times(1)).convert("event");
    }
}
