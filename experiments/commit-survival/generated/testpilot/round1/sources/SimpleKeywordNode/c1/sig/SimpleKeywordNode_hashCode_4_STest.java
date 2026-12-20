package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleKeywordNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create nodes with identical keywords
        SimpleKeywordNode nodeA = new SimpleKeywordNode("timestamp");
        SimpleKeywordNode nodeB = new SimpleKeywordNode("timestamp");
        // Create a node with a different keyword
        SimpleKeywordNode nodeC = new SimpleKeywordNode("level");

        // hashCode must be consistent for the same object
        int firstHash = nodeA.hashCode();
        assertEquals(firstHash, nodeA.hashCode());

        // Nodes with the same keyword should produce the same hash code
        assertEquals(nodeA.hashCode(), nodeB.hashCode());

        // Nodes with different keywords should (very likely) produce different hash codes
        // Using Hamcrest to express the expectation without making the test flaky on rare collisions
        assertThat(nodeA.hashCode(), not(equalTo(nodeC.hashCode())));
    }
}
