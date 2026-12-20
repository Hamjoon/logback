package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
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

        // Create a Token with those options (type and value are arbitrary for this test)
        Token token = new Token(0, "dummyValue", expectedOptions);

        // Retrieve the options list from the token
        List<String> actualOptions = token.getOptionsList();

        // Verify that the returned list is equal to the one supplied at construction
        assertEquals("The options list returned by getOptionsList() should match the one supplied to the constructor",
                     expectedOptions, actualOptions);
    }
}
