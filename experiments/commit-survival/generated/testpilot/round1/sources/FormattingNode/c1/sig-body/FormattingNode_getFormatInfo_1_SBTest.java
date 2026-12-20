package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_SBTest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo with known values
        FormatInfo expected = new FormatInfo(3, 8, true);
        // The type and token values are irrelevant for this test
        FormattingNode node = new FormattingNode(0, "dummy-token", expected);

        // Act: retrieve the FormatInfo from the node
        FormatInfo actual = node.getFormatInfo();

        // Assert: the same instance should be returned
        assertSame("FormattingNode#getFormatInfo should return the same FormatInfo instance supplied to the constructor",
                expected, actual);

        // Additional sanity checks on the returned object's state
        assertEquals(3, actual.getMinLength());
        assertEquals(8, actual.getMaxLength());
        assertTrue(actual.isLeftPad());
    }
}
