package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FormattingConverter_setFormattingInfo_2_STest {

    @Test
    public void testSetFormattingInfo() throws Exception {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            protected String convert(Object event) {
                return "dummy";
            }
        };

        // Prepare a FormatInfo instance
        FormatInfo fmt = new FormatInfo(2, 5, true);

        // Invoke the method under test
        converter.setFormattingInfo(fmt);

        // Use reflection to verify that the private field was set correctly
        Field field = FormattingConverter.class.getDeclaredField("formattingInfo");
        field.setAccessible(true);
        Object actual = field.get(converter);

        assertSame("FormattingInfo should be stored unchanged", fmt, actual);
    }
}
