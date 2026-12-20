package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_getFormattingInfo_1_SBTest {

    // Simple concrete subclass of the abstract FormattingConverter
    private static class TestConverter extends FormattingConverter {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test
            return "";
        }
    }

    @Test
    public void testGetFormattingInfo() {
        // Arrange: create a FormattingInfo instance with known values
        FormattingInfo expectedInfo = new FormattingInfo(5, 10, true);

        // Create the concrete converter and inject the FormattingInfo
        TestConverter converter = new TestConverter();
        converter.setFormattingInfo(expectedInfo);

        // Act: retrieve the formatting info via the method under test
        FormattingInfo actualInfo = converter.getFormattingInfo();

        // Assert: the returned object should be the same instance we set
        assertSame("FormattingInfo instance should be the same as the one set",
                expectedInfo, actualInfo);

        // Additionally verify that the fields are preserved
        assertEquals("Min length should match",
                expectedInfo.getMinLength(), actualInfo.getMinLength());
        assertEquals("Max length should match",
                expectedInfo.getMaxLength(), actualInfo.getMaxLength());
        assertEquals("Left alignment flag should match",
                expectedInfo.isLeftAligned(), actualInfo.isLeftAligned());
    }
}
