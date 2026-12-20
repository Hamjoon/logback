package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_equals_3_SBTest {

    @Test
    public void testEquals() {
        // two nodes with identical super fields and identical formatInfo should be equal
        FormattingNode nodeA = new FormattingNode(1, "token", new FormatInfo(1, 2, false, false));
        FormattingNode nodeB = new FormattingNode(1, "token", new FormatInfo(1, 2, false, false));
        assertTrue("Nodes with same type, token and formatInfo must be equal", nodeA.equals(nodeB));
        assertTrue("Symmetric equality must hold", nodeB.equals(nodeA));

        // different formatInfo -> not equal
        FormattingNode nodeC = new FormattingNode(1, "token", new FormatInfo(3, 4, true, false));
        assertFalse("Nodes differing only by formatInfo must not be equal", nodeA.equals(nodeC));

        // different type (super field) -> not equal
        FormattingNode nodeD = new FormattingNode(99, "token", new FormatInfo(1, 2, false, false));
        assertFalse("Nodes differing by type must not be equal", nodeA.equals(nodeD));

        // different token (super field) -> not equal
        FormattingNode nodeE = new FormattingNode(1, "different", new FormatInfo(1, 2, false, false));
        assertFalse("Nodes differing by token must not be equal", nodeA.equals(nodeE));

        // comparing with an object of another class -> not equal
        assertFalse("FormattingNode must not be equal to an unrelated object", nodeA.equals("some string"));
    }
}
