package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_equals_3_STest {

    @Test
    public void testEquals() {
        // Reflexive
        SimpleKeywordNode nodeA = new SimpleKeywordNode("foo");
        assertTrue(nodeA.equals(nodeA));

        // Symmetric & same content
        SimpleKeywordNode nodeB = new SimpleKeywordNode("foo");
        assertTrue(nodeA.equals(nodeB));
        assertTrue(nodeB.equals(nodeA));

        // Different keyword
        SimpleKeywordNode nodeC = new SimpleKeywordNode("bar");
        assertFalse(nodeA.equals(nodeC));

        // Comparison with null
        assertFalse(nodeA.equals(null));

        // Comparison with different type
        Object other = new Object();
        assertFalse(nodeA.equals(other));
    }
}
