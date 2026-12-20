package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // two nodes with identical state must have identical hash codes
        FormatInfo fiA = new FormatInfo(1, 5);
        FormattingNode nodeA1 = new FormattingNode(fiA, "conv");
        FormattingNode nodeA2 = new FormattingNode(new FormatInfo(1, 5), "conv");
        assertEquals("Hash codes should be equal for equal objects", nodeA1.hashCode(), nodeA2.hashCode());

        // a different min/max in the FormatInfo should change the hash code
        FormattingNode nodeB = new FormattingNode(new FormatInfo(2, 5), "conv");
        assertNotEquals("Different FormatInfo should yield different hash codes", nodeA1.hashCode(), nodeB.hashCode());

        // a different conversion word should also change the hash code
        FormattingNode nodeC = new FormattingNode(fiA, "other");
        assertNotEquals("Different conversion word should yield different hash codes", nodeA1.hashCode(), nodeC.hashCode());
    }
}
