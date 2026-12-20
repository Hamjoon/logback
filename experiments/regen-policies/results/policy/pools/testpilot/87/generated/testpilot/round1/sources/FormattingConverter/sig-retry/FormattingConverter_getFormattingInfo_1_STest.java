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
        // Access the fields directly – the current Logback API exposes them as public members
        assertEquals("Default min length should be 0", 0, defaultInfo.minLength);
        assertEquals("Default max length should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, defaultInfo.maxLength);
        assertFalse("Default left alignment should be false", defaultInfo.leftAlign);

        // Set a custom FormattingInfo and verify that the getter returns it
        // The available constructor takes four arguments (min, max, leftAlign, trim)
        FormatInfo customInfo = new FormatInfo(3, 7, true, false);
        converter.setFormattingInfo(customInfo);

        FormatInfo retrievedInfo = converter.getFormattingInfo();
        assertSame("Getter should return the same instance that was set", customInfo, retrievedInfo);
        assertEquals("Custom min length should be 3", 3, retrievedInfo.minLength);
        assertEquals("Custom max length should be 7", 7, retrievedInfo.maxLength);
        assertTrue("Custom left alignment should be true", retrievedInfo.leftAlign);
    }
}
