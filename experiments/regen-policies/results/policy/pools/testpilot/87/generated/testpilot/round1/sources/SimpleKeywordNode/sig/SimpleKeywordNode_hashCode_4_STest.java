package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Two nodes with the same keyword should have identical hash codes
        SimpleKeywordNode nodeA = new SimpleKeywordNode("keyword");
        SimpleKeywordNode nodeB = new SimpleKeywordNode("keyword");
        assertEquals("Hash codes must be equal for equal keywords", nodeA.hashCode(), nodeB.hashCode());

        // Nodes with different keywords should (very likely) have different hash codes
        SimpleKeywordNode nodeC = new SimpleKeywordNode("different");
        // Not a strict requirement of hashCode, but for this implementation it holds
        assertNotEquals("Hash codes should differ for different keywords", nodeA.hashCode(), nodeC.hashCode());
    }
}
