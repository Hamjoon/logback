package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create two nodes with the same keyword – they must produce identical hash codes
        SimpleKeywordNode nodeA1 = new SimpleKeywordNode(0, "keyword");
        SimpleKeywordNode nodeA2 = new SimpleKeywordNode(0, "keyword");

        // Create a node with a different keyword – its hash code should differ
        SimpleKeywordNode nodeB = new SimpleKeywordNode(0, "other");

        // Consistency: repeated invocations return the same value
        int firstHash = nodeA1.hashCode();
        assertEquals(firstHash, nodeA1.hashCode());

        // Equality of hash codes for equal logical state
        assertEquals(nodeA1.hashCode(), nodeA2.hashCode());

        // Inequality of hash codes for different logical state (not guaranteed by contract,
        // but true for the current implementation which delegates to String.hashCode())
        assertNotEquals(nodeA1.hashCode(), nodeB.hashCode());

        // Null keyword handling – the constructor accepts null and hashCode should be 0
        SimpleKeywordNode nodeNull = new SimpleKeywordNode(0, null);
        assertEquals(0, nodeNull.hashCode());
    }
}
