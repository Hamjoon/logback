package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FormattingConverter_setFormattingInfo_2_SBTest {

    @Test
    public void testSetFormattingInfo() throws Exception {
        // create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };

        // first formatting info – should be accepted
        FormatInfo firstInfo = new FormatInfo(1, 2, false);
        converter.setFormattingInfo(firstInfo);

        // verify that the internal field was set to the supplied instance
        Field field = FormattingConverter.class.getDeclaredField("formattingInfo");
        field.setAccessible(true);
        Object stored = field.get(converter);
        assertSame("FormattingInfo should be stored after first call", firstInfo, stored);

        // second formatting info – should cause IllegalStateException
        FormatInfo secondInfo = new FormatInfo(3, 4, true);
        try {
            converter.setFormattingInfo(secondInfo);
            fail("Expected IllegalStateException when setting FormattingInfo a second time");
        } catch (IllegalStateException e) {
            assertEquals("FormattingInfo has been already set", e.getMessage());
        }
    }
}
