package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_SBTest {

    /**
     * Verifies that {@code setChildConverter} correctly stores the supplied
     * converter in the internal {@code childConverter} field. The test also
     * checks that a subsequent call with {@code null} clears the field.
     */
    @Test
    public void testSetChildConverter() throws Exception {
        // Create a concrete instance of the abstract CompositeConverter.
        CompositeConverter<String> converter = new CompositeConverter<String>() {
            @Override
            public String transform(String event, String in) {
                // Simple pass‑through implementation for the test.
                return in;
            }

            @Override
            public String convert(String event) {
                // No real conversion needed for this test.
                return null;
            }
        };

        // Mock a child converter.
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = (Converter<String>) Mockito.mock(Converter.class);

        // Set the mock child converter.
        converter.setChildConverter(mockChild);

        // Use reflection to read the protected field 'childConverter'.
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        Object storedChild = childField.get(converter);

        // The stored child should be the same instance we passed.
        assertSame(
                "The childConverter field should contain the converter passed to setChildConverter",
                mockChild, storedChild);

        // Now clear the child converter by passing null.
        converter.setChildConverter(null);
        Object clearedChild = childField.get(converter);
        assertNull("The childConverter field should be null after setting a null child", clearedChild);
    }
}
