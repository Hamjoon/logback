package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code CompositeConverter#toString()} implementation.
 */
public class CompositeConverter_toString_4_SBTest {

    @Test
    public void testToString() {
        // ----- scenario 1 : both formattingInfo and childConverter are set -----
        FormattingInfo fmtInfo = Mockito.mock(FormattingInfo.class);
        Mockito.when(fmtInfo.toString()).thenReturn("FMT");

        @SuppressWarnings("unchecked")
        Converter<Object> child = (Converter<Object>) Mockito.mock(Converter.class);
        Mockito.when(child.toString()).thenReturn("CHILD");

        CompositeConverter<Object> converterWithAll = new CompositeConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }

            @Override
            protected String transform(Object event, String in) {
                return null; // not used in this test
            }
        };
        converterWithAll.setFormattingInfo(fmtInfo);
        converterWithAll.setChildConverter(child);

        String expectedAll = "CompositeConverter<" + "FMT" + ", children: " + "CHILD" + ">";
        assertEquals("CompositeConverter#toString() should include formattingInfo and childConverter",
                expectedAll, converterWithAll.toString());

        // ----- scenario 2 : neither formattingInfo nor childConverter is set -----
        CompositeConverter<Object> emptyConverter = new CompositeConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }

            @Override
            protected String transform(Object event, String in) {
                return null; // not used in this test
            }
        };
        // No setters called – both fields stay null
        String expectedEmpty = "CompositeConverter<>";
        assertEquals("CompositeConverter#toString() should handle null fields correctly",
                expectedEmpty, emptyConverter.toString());
    }
}
