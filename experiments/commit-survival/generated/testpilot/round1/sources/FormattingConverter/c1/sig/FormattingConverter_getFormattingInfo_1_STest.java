package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_getFormattingInfo_1_STest {

    @Test
    public void testGetFormattingInfo() {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter converter = new FormattingConverter() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // Verify the default FormattingInfo supplied by the constructor
        FormatInfo defaultInfo = converter.getFormattingInfo();
        assertNotNull("Default FormattingInfo should not be null", defaultInfo);
        assertEquals("Default min length should be 0", 0, defaultInfo.getMinLength());
        assertEquals("Default max length should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, defaultInfo.getMaxLength());
        assertFalse("Default left pad should be false", defaultInfo.isLeftPad());

        // Set a custom FormattingInfo and verify that the getter returns it unchanged
        FormatInfo customInfo = new FormatInfo(5, 10, true);
        converter.setFormattingInfo(customInfo);
        FormatInfo retrievedInfo = converter.getFormattingInfo();

        assertSame("Getter should return the same instance that was set", customInfo, retrievedInfo);
        assertEquals("Custom min length should be 5", 5, retrievedInfo.getMinLength());
        assertEquals("Custom max length should be 10", 10, retrievedInfo.getMaxLength());
        assertTrue("Custom left pad should be true", retrievedInfo.isLeftPad());
    }
}
