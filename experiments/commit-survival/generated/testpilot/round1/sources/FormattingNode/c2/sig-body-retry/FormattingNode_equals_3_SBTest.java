package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_equals_3_SBTest {

    @Test
    public void testEquals() {
        // two nodes with identical FormatInfo should be equal
        FormattingNode nodeA = new FormattingNode(0, new FormatInfo(1, 2, false, false));
        FormattingNode nodeB = new FormattingNode(0, new FormatInfo(1, 2, false, false));
        assertTrue("Nodes with same FormatInfo must be equal", nodeA.equals(nodeB));
        assertTrue("Symmetry: B should equal A", nodeB.equals(nodeA));

        // nodes with different FormatInfo must not be equal
        FormattingNode nodeC = new FormattingNode(0, new FormatInfo(3, 4, true, false));
        assertFalse("Nodes with different FormatInfo must not be equal", nodeA.equals(nodeC));

        // nodes with null FormatInfo must be equal to each other
        FormattingNode nodeD = new FormattingNode(0, null);
        FormattingNode nodeE = new FormattingNode(0, null);
        assertTrue("Both nodes have null FormatInfo, should be equal", nodeD.equals(nodeE));

        // node with null FormatInfo must not equal node with non‑null FormatInfo
        assertFalse("Node with null FormatInfo must not equal node with non‑null FormatInfo", nodeD.equals(nodeA));

        // equals must return false for null and for objects of other types
        assertFalse("Equals should return false when compared with null", nodeA.equals(null));
        assertFalse("Equals should return false when compared with an unrelated type", nodeA.equals("some string"));
    }
}
