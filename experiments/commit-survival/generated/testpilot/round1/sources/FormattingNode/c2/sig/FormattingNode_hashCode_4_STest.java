package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // two identical FormattingNode instances should have the same hashCode
        FormatInfo fmtInfo1 = new FormatInfo(1, 2, true);
        FormattingNode child1 = new FormattingNode(null, null);
        FormattingNode nodeA = new FormattingNode(fmtInfo1, child1);

        FormatInfo fmtInfo2 = new FormatInfo(1, 2, true);
        FormattingNode child2 = new FormattingNode(null, null);
        FormattingNode nodeB = new FormattingNode(fmtInfo2, child2);

        assertEquals("Hash codes of equal nodes must be equal", nodeA.hashCode(), nodeB.hashCode());

        // a different FormatInfo should (most likely) produce a different hashCode
        FormatInfo fmtInfo3 = new FormatInfo(5, 2, true);
        FormattingNode nodeC = new FormattingNode(fmtInfo3, child1);
        assertNotEquals("Hash codes should differ when formatInfo differs", nodeA.hashCode(), nodeC.hashCode());

        // hashCode must be consistent across multiple invocations
        int first = nodeA.hashCode();
        int second = nodeA.hashCode();
        assertEquals("hashCode must be consistent", first, second);
    }
}
