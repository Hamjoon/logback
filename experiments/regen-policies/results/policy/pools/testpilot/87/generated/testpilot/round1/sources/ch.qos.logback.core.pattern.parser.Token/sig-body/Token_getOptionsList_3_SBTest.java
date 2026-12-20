package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link Token#getOptionsList()}.
 */
public class Token_getOptionsList_3_SBTest {

    @Test
    public void testGetOptionsList() {
        // Prepare a mutable list of options
        List<String> originalOptions = new ArrayList<>(Arrays.asList("optA", "optB"));

        // Create a Token that carries the above options list
        Token token = new Token(1, "someValue", originalOptions);

        // The getter should return the exact same list instance (no copy)
        List<String> returnedOptions = token.getOptionsList();
        assertThat(returnedOptions, Matchers.sameInstance(originalOptions));

        // The content of the list must be as expected
        assertEquals(2, returnedOptions.size());
        assertEquals("optA", returnedOptions.get(0));
        assertEquals("optB", returnedOptions.get(1));

        // Modifying the returned list must affect the original list held by the token
        returnedOptions.add("optC");
        assertEquals(3, originalOptions.size());
        assertEquals("optC", originalOptions.get(2));
    }
}
