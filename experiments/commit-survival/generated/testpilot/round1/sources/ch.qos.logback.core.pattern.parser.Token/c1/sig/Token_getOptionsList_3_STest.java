package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class Token_getOptionsList_3_STest {

    @Test
    public void testGetOptionsList() {
        // Token with a comma‑separated options string (including extra spaces)
        Token tokenWithOptions = new Token(Token.LITERAL, "  foo ,bar,baz  ", 0, 0);
        List<String> options = tokenWithOptions.getOptionsList();

        // The options should be split on commas and trimmed
        assertEquals("Expected three options after splitting", 3, options.size());
        assertEquals("foo", options.get(0));
        assertEquals("bar", options.get(1));
        assertEquals("baz", options.get(2));

        // Subsequent calls must return the same cached list instance
        List<String> secondCall = tokenWithOptions.getOptionsList();
        assertSame("getOptionsList should cache the result", options, secondCall);

        // Token with a null value should yield an empty list (not null)
        Token tokenWithoutOptions = new Token(Token.LITERAL, null, 0, 0);
        List<String> empty = tokenWithoutOptions.getOptionsList();
        assertNotNull("Empty options list must not be null", empty);
        assertTrue("Options list should be empty when token value is null", empty.isEmpty());
    }
}
