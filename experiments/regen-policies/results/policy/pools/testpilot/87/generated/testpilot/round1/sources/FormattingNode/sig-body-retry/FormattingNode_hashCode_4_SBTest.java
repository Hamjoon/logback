package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Two nodes with identical state must have the same hash code
        FormattingNode nodeA = new FormattingNode(1, "token");
        nodeA.setFormatInfo(new FormatInfo(0, 10));
        FormattingNode nodeB = new FormattingNode(1, "token");
        nodeB.setFormatInfo(new FormatInfo(0, 10));
        assertEquals("Hash codes should be equal for identical nodes",
                nodeA.hashCode(), nodeB.hashCode());

        // Changing the FormatInfo must affect the hash code
        FormattingNode nodeC = new FormattingNode(1, "token");
        nodeC.setFormatInfo(new FormatInfo(1, 10));
        assertNotEquals("Hash codes should differ when formatInfo differs",
                nodeA.hashCode(), nodeC.hashCode());

        // Nodes with a null FormatInfo should still produce a consistent hash code
        FormattingNode nodeD = new FormattingNode(1, "token"); // formatInfo stays null
        FormattingNode nodeE = new FormattingNode(1, "token"); // formatInfo stays null
        assertEquals("Hash codes should be equal when formatInfo is null",
                nodeD.hashCode(), nodeE.hashCode());

        // Null vs non‑null FormatInfo must result in different hash codes
        assertNotEquals("Hash code should differ between null and non‑null formatInfo",
                nodeA.hashCode(), nodeD.hashCode());
    }
}
