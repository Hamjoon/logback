package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Two nodes with identical state should yield identical hash codes
        // FormatInfo has a 4‑arg constructor (min, max, leftPad, rightPad)
        FormatInfo formatInfo1 = new FormatInfo(1, 5, false, false);
        FormattingNode node1 = new FormattingNode(42, "literal");
        node1.setFormatInfo(formatInfo1);

        // Create a second node with a distinct FormatInfo instance but the same values
        FormatInfo formatInfo2 = new FormatInfo(1, 5, false, false);
        FormattingNode node2 = new FormattingNode(42, "literal");
        node2.setFormatInfo(formatInfo2);

        // hashCode must be consistent across multiple invocations
        int hc1 = node1.hashCode();
        assertEquals("hashCode should be consistent across invocations", hc1, node1.hashCode());

        // Nodes with equal state must have the same hashCode
        assertEquals("Nodes with equal state must have same hashCode", hc1, node2.hashCode());

        // A node with different state should (very likely) produce a different hash code
        FormattingNode differentNode = new FormattingNode(99, "other");
        differentNode.setFormatInfo(new FormatInfo(2, 3, false, false));
        assertNotEquals("Different node should have different hashCode", hc1, differentNode.hashCode());
    }
}
