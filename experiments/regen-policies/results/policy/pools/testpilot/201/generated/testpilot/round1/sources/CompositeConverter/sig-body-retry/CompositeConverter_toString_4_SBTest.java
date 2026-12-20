package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code CompositeConverter#toString()} implementation.
 */
public class CompositeConverter_toString_4_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // Not used in this test
                return null;
            }
        };

        // Mock FormattingInfo and define its toString()
        FormattingInfo mockFormattingInfo = Mockito.mock(FormattingInfo.class);
        Mockito.when(mockFormattingInfo.toString()).thenReturn("FMT");

        // Mock a child Converter and define its toString()
        @SuppressWarnings("unchecked")
        Converter<Object> mockChild = (Converter<Object>) Mockito.mock(Converter.class);
        Mockito.when(mockChild.toString()).thenReturn("CHILD");

        // Inject the mocks into the CompositeConverter via reflection
        Field fmtField = CompositeConverter.class.getDeclaredField("formattingInfo");
        fmtField.setAccessible(true);
        fmtField.set(converter, mockFormattingInfo);

        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        childField.set(converter, mockChild);

        // Execute the method under test
        String result = converter.toString();

        // Verify the exact format produced by CompositeConverter#toString()
        assertEquals("CompositeConverter<FMT, children: CHILD>", result);
    }
}
