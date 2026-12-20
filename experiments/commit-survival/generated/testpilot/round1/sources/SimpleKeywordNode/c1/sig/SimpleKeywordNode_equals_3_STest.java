package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_equals_3_STest {

    @Test
    public void testEquals() {
        // equal objects – same type and same keyword
        SimpleKeywordNode nodeA = new SimpleKeywordNode(1, "keyword");
        SimpleKeywordNode nodeB = new SimpleKeywordNode(1, "keyword");
        assertTrue("Objects with same type and keyword should be equal", nodeA.equals(nodeB));
        assertTrue("Symmetry: B should equal A", nodeB.equals(nodeA));
        assertTrue("Reflexivity: object should equal itself", nodeA.equals(nodeA));

        // different type
        SimpleKeywordNode nodeDiffType = new SimpleKeywordNode(2, "keyword");
        assertFalse("Objects with different type should not be equal", nodeA.equals(nodeDiffType));

        // different keyword
        SimpleKeywordNode nodeDiffKeyword = new SimpleKeywordNode(1, "other");
        assertFalse("Objects with different keyword should not be equal", nodeA.equals(nodeDiffKeyword));

        // null comparison
        assertFalse("Object should not be equal to null", nodeA.equals(null));

        // different class comparison
        assertFalse("Object should not be equal to an instance of another class", nodeA.equals("keyword"));
    }
}
