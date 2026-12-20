package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a SimpleKeywordNode instance with a sample keyword.
        SimpleKeywordNode node = new SimpleKeywordNode("sampleKeyword");

        // SimpleKeywordNode overrides hashCode() to return the hash code of its keyword.
        int expected = "sampleKeyword".hashCode();
        int actual = node.hashCode();

        // Verify that the returned hash code matches the expected value.
        assertEquals("hashCode should return the keyword's hash code", expected, actual);

        // Verify that repeated calls return the same value (consistency).
        assertEquals("hashCode should be consistent across multiple invocations",
                actual, node.hashCode());
    }
}
