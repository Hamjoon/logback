package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_SBTest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo with known values
        FormatInfo expected = new FormatInfo(3, 7, true);

        // The concrete constructor of FormattingNode takes (int type, String literal, FormatInfo)
        FormattingNode node = new FormattingNode(0, "sampleLiteral", expected);

        // Act: retrieve the FormatInfo from the node
        FormatInfo actual = node.getFormatInfo();

        // Assert: the returned instance should be the same object we passed in
        assertSame("FormattingNode should return the same FormatInfo instance it was constructed with", 
                   expected, actual);

        // Additionally verify that the fields are preserved correctly
        assertEquals("Min value should be preserved", 3, actual.getMin());
        assertEquals("Max value should be preserved", 7, actual.getMax());
        assertTrue("Left‑pad flag should be preserved", actual.isLeftPad());
    }
}
