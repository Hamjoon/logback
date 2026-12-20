package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_SBTest {

    @Test
    public void testSetChildConverter() throws Exception {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<String> composite = new CompositeConverter<String>() {
            @Override
            protected String transform(String event, String in) {
                // simple pass‑through implementation – not used in this test
                return in;
            }
        };

        // ---- first scenario: set a non‑null child converter -----------------
        @SuppressWarnings("unchecked")
        Converter<String> child = Mockito.mock(Converter.class);
        composite.setChildConverter(child);

        // Use reflection to read the protected field 'childConverter'
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        Object storedChild = childField.get(composite);

        // Verify that the stored child is exactly the mock we passed
        assertSame("The childConverter field should reference the supplied converter",
                child, storedChild);

        // ---- second scenario: set a null child converter --------------------
        composite.setChildConverter(null);
        Object storedAfterNull = childField.get(composite);
        assertNull("Setting a null childConverter should result in a null field value",
                storedAfterNull);
    }
}
