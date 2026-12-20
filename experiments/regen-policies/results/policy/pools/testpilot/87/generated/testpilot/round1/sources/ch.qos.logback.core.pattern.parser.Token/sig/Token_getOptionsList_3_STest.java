package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link Token#getOptionsList()}.
 */
public class Token_getOptionsList_3_STest {

    @Test
    public void testGetOptionsList() {
        // Token with no options should return null
        Token tokenWithoutOptions = new Token(Token.LITERAL, "noOptions");
        assertNull("Expected null when no options have been set", tokenWithoutOptions.getOptionsList());

        // Token with options set via setOptions(...)
        Token tokenWithOptions = new Token(Token.LITERAL, "hasOptions");
        String[] opts = new String[] { "first", "second", "third" };
        tokenWithOptions.setOptions(opts);

        // First call creates the list
        List<String> firstCall = tokenWithOptions.getOptionsList();
        assertNotNull("Options list should not be null after setting options", firstCall);
        assertEquals("Options list size mismatch", opts.length, firstCall.size());
        assertEquals("First element mismatch", "first", firstCall.get(0));
        assertEquals("Second element mismatch", "second", firstCall.get(1));
        assertEquals("Third element mismatch", "third", firstCall.get(2));

        // Subsequent calls should return the same cached list instance
        List<String> secondCall = tokenWithOptions.getOptionsList();
        assertSame("Subsequent calls should return the same List instance", firstCall, secondCall);

        // Modifying the returned list should affect the cached list (as per current implementation)
        firstCall.add("fourth");
        assertEquals("List should reflect modifications", 4, tokenWithOptions.getOptionsList().size());
        assertEquals("Added element mismatch", "fourth", tokenWithOptions.getOptionsList().get(3));
    }
}
