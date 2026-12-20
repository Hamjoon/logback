package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_equals_3_STest {

    @Test
    public void testEquals() {
        // two nodes with the same keyword should be equal
        SimpleKeywordNode nodeA = new SimpleKeywordNode("date");
        SimpleKeywordNode nodeB = new SimpleKeywordNode("date");
        assertTrue("Nodes with identical keywords must be equal", nodeA.equals(nodeB));
        assertTrue("Equality must be symmetric", nodeB.equals(nodeA));

        // a node must be equal to itself
        assertTrue("Node must be equal to itself", nodeA.equals(nodeA));

        // nodes with different keywords must not be equal
        SimpleKeywordNode nodeC = new SimpleKeywordNode("level");
        assertFalse("Nodes with different keywords must not be equal", nodeA.equals(nodeC));

        // comparison with null must return false
        assertFalse("Node must not be equal to null", nodeA.equals(null));

        // comparison with an object of another type must return false
        assertFalse("Node must not be equal to an object of a different class", nodeA.equals("date"));
    }
}
