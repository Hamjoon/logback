package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class CompositeConverter_setChildConverter_3_SBTest {

    @Test
    public void testSetChildConverter() throws Exception {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<String> composite = new CompositeConverter<String>() {
            @Override
            protected String convert(String event) {
                // simple stub implementation
                return null;
            }
        };

        // Mock a child converter
        Converter<String> mockChild = Mockito.mock(Converter.class);

        // Set the child converter and verify via reflection
        composite.setChildConverter(mockChild);
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        Object storedChild = childField.get(composite);
        assertSame("The childConverter field should reference the mock set via setChildConverter",
                mockChild, storedChild);

        // Set the child converter to null and verify the field is cleared
        composite.setChildConverter(null);
        Object clearedChild = childField.get(composite);
        assertNull("The childConverter field should be null after setting null", clearedChild);
    }
}
