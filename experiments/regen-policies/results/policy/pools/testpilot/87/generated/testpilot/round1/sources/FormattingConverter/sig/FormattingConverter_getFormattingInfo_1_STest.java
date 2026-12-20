package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_getFormattingInfo_1_STest {

    @Test
    public void testGetFormattingInfo() {
        // Create an anonymous concrete subclass of the abstract FormattingConverter
        FormattingConverter converter = new FormattingConverter() {
            @Override
            public String convert(Object o) {
                // No conversion needed for this test
                return null;
            }
        };

        // Verify the default FormattingInfo supplied by the constructor
        FormatInfo defaultInfo = converter.getFormattingInfo();
        assertNotNull("Default FormattingInfo should not be null", defaultInfo);
        assertEquals("Default min length should be 0", 0, defaultInfo.getMinLength());
        assertEquals("Default max length should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, defaultInfo.getMaxLength());
        assertFalse("Default left alignment should be false", defaultInfo.isLeftAlign());

        // Set a custom FormattingInfo and verify that the getter returns it
        FormatInfo customInfo = new FormatInfo(3, 7, true);
        converter.setFormattingInfo(customInfo);

        FormatInfo retrievedInfo = converter.getFormattingInfo();
        assertSame("Getter should return the same instance that was set", customInfo, retrievedInfo);
        assertEquals("Custom min length should be 3", 3, retrievedInfo.getMinLength());
        assertEquals("Custom max length should be 7", 7, retrievedInfo.getMaxLength());
        assertTrue("Custom left alignment should be true", retrievedInfo.isLeftAlign());
    }
}
