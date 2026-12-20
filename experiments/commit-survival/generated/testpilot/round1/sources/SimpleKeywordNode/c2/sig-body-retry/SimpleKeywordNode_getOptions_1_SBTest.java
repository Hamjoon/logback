package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fixed test for {@link SimpleKeywordNode#getOptions()}.
 *
 * The original test tried to use a non‑existent constructor
 * {@code SimpleKeywordNode(int, String, List<String>)}.
 * In the actual Logback implementation a {@code SimpleKeywordNode}
 * is created from a {@link Token} instance.  Therefore the test now
 * builds appropriate {@code Token} objects (with and without options)
 * and passes them to the available constructors.
 */
public class SimpleKeywordNode_getOptions_1_SBTest {

    @Test
    public void testGetOptions() {
        // ----- scenario 1: non‑null option list -----
        List<String> expectedOptions = new ArrayList<>(Arrays.asList("opt1", "opt2"));
        // Token constructor: Token(int type, String text, List<String> options)
        Token tokenWithOptions = new Token(0, "keyword", expectedOptions);
        // SimpleKeywordNode has a constructor that accepts a Token (as Object)
        SimpleKeywordNode nodeWithOptions = new SimpleKeywordNode(tokenWithOptions);

        List<String> actualOptions = nodeWithOptions.getOptions();

        assertNotNull("Options list should not be null", actualOptions);
        assertEquals("Options list size should match", expectedOptions.size(), actualOptions.size());
        // verify the content and order
        assertThat("Options list content", actualOptions, Matchers.contains("opt1", "opt2"));

        // ----- scenario 2: null option list -----
        Token tokenWithNull = new Token(0, "keyword", null);
        SimpleKeywordNode nodeWithNull = new SimpleKeywordNode(tokenWithNull);
        assertNull("Options list should be null when constructed with null", nodeWithNull.getOptions());
    }
}
