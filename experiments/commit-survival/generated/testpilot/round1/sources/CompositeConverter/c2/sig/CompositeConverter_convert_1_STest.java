package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CompositeConverter#convert(Object)}.
 */
public class CompositeConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {};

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

        // childConverters is protected; the test class is in the same package,
        // so we can assign it directly.
        converter.childConverters = children;

        String result = converter.convert(new Object());
        assertEquals("HelloWorld", result);

        // ---- second scenario: empty child list should yield an empty string ----
        converter.childConverters = Collections.emptyList();
        String emptyResult = converter.convert(new Object());
        assertEquals("", emptyResult);
    }
}
