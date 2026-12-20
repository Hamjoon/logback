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
            public String convert(Object o) {
                return "";
            }
        };

        // 1. Verify the default FormattingInfo supplied by the constructor
        FormatInfo defaultInfo = converter.getFormattingInfo();
        assertNotNull("FormattingInfo should not be null", defaultInfo);
        assertEquals("Default min should be 0", 0, defaultInfo.getMin());
        assertEquals("Default max should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, defaultInfo.getMax());
        assertFalse("Default left alignment should be false", defaultInfo.isLeftAligned());

        // 2. Set a custom FormattingInfo and verify that the getter returns it unchanged
        FormatInfo customInfo = new FormatInfo(5, 10, true);
        converter.setFormattingInfo(customInfo);

        FormatInfo retrievedInfo = converter.getFormattingInfo();
        assertSame("Getter should return the same instance that was set", customInfo, retrievedInfo);
        assertEquals("Custom min should be 5", 5, retrievedInfo.getMin());
        assertEquals("Custom max should be 10", 10, retrievedInfo.getMax());
        assertTrue("Custom left alignment should be true", retrievedInfo.isLeftAligned());
    }
}
