package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SimpleKeywordNode#toString()}.
 */
public class SimpleKeywordNode_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a SimpleKeywordNode with a known keyword
        String keyword = "TEST_KEYWORD";
        SimpleKeywordNode node = new SimpleKeywordNode(keyword);

        // Act: obtain its string representation
        String result = node.toString();

        // Assert: the result should contain the expected prefix and the keyword
        assertThat("toString should contain the prefix \"KeyWord\"",
                result, Matchers.containsString("KeyWord"));
        assertThat("toString should contain the supplied keyword",
                result, Matchers.containsString(keyword));
    }
}
