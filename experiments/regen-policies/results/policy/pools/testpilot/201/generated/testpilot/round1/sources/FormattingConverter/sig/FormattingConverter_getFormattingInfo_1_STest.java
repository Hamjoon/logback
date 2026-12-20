package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_getFormattingInfo_1_STest {

    @Test
    public void testGetFormattingInfo() {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter converter = new FormattingConverter() {
            @Override
            public String convert(Object o) {
                // simple stub implementation – not relevant for this test
                return "";
            }
        };

        // Prepare a FormatInfo instance with known values
        FormatInfo expected = new FormatInfo(5, 10, true);

        // Apply the formatting info to the converter
        converter.setFormattingInfo(expected);

        // Verify that getFormattingInfo returns the same instance that was set
        assertSame("FormattingInfo should be the same instance that was set",
                expected, converter.getFormattingInfo());

        // Additionally, verify that the fields are preserved
        FormatInfo actual = converter.getFormattingInfo();
        assertEquals(5, actual.getMinLength());
        assertEquals(10, actual.getMaxLength());
        assertTrue(actual.isLeftPad());
    }
}
