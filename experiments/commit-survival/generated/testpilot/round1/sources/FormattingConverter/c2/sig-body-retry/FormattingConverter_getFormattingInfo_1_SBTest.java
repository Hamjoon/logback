package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingConverter_getFormattingInfo_1_SBTest {

    @Test
    public void testGetFormattingInfo() {
        // Create a concrete instance of the abstract FormattingConverter via an anonymous class
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion logic needed for this test
                return "";
            }
        };

        // Verify that the default formattingInfo is non‑null
        assertNotNull("Default formattingInfo should not be null", converter.getFormattingInfo());

        // Create a custom FormatInfo instance with known values.
        // The public constructor takes (minLength, maxLength, leftPad, rightPad)
        Parser.FormatInfo customInfo = new Parser.FormatInfo(5, 10, true, false);

        // Inject the custom FormatInfo into the converter
        converter.setFormattingInfo(customInfo);

        // Retrieve the formattingInfo and verify it is the same instance we set
        Parser.FormatInfo retrievedInfo = (Parser.FormatInfo) converter.getFormattingInfo();
        assertSame("Retrieved formattingInfo should be the same instance that was set",
                customInfo, retrievedInfo);

        // Additionally, verify that the fields of the retrieved FormatInfo match the expected values
        assertEquals("Min length should match", 5, retrievedInfo.getMinLength());
        assertEquals("Max length should match", 10, retrievedInfo.getMaxLength());
        assertTrue("Left pad flag should be true", retrievedInfo.isLeftPad());
    }
}
