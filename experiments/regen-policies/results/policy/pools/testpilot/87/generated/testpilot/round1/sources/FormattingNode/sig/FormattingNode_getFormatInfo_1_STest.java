package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link FormattingNode#getFormatInfo()}.
 */
public class FormattingNode_getFormatInfo_1_STest {

    @Test
    public void testGetFormatInfo() {
        // Arrange: create a FormatInfo instance with known values
        FormatInfo expectedFormatInfo = new FormatInfo(5, 10, true);

        // Mock a child node – the actual type is irrelevant for this test
        Node mockChild = Mockito.mock(Node.class);

        // Create the FormattingNode under test
        FormattingNode formattingNode = new FormattingNode(expectedFormatInfo, mockChild);

        // Act: retrieve the FormatInfo from the node
        FormatInfo actualFormatInfo = formattingNode.getFormatInfo();

        // Assert: the returned instance should be the same object that was supplied
        assertSame("FormattingNode should return the same FormatInfo instance it was constructed with",
                expectedFormatInfo, actualFormatInfo);

        // Additionally verify that the fields are preserved correctly
        assertEquals("Min width should be preserved", 5, actualFormatInfo.getMin());
        assertEquals("Max width should be preserved", 10, actualFormatInfo.getMax());
        assertTrue("Left‑pad flag should be preserved", actualFormatInfo.isLeftPad());
    }
}
