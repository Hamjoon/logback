package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FormattingConverter_setFormattingInfo_2_STest {

    @Test
    public void testSetFormattingInfo() throws Exception {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "dummy";
            }
        };

        // Load the real FormatInfo class via reflection (its package may differ between Logback versions)
        Class<?> fmtClass = Class.forName("ch.qos.logback.core.pattern.parser.FormatInfo");

        // Use the most complete constructor that is guaranteed to exist:
        // FormatInfo(int min, int max, boolean leftAlign, boolean something)
        // The last boolean flag is not relevant for this test, so we pass false.
        Object fmt = fmtClass
                .getDeclaredConstructor(int.class, int.class, boolean.class, boolean.class)
                .newInstance(2, 5, true, false);

        // Invoke the protected setFormattingInfo method via reflection
        Method setFormattingInfo = FormattingConverter.class.getDeclaredMethod("setFormattingInfo", fmtClass);
        setFormattingInfo.setAccessible(true);
        setFormattingInfo.invoke(converter, fmt);

        // Verify that the private field was set to the same instance we passed
        Field field = FormattingConverter.class.getDeclaredField("formattingInfo");
        field.setAccessible(true);
        Object actual = field.get(converter);

        assertSame("FormattingInfo should be stored unchanged", fmt, actual);
    }
}
