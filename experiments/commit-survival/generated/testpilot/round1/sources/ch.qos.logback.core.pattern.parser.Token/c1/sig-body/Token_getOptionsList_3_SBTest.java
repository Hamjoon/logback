package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Token#getOptionsList()}.
 */
public class Token_getOptionsList_3_SBTest {

    @Test
    public void testGetOptionsList() {
        // Prepare a list of options
        List<String> expectedOptions = new ArrayList<>();
        expectedOptions.add("firstOption");
        expectedOptions.add("secondOption");

        // Create a Token that carries the options list
        Token tokenWithOptions = new Token(0, "someValue", expectedOptions);

        // Verify that getOptionsList returns the same list instance and contents
        List<String> actualOptions = tokenWithOptions.getOptionsList();
        assertNotNull("Options list should not be null", actualOptions);
        assertSame("Returned list should be the same instance supplied to the constructor",
                expectedOptions, actualOptions);
        assertThat("Returned list should contain the expected elements in order",
                actualOptions, Matchers.contains("firstOption", "secondOption"));

        // Create a Token without providing an options list (using the two‑arg constructor)
        Token tokenWithoutOptions = new Token(1, "otherValue");

        // Verify that getOptionsList returns null when no options were supplied
        assertNull("Options list should be null when not supplied", tokenWithoutOptions.getOptionsList());
    }
}
