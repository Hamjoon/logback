package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Two nodes with identical state must have identical hash codes
        FormattingNode nodeA = new FormattingNode(1, "token");
        nodeA.setFormatInfo(new FormatInfo(1, 2)); // min=1, max=2

        FormattingNode nodeB = new FormattingNode(1, "token");
        nodeB.setFormatInfo(new FormatInfo(1, 2)); // same values as nodeA

        assertEquals("Hash codes should be equal for equal state",
                nodeA.hashCode(), nodeB.hashCode());

        // Changing the FormatInfo must affect the hash code
        FormattingNode nodeC = new FormattingNode(1, "token");
        nodeC.setFormatInfo(new FormatInfo(2, 3)); // different min/max

        assertNotEquals("Hash codes should differ when formatInfo differs",
                nodeA.hashCode(), nodeC.hashCode());

        // Nodes with a null FormatInfo must not throw NPE and must produce a deterministic hash code
        FormattingNode nodeD = new FormattingNode(1, "token"); // formatInfo stays null
        FormattingNode nodeE = new FormattingNode(1, "token"); // formatInfo stays null

        assertEquals("Hash codes should be equal when both formatInfo are null",
                nodeD.hashCode(), nodeE.hashCode());

        // Verify that the null‑formatInfo hash code differs from a non‑null one
        assertNotEquals("Hash code with null formatInfo must differ from non‑null",
                nodeA.hashCode(), nodeD.hashCode());
    }
}
