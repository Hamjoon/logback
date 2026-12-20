package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FormattingConverter#setFormattingInfo(FormatInfo)}.
 */
public class FormattingConverter_setFormattingInfo_2_SBTest {

    /**
     * Verifies that the first call to {@code setFormattingInfo} stores the supplied
     * {@link FormatInfo} and that a subsequent call throws {@link IllegalStateException}.
     */
    @Test
    public void testSetFormattingInfo() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a concrete instance of the abstract FormattingConverter.
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Use the 4‑argument constructor that exists in the current Logback version.
        FormatInfo firstInfo = new FormatInfo(1, 2, true, false);
        FormatInfo secondInfo = new FormatInfo(3, 4, false, false);

        // ----- act -----------------------------------------------------------
        // First call should succeed.
        converter.setFormattingInfo(firstInfo);

        // Use reflection to read the private field and verify it was set.
        Field formattingInfoField = FormattingConverter.class.getDeclaredField("formattingInfo");
        formattingInfoField.setAccessible(true);
        Object storedInfo = formattingInfoField.get(converter);
        assertSame("FormattingInfo should be stored after first call", firstInfo, storedInfo);

        // ----- assert ---------------------------------------------------------
        // Second call must fail with IllegalStateException.
        try {
            converter.setFormattingInfo(secondInfo);
            fail("Expected IllegalStateException when setting FormattingInfo a second time");
        } catch (IllegalStateException e) {
            // expected exception – optionally verify the message
            assertEquals("FormattingInfo has been already set", e.getMessage());
        }
    }
}
