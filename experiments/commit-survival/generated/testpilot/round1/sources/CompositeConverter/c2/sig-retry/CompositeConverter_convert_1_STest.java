package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CompositeConverter#convert(Object)}.
 */
public class CompositeConverter_convert_1_STest {

    /**
     * Minimal concrete implementation of {@link CompositeConverter}
     * that simply returns the string produced by its children.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // The default implementation of CompositeConverter concatenates the
            // results of its child converters and then calls this method.
            // For the purpose of the test we just return the concatenated string unchanged.
            return in;
        }
    }

    @Test
    public void testConvert() throws Exception {
        // Create a concrete instance of the abstract CompositeConverter
        TestCompositeConverter converter = new TestCompositeConverter();

        // ---- first scenario: two child converters that return distinct strings ----
        @SuppressWarnings("unchecked")
        Converter<Object> child1 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> child2 = (Converter<Object>) Mockito.mock(Converter.class);

        Mockito.when(child1.convert(Mockito.any())).thenReturn("Hello");
        Mockito.when(child2.convert(Mockito.any())).thenReturn("World");

        List<Converter<Object>> children = new ArrayList<>();
        children.add(child1);
        children.add(child2);

        // The field 'childConverters' is private in CompositeConverter, so we set it via reflection.
        Field childField = CompositeConverter.class.getDeclaredField("childConverters");
        childField.setAccessible(true);
        childField.set(converter, children);

        String result = converter.convert(new Object());
        assertEquals("HelloWorld", result);

        // ---- second scenario: empty child list should yield an empty string ----
        childField.set(converter, Collections.emptyList());
        String emptyResult = converter.convert(new Object());
        assertEquals("", emptyResult);
    }
}
