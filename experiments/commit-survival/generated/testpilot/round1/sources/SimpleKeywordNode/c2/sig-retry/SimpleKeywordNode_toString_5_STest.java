package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // Normal keyword
        SimpleKeywordNode node = new SimpleKeywordNode("msg");
        assertEquals("KeyWord(msg,null)", node.toString());

        // Empty keyword (edge case)
        SimpleKeywordNode emptyNode = new SimpleKeywordNode("");
        assertEquals("KeyWord(,null)", emptyNode.toString());
    }
}
