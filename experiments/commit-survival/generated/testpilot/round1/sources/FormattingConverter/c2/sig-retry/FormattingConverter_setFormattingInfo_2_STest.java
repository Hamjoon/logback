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

    /**
     * Verifies that {@code setFormattingInfo} stores the supplied {@link FormatInfo}
     * instance in the internal {@code formattingInfo} field.
     */
    @Test
    public void testSetFormattingInfo() throws Exception {
        // Arrange: a concrete converter (FormattingConverter is abstract)
        class TestConverter extends FormattingConverter<Object> {
            @Override
            public String convert(Object event) {
                return "dummy";
            }
        }
        TestConverter converter = new TestConverter();

        // Create a distinct FormatInfo instance (use the 4‑arg constructor that exists)
        FormatInfo expectedInfo = new FormatInfo(2, 10, true, false);

        // Act: set the formatting info
        converter.setFormattingInfo(expectedInfo);

        // Assert: the private/protected field 'formattingInfo' now references the same object
        Field formattingInfoField = FormattingConverter.class.getDeclaredField("formattingInfo");
        formattingInfoField.setAccessible(true);
        Object actualInfo = formattingInfoField.get(converter);
        assertSame("FormattingInfo should be the same instance that was set", expectedInfo, actualInfo);
    }
}
