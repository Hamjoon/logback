package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // two nodes with identical state must have identical hash codes
        FormattingNode nodeA1 = new FormattingNode(1, 5, false, false, "conv");
        FormattingNode nodeA2 = new FormattingNode(1, 5, false, false, "conv");
        assertEquals("Hash codes should be equal for equal objects",
                nodeA1.hashCode(), nodeA2.hashCode());

        // a different min/max in the formatting information should change the hash code
        FormattingNode nodeB = new FormattingNode(2, 5, false, false, "conv");
        assertNotEquals("Different min value should yield different hash codes",
                nodeA1.hashCode(), nodeB.hashCode());

        // a different conversion word should also change the hash code
        FormattingNode nodeC = new FormattingNode(1, 5, false, false, "other");
        assertNotEquals("Different conversion word should yield different hash codes",
                nodeA1.hashCode(), nodeC.hashCode());
    }
}
