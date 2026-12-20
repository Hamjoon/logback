package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a SimpleKeywordNode instance (the constructor takes the keyword string)
        SimpleKeywordNode node = new SimpleKeywordNode("testKeyword");

        // The hashCode implementation simply delegates to super.hashCode(),
        // which for Object is the identity hash code.
        int expected = System.identityHashCode(node);
        int actual = node.hashCode();

        // Verify that the returned hash code matches the identity hash code.
        assertEquals("hashCode should return the identity hash code", expected, actual);

        // Verify consistency: multiple invocations must return the same value.
        assertEquals("hashCode should be consistent across calls", actual, node.hashCode());
    }
}
