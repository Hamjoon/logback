package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // CompositeNode requires a String argument (its name or pattern). 
        // The actual value is irrelevant for the hashCode contract we are testing.
        CompositeNode node = new CompositeNode("test-node");

        // Capture the hash code on the first call.
        int firstHash = node.hashCode();

        // The hashCode contract requires that repeated invocations return the same value.
        int secondHash = node.hashCode();

        // Verify that the hash code is consistent across calls.
        assertEquals(
            "CompositeNode.hashCode() should be consistent across multiple invocations",
            firstHash,
            secondHash
        );
    }
}
