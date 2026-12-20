package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_equals_3_STest {

    @Test
    public void testEquals() {
        // create two identical FormattingNode instances
        // the first argument (type) is not relevant for equality, we can use any int, e.g. 0
        FormattingNode nodeA = new FormattingNode(0, "msg");
        nodeA.setFormatInfo(new FormatInfo(1, 5, false, false));

        FormattingNode nodeB = new FormattingNode(0, "msg");
        nodeB.setFormatInfo(new FormatInfo(1, 5, false, false));

        // they must be equal
        assertTrue("Identical nodes must be equal", nodeA.equals(nodeB));
        assertTrue("Symmetric equality must hold", nodeB.equals(nodeA));
        assertEquals("hashCode must be consistent with equals", nodeA.hashCode(), nodeB.hashCode());

        // change conversion word – now they must not be equal
        nodeB.setValue("level"); // FormattingNode inherits setValue from Node
        assertFalse("Nodes with different conversionWord must not be equal", nodeA.equals(nodeB));

        // restore conversion word and change formatInfo – they must not be equal
        nodeB.setValue("msg");
        nodeB.setFormatInfo(new FormatInfo(2, 5, false, false));
        assertFalse("Nodes with different FormatInfo must not be equal", nodeA.equals(nodeB));

        // Equality with null must be false
        assertFalse("Node must not be equal to null", nodeA.equals(null));

        // Equality with an object of another type must be false
        assertFalse("Node must not be equal to an object of a different class", nodeA.equals("some string"));
    }
}
