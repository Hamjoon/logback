package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNode_equals_3_STest {

    @Test
    public void testEquals() {
        // Create two identical FormattingNode instances
        FormattingNode nodeA = new FormattingNode();
        nodeA.setConversionWord("msg");
        nodeA.setFormatInfo(new FormatInfo(1, 5, false));

        FormattingNode nodeB = new FormattingNode();
        nodeB.setConversionWord("msg");
        nodeB.setFormatInfo(new FormatInfo(1, 5, false));

        // They should be equal
        assertTrue("Identical nodes must be equal", nodeA.equals(nodeB));
        assertTrue("Symmetric equality must hold", nodeB.equals(nodeA));
        assertEquals("hashCode must be consistent with equals", nodeA.hashCode(), nodeB.hashCode());

        // Change conversion word – now they must not be equal
        nodeB.setConversionWord("level");
        assertFalse("Nodes with different conversionWord must not be equal", nodeA.equals(nodeB));

        // Restore conversion word and change formatInfo – they must not be equal
        nodeB.setConversionWord("msg");
        nodeB.setFormatInfo(new FormatInfo(2, 5, false));
        assertFalse("Nodes with different FormatInfo must not be equal", nodeA.equals(nodeB));

        // Equality with null must be false
        assertFalse("Node must not be equal to null", nodeA.equals(null));

        // Equality with an object of another type must be false
        assertFalse("Node must not be equal to an object of a different class", nodeA.equals("some string"));
    }
}
