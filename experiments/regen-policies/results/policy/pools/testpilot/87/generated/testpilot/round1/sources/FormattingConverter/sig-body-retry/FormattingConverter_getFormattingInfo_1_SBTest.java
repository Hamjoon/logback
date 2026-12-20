package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_getFormattingInfo_1_SBTest {

    @Test
    public void testGetFormattingInfo() {
        // Arrange: create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test
                return null;
            }
        };

        // Create a FormattingInfo instance with arbitrary values
        FormattingInfo expectedInfo = new FormattingInfo(5, 10, true);

        // Act: set the formatting info on the converter and retrieve it
        converter.setFormattingInfo(expectedInfo);
        FormattingInfo actualInfo = converter.getFormattingInfo();

        // Assert: the retrieved FormattingInfo should be the same instance that was set
        assertSame(
                "FormattingInfo returned by getFormattingInfo() should be the same instance set via setFormattingInfo()",
                expectedInfo,
                actualInfo
        );
    }
}
