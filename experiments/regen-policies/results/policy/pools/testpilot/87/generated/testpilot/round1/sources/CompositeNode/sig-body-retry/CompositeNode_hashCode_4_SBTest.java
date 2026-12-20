package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // CompositeNode requires a String argument for its constructor.
        CompositeNode node = new CompositeNode("test");

        // Capture hashCode values on successive calls
        int firstHash = node.hashCode();
        int secondHash = node.hashCode();

        // Verify that hashCode is consistent across multiple invocations
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);

        // Verify that the implementation delegates to Object.identityHashCode (as it calls super.hashCode())
        assertEquals("hashCode should match System.identityHashCode", System.identityHashCode(node), firstHash);
    }
}
