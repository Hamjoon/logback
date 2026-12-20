package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#getOptions()}.
 */
public class SimpleKeywordNode_getOptions_1_STest {

    @Test
    public void testGetOptions() {
        // Arrange: create a token and a list of options
        Token token = new Token(0, "myKeyword");
        List<String> expectedOptions = new ArrayList<>();
        expectedOptions.add("opt1");
        expectedOptions.add("opt2");

        // Act: instantiate the node and retrieve its options.
        // The SimpleKeywordNode constructor expects the token type (int) as the first argument,
        // followed by the Token instance and the options list.
        SimpleKeywordNode node = new SimpleKeywordNode(token.getType(), token, expectedOptions);
        List<String> actualOptions = node.getOptions();

        // Assert: the returned list is the same instance and contains the expected values
        assertSame(
                "The options list should be the same instance passed to the constructor",
                expectedOptions,
                actualOptions);
        assertThat(
                "The options list should contain the expected elements in order",
                actualOptions,
                Matchers.contains("opt1", "opt2"));
        assertEquals(
                "The size of the options list should be 2",
                2,
                actualOptions.size());
    }
}
