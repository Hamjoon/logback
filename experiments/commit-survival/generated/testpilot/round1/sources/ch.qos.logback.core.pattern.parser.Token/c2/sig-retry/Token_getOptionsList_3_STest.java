package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Tests for {@link Token#getOptionsList()}.
 */
public class Token_getOptionsList_3_STest {

    @Test
    public void testGetOptionsList() throws Exception {
        // Create a token of type LITERAL (any type works for this test)
        Token token = new Token(Token.LITERAL, "sample");

        // Initially the options list should be null (no options added yet)
        assertNull("Options list should be null before any option is added", token.getOptionsList());

        // -----------------------------------------------------------------
        // The original test used token.addOption(...), but the current
        // version of {@link Token} does not expose such a method.  Instead,
        // we populate the private {@code optionsList} field via reflection.
        // -----------------------------------------------------------------
        Field optionsField = Token.class.getDeclaredField("optionsList");
        optionsField.setAccessible(true);

        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        optionsField.set(token, options);

        // Retrieve the options list
        List<String> retrieved = token.getOptionsList();

        // The list should now be non‑null and contain exactly the added options in order
        assertNotNull("Options list should not be null after adding options", retrieved);
        assertEquals("Options list should contain exactly 2 elements", 2, retrieved.size());
        assertThat("Options list should contain the expected values in order",
                retrieved, Matchers.contains("firstOption", "secondOption"));
    }
}
