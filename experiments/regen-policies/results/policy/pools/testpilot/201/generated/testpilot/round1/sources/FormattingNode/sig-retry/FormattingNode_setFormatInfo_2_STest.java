package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_setFormatInfo_2_STest {

    @Test
    public void testSetFormatInfo() {
        // Arrange: create a FormattingNode with a dummy type and a distinct FormatInfo instance
        FormattingNode node = new FormattingNode(0);
        FormatInfo originalInfo = new FormatInfo();
        originalInfo.setMin(5);
        originalInfo.setMax(10);
        originalInfo.setLeftAlign(true);

        // Act: set the FormatInfo on the node
        node.setFormatInfo(originalInfo);

        // Assert: the node should return the exact same FormatInfo instance
        assertSame(
                "FormattingNode should retain the exact FormatInfo instance set via setFormatInfo",
                originalInfo,
                node.getFormatInfo()
        );

        // Additional sanity check: changing the original FormatInfo should reflect in the node
        // because the node holds a reference, not a copy.
        originalInfo.setMin(7);
        assertEquals(
                "Node's FormatInfo should reflect changes made to the original instance",
                7,
                node.getFormatInfo().getMin()
        );
    }
}
