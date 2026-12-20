package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_equals_3_SBTest {

    @Test
    public void testEquals() {
        // two nodes with the same type and null formatInfo should be equal
        FormattingNode node1 = new FormattingNode(0);
        FormattingNode node2 = new FormattingNode(0);
        assertTrue("Both nodes have null formatInfo and same super state", node1.equals(node2));

        // set identical FormatInfo objects – they should still be equal
        // FormatInfo constructor: (min, max, leftPad, leftAlign)
        FormatInfo fiA = new FormatInfo(1, 2, true, false);
        FormatInfo fiB = new FormatInfo(1, 2, true, false);
        node1.setFormatInfo(fiA);
        node2.setFormatInfo(fiB);
        assertTrue("Nodes with equal FormatInfo should be equal", node1.equals(node2));

        // different FormatInfo – equality must fail
        node2.setFormatInfo(new FormatInfo(3, 4, false, true));
        assertFalse("Nodes with different FormatInfo must not be equal", node1.equals(node2));

        // one node with null FormatInfo – equality must fail
        node1.setFormatInfo(null);
        assertFalse("Node with null FormatInfo must not equal node with non‑null FormatInfo", node1.equals(node2));

        // both nodes with null FormatInfo again – should be equal
        node2.setFormatInfo(null);
        assertTrue("Both nodes have null FormatInfo again, should be equal", node1.equals(node2));

        // different super‑class state (different type) – must not be equal
        FormattingNode node3 = new FormattingNode(1); // different type than node1/node2
        node3.setFormatInfo(fiA);
        assertFalse("Nodes with different super state (type) must not be equal", node1.equals(node3));
    }
}
