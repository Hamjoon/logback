package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // Normal keyword
        SimpleKeywordNode node = new SimpleKeywordNode("msg");
        assertEquals("SimpleKeywordNode(msg)", node.toString());

        // Empty keyword (edge case)
        SimpleKeywordNode emptyNode = new SimpleKeywordNode("");
        assertEquals("SimpleKeywordNode()", emptyNode.toString());
    }
}
