package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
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
        List<String> expectedOptions = new ArrayList<>(Arrays.asList("optA", "optB", "optC"));

        // Create a Token that carries the options list
        Token token = new Token(42, "sampleValue", expectedOptions);

        // Retrieve the options list from the token
        List<String> actualOptions = token.getOptionsList();

        // The returned list should be equal to the one supplied at construction
        assertEquals("The options list returned by getOptionsList() should match the supplied list",
                expectedOptions, actualOptions);

        // It should be the same instance (Token does not copy the list)
        assertSame("The returned list should be the same instance that was passed to the constructor",
                expectedOptions, actualOptions);

        // Mutating the original list should be reflected in the token's view,
        // confirming that the token stores a reference, not a defensive copy.
        expectedOptions.add("optD");
        assertEquals("After mutating the original list, the token's options list should reflect the change",
                expectedOptions, token.getOptionsList());
    }
}
