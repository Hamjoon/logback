package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link Token#getOptionsList()}.
 */
public class Token_getOptionsList_3_STest {

    @Test
    public void testGetOptionsList() {
        // Token with a non‑null options list
        Token tokenWithOptions = new Token(
                Token.LITERAL,
                "someValue",
                Arrays.asList("opt1", "opt2", "opt3")
        );
        List<String> optionsList = tokenWithOptions.getOptionsList();

        // Verify that the list reflects the supplied options
        assertEquals("Expected three options", 3, optionsList.size());
        assertEquals("opt1", optionsList.get(0));
        assertEquals("opt2", optionsList.get(1));
        assertEquals("opt3", optionsList.get(2));

        // Token with a null options list – should yield an empty list
        Token tokenWithoutOptions = new Token(Token.LITERAL, "otherValue", null);
        List<String> emptyList = tokenWithoutOptions.getOptionsList();

        assertNotNull("List should never be null", emptyList);
        assertTrue("List should be empty when options are null", emptyList.isEmpty());
    }
}
