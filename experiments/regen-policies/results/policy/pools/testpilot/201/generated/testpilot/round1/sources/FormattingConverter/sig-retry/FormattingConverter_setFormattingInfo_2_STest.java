package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link FormattingConverter#setFormattingInfo(FormatInfo)}.
 */
public class FormattingConverter_setFormattingInfo_2_STest {

    @Test
    public void testSetFormattingInfo() throws Exception {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                // simple deterministic conversion
                return "payload";
            }
        };

        // Prepare a FormatInfo instance with distinct values.
        // The constructor with four arguments (min, max, leftPad, truncate) is the
        // appropriate one for the current Logback version.
        FormatInfo formatInfo = new FormatInfo(5, 10, false, false);

        // Invoke the method under test
        converter.setFormattingInfo(formatInfo);

        // Verify that the private field 'formattingInfo' now references the same object
        Field field = FormattingConverter.class.getDeclaredField("formattingInfo");
        field.setAccessible(true);
        Object actual = field.get(converter);

        assertSame("FormattingInfo should be stored unchanged", formatInfo, actual);
    }
}
