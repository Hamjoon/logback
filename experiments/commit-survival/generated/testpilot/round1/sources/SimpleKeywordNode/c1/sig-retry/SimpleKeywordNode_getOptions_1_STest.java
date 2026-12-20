package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

public class SimpleKeywordNode_getOptions_1_STest {

    @Test
    public void testGetOptions() {
        // Create a token – the actual type/value are irrelevant for this test
        Token token = new Token(Token.LITERAL, "dummy");

        // Prepare a list of options to be supplied to the node
        List<String> expectedOptions = Arrays.asList("optA", "optB", "optC");

        // Instantiate the SimpleKeywordNode with the token type and the options list
        SimpleKeywordNode node = new SimpleKeywordNode(token.getType(), expectedOptions);

        // Retrieve the options via the method under test
        List<String> actualOptions = node.getOptions();

        // Verify that the returned list is exactly the one we passed in
        assertSame("The returned list should be the same instance supplied to the constructor",
                expectedOptions, actualOptions);
        // Additionally, verify content equality using Hamcrest matcher
        assertThat("The content of the options list should match the expected values",
                actualOptions, Matchers.equalTo(expectedOptions));
    }
}
