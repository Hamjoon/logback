package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a SimpleKeywordNode instance with an arbitrary keyword.
        SimpleKeywordNode node = new SimpleKeywordNode("myKeyword");

        // Capture the hash code on first call.
        int firstHash = node.hashCode();

        // The hash code must be consistent across multiple invocations.
        int secondHash = node.hashCode();
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);

        // The hash code should be a valid int (no special requirement, just sanity check).
        // For example, it should not be the default value of 0 for a newly created object
        // unless the JVM happens to assign it, which is extremely unlikely.
        // This assertion guards against accidental changes to the implementation.
        assertNotEquals("hashCode should not be the default 0 value", 0, firstHash);
    }
}
