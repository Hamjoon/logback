package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_getFormatInfo_1_STest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo instance with known values
        FormatInfo expectedFormatInfo = new FormatInfo();
        expectedFormatInfo.setMinLength(2);
        expectedFormatInfo.setMaxLength(5);
        expectedFormatInfo.setLeftPad(true);   // left‑pad flag
        // right‑pad flag defaults to false – we keep the default

        // The concrete type/value for the node type is not relevant for this test,
        // so we use a dummy value (e.g., 0). The token string is also irrelevant.
        FormattingNode formattingNode = new FormattingNode(0, expectedFormatInfo);

        // Act: retrieve the FormatInfo from the node
        FormatInfo actualFormatInfo = formattingNode.getFormatInfo();

        // Assert: the returned object should be the same instance that was supplied
        assertSame(
                "FormattingNode should return the same FormatInfo instance it was constructed with",
                expectedFormatInfo,
                actualFormatInfo);

        // Additionally verify that the properties are preserved correctly
        assertEquals("Min length should match", 2, actualFormatInfo.getMinLength());
        assertEquals("Max length should match", 5, actualFormatInfo.getMaxLength());
        assertTrue("Left pad flag should match", actualFormatInfo.isLeftPad());
    }
}
