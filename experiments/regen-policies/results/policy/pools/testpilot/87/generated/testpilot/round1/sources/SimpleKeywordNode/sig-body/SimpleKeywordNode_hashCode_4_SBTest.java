package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a SimpleKeywordNode instance with a sample keyword.
        SimpleKeywordNode node = new SimpleKeywordNode("sampleKeyword");

        // The hashCode implementation delegates to super.hashCode(),
        // which for the default Object implementation is the identity hash code.
        int expected = System.identityHashCode(node);
        int actual = node.hashCode();

        // Verify that the returned hash code matches the identity hash code.
        assertEquals("hashCode should return the identity hash code", expected, actual);

        // Verify that repeated calls return the same value (consistency).
        assertEquals("hashCode should be consistent across multiple invocations",
                actual, node.hashCode());
    }
}
