package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_equals_3_SBTest {

    @Test
    public void testEquals() {
        // two nodes with identical super‑state (type & token) and no FormatInfo
        FormattingNode n1 = new FormattingNode(0, "token");
        FormattingNode n2 = new FormattingNode(0, "token");
        assertTrue("Nodes with same type/token and null FormatInfo must be equal", n1.equals(n2));

        // add identical FormatInfo to both nodes – equality must still hold
        // FormatInfo constructor requires (min, max, leftPad, leftAlign)
        FormatInfo fi1 = new FormatInfo(1, 2, true, false);
        FormatInfo fi2 = new FormatInfo(1, 2, true, false);
        n1.setFormatInfo(fi1);
        n2.setFormatInfo(fi2);
        assertTrue("Nodes with same FormatInfo must be equal", n1.equals(n2));

        // change FormatInfo of the second node – equality must break
        n2.setFormatInfo(new FormatInfo(3, 4, false, true));
        assertFalse("Nodes with different FormatInfo must not be equal", n1.equals(n2));

        // different super‑state: type differs
        FormattingNode n3 = new FormattingNode(1, "token");
        n3.setFormatInfo(fi1);
        assertFalse("Nodes with different type must not be equal", n1.equals(n3));

        // different super‑state: token differs
        FormattingNode n4 = new FormattingNode(0, "otherToken");
        n4.setFormatInfo(fi1);
        assertFalse("Nodes with different token must not be equal", n1.equals(n4));

        // both nodes have null FormatInfo again but same super‑state – should be equal
        FormattingNode n5 = new FormattingNode(0, "token");
        FormattingNode n6 = new FormattingNode(0, "token");
        assertTrue("Nodes with same type/token and null FormatInfo must be equal again", n5.equals(n6));
    }
}
