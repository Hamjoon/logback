package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // The keyword used to construct the node
        String keyword = "testKeyword";

        // Create a SimpleKeywordNode instance
        SimpleKeywordNode node = new SimpleKeywordNode(keyword);

        // SimpleKeywordNode's hashCode implementation is based on the keyword string.
        // Therefore the expected value is the hash code of the keyword itself.
        int expected = keyword.hashCode();
        int actual = node.hashCode();

        // Verify that the hash code matches the expected value.
        assertEquals("hashCode should be based on the keyword string", expected, actual);

        // Verify consistency: multiple invocations must return the same value.
        assertEquals("hashCode should be consistent across calls", actual, node.hashCode());
    }
}
