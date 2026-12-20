package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create two distinct CompositeNode instances using the required String constructor
        CompositeNode node1 = new CompositeNode("node1");
        CompositeNode node2 = new CompositeNode("node2");

        // hashCode must be consistent for the same instance
        int hash1First = node1.hashCode();
        int hash1Second = node1.hashCode();
        assertEquals("hashCode should be consistent across multiple calls", hash1First, hash1Second);

        // Since CompositeNode#hashCode() simply returns super.hashCode(),
        // it should be equal to the identity hash code of the object.
        assertEquals("hashCode should equal System.identityHashCode for this implementation",
                System.identityHashCode(node1), node1.hashCode());

        // Different instances are not required to have different hash codes,
        // but we can at least verify that calling hashCode does not throw and returns an int.
        int hash2 = node2.hashCode(); // just to ensure no exception
        // No further assertion needed; the test passes if no exception is thrown and previous asserts hold.
    }
}
