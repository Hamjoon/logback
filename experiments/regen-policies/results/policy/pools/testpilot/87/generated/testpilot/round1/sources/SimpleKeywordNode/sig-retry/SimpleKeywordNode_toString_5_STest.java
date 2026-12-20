package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a SimpleKeywordNode with a known keyword.
        // The available constructors are SimpleKeywordNode(Object) and SimpleKeywordNode(int, Object).
        // We use the (int, Object) constructor, passing the start index and the keyword string.
        SimpleKeywordNode node = new SimpleKeywordNode(0, "msg");

        // Act: invoke toString().
        String result = node.toString();

        // Assert: the string representation should be the keyword prefixed with '%'.
        assertEquals("%msg", result);
    }
}
