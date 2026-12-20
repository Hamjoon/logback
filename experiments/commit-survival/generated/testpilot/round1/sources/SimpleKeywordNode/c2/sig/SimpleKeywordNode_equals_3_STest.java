package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_equals_3_STest {

    @Test
    public void testEquals() {
        // same instance
        SimpleKeywordNode nodeA = new SimpleKeywordNode("keyword");
        assertTrue("An object must be equal to itself", nodeA.equals(nodeA));

        // equal content
        SimpleKeywordNode nodeB = new SimpleKeywordNode("keyword");
        assertTrue("Objects with the same keyword should be equal", nodeA.equals(nodeB));
        assertTrue("Symmetry: nodeB should equal nodeA", nodeB.equals(nodeA));

        // different keyword
        SimpleKeywordNode nodeC = new SimpleKeywordNode("different");
        assertFalse("Objects with different keywords must not be equal", nodeA.equals(nodeC));
        assertFalse("Symmetry with different keyword", nodeC.equals(nodeA));

        // null comparison
        assertFalse("Object must not be equal to null", nodeA.equals(null));

        // different class
        Object other = new Object();
        assertFalse("Object must not be equal to an instance of another class", nodeA.equals(other));
    }
}
