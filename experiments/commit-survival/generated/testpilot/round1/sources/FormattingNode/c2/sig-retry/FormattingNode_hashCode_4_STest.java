package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // two identical FormattingNode instances should have the same hashCode
        FormatInfo fmtInfo1 = new FormatInfo(1, 2);
        FormattingNode child1 = new FormattingNode();               // simple child node
        FormattingNode nodeA = new FormattingNode();
        nodeA.setFormatInfo(fmtInfo1);
        nodeA.setChild(child1);

        FormatInfo fmtInfo2 = new FormatInfo(1, 2);
        FormattingNode child2 = new FormattingNode();               // another simple child node
        FormattingNode nodeB = new FormattingNode();
        nodeB.setFormatInfo(fmtInfo2);
        nodeB.setChild(child2);

        assertEquals("Hash codes of equal nodes must be equal",
                nodeA.hashCode(), nodeB.hashCode());

        // a different FormatInfo should (most likely) produce a different hashCode
        FormatInfo fmtInfo3 = new FormatInfo(5, 2);
        FormattingNode nodeC = new FormattingNode();
        nodeC.setFormatInfo(fmtInfo3);
        nodeC.setChild(child1);
        assertNotEquals("Hash codes should differ when formatInfo differs",
                nodeA.hashCode(), nodeC.hashCode());

        // hashCode must be consistent across multiple invocations
        int first = nodeA.hashCode();
        int second = nodeA.hashCode();
        assertEquals("hashCode must be consistent", first, second);
    }
}
