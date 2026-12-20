package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a SimpleKeywordNode with a known keyword.
        // The constructor signature in Logback is (int start, int end, String keyword).
        SimpleKeywordNode node = new SimpleKeywordNode(0, 3, "msg");

        // Act: invoke toString().
        String result = node.toString();

        // Assert: the string representation should be the keyword prefixed with '%'.
        assertEquals("%msg", result);
    }
}
