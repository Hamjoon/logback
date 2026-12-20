package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Tests for {@link Token#getOptionsList()}.
 */
public class Token_getOptionsList_3_STest {

    @Test
    public void testGetOptionsList() {
        // Create a token of type LITERAL (any type works for this test)
        Token token = new Token(Token.LITERAL, "sample");

        // Initially the options list should be null (no options added yet)
        assertNull("Options list should be null before any option is added", token.getOptionsList());

        // Add a couple of options
        token.addOption("firstOption");
        token.addOption("secondOption");

        // Retrieve the options list
        List<String> options = token.getOptionsList();

        // The list should now be non‑null and contain exactly the added options in order
        assertNotNull("Options list should not be null after adding options", options);
        assertEquals("Options list should contain exactly 2 elements", 2, options.size());
        assertThat("Options list should contain the expected values in order",
                options, Matchers.contains("firstOption", "secondOption"));
    }
}
