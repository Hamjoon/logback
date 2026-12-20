package ch.qos.logback.core.pattern;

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
        // The fields are package‑private, so we can access them directly from the same package
        assertEquals("Default min length should be 0", 0, defaultInfo.minLength);
        assertEquals("Default max length should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, defaultInfo.maxLength);
        assertFalse("Default left pad should be false", defaultInfo.leftPad);

        // Set a custom FormattingInfo and verify that the getter returns it unchanged
        // The 4‑argument constructor is (minLength, maxLength, leftPad, truncate)
        FormatInfo customInfo = new FormatInfo(5, 10, true, false);
        converter.setFormattingInfo(customInfo);
        FormatInfo retrievedInfo = converter.getFormattingInfo();

        assertSame("Getter should return the same instance that was set", customInfo, retrievedInfo);
        assertEquals("Custom min length should be 5", 5, retrievedInfo.minLength);
        assertEquals("Custom max length should be 10", 10, retrievedInfo.maxLength);
        assertTrue("Custom left pad should be true", retrievedInfo.leftPad);
    }
}
