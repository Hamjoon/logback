package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_STest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo instance with known values.
        // The constructor with four arguments is the one provided by Logback:
        // (minLength, maxLength, leftPad, truncate)
        FormatInfo expected = new FormatInfo(5, 10, true, false);

        // Act: create a FormattingNode using the FormatInfo and retrieve it.
        // FormattingNode expects a node type (int) and the FormatInfo.
        FormattingNode node = new FormattingNode(0, expected);
        FormatInfo actual = node.getFormatInfo();

        // Assert: the returned object should be the same instance and contain the same values.
        assertSame(
                "FormattingNode should return the same FormatInfo instance it was constructed with",
                expected,
                actual);
        assertEquals("Min length should be preserved", 5, actual.getMinLength());
        assertEquals("Max length should be preserved", 10, actual.getMaxLength());
        assertTrue("Left‑pad flag should be preserved", actual.isLeftPad());
        assertFalse("Truncate flag should be preserved (default false)", actual.isTruncate());
    }
}
