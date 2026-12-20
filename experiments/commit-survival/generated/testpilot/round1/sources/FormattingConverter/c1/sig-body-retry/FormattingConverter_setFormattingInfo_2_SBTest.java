package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FormattingConverter_setFormattingInfo_2_SBTest {

    @Test
    public void testSetFormattingInfo() throws Exception {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // First call – should succeed
        // Use the 4‑argument constructor (min, max, leftAlign, truncate)
        FormatInfo firstInfo = new FormatInfo(1, 5, false, false);
        converter.setFormattingInfo(firstInfo);

        // Verify that the private field 'formattingInfo' now holds the supplied instance
        Field formattingInfoField = FormattingConverter.class.getDeclaredField("formattingInfo");
        formattingInfoField.setAccessible(true);
        Object storedInfo = formattingInfoField.get(converter);
        assertSame("FormattingInfo should be stored after first setFormattingInfo call", firstInfo, storedInfo);

        // Second call – should throw IllegalStateException
        FormatInfo secondInfo = new FormatInfo(2, 10, true, false);
        try {
            converter.setFormattingInfo(secondInfo);
            fail("Expected IllegalStateException when setting FormattingInfo a second time");
        } catch (IllegalStateException e) {
            // expected exception – verify the message is as defined in the source
            assertEquals("FormattingInfo has been already set", e.getMessage());
        }
    }
}
