package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SimpleKeywordNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // two nodes with the same keyword must have identical hash codes
        SimpleKeywordNode nodeA = new SimpleKeywordNode("date");
        SimpleKeywordNode nodeB = new SimpleKeywordNode("date");
        // a node with a different keyword should (very likely) have a different hash code
        SimpleKeywordNode nodeC = new SimpleKeywordNode("level");

        // consistency: repeated calls return the same value
        int firstHash = nodeA.hashCode();
        assertEquals(firstHash, nodeA.hashCode());

        // equality of hash codes for equal objects
        assertThat(nodeA.hashCode(), Matchers.equalTo(nodeB.hashCode()));

        // inequality of hash codes for non‑equal objects (not a strict contract, but expected here)
        assertThat(nodeA.hashCode(), Matchers.not(Matchers.equalTo(nodeC.hashCode())));
    }
}
