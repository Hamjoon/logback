package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_setFormatInfo_2_STest {

    @Test
    public void testSetFormatInfo() {
        // Arrange: create a FormattingNode and a distinct FormatInfo instance
        FormattingNode node = new FormattingNode();
        FormatInfo originalInfo = new FormatInfo(5, 10, true); // min=5, max=10, leftAlign=true

        // Act: set the FormatInfo on the node
        node.setFormatInfo(originalInfo);

        // Assert: the node should return the exact same FormatInfo instance
        assertSame("FormattingNode should retain the exact FormatInfo instance set via setFormatInfo",
                originalInfo, node.getFormatInfo());

        // Additional sanity check: changing the original FormatInfo should reflect in the node
        // because the node holds a reference, not a copy.
        originalInfo.setMin(7);
        assertEquals("Node's FormatInfo should reflect changes made to the original instance",
                7, node.getFormatInfo().getMin());
    }
}
