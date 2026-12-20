package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // Simple keyword without escape
        SimpleKeywordNode nodePlain = new SimpleKeywordNode(0, "msg");
        assertEquals("%msg", nodePlain.toString());

        // Simple keyword with escape flag set to true
        SimpleKeywordNode nodeEscaped = new SimpleKeywordNode(0, "msg", true);
        assertEquals("%(msg)", nodeEscaped.toString());

        // Ensure that explicitly passing false for escape yields the same result as the default constructor
        SimpleKeywordNode nodeExplicitFalse = new SimpleKeywordNode(0, "msg", false);
        assertEquals("%msg", nodeExplicitFalse.toString());
    }
}
