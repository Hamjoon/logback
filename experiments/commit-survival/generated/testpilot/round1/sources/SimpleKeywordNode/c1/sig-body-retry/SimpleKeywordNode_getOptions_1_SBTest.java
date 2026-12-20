package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SimpleKeywordNode_getOptions_1_SBTest {

    @Test
    public void testGetOptions() {
        // Prepare a list of options
        List<String> expectedOptions = new ArrayList<>();
        expectedOptions.add("opt1");
        expectedOptions.add("opt2");

        // Create a SimpleKeywordNode with those options.
        // The first argument is the token type (int). The actual value is irrelevant for this test,
        // so we use a dummy value (e.g., 0).
        SimpleKeywordNode nodeWithOptions = new SimpleKeywordNode(0, expectedOptions);

        // Verify that getOptions returns the same list (by content)
        List<String> actualOptions = nodeWithOptions.getOptions();
        assertEquals(
                "Returned options list should match the one supplied to the constructor",
                expectedOptions,
                actualOptions
        );

        // Also verify order and content using Hamcrest matcher
        assertThat(actualOptions, Matchers.contains("opt1", "opt2"));

        // Create a node with an empty options list and verify the result is empty
        SimpleKeywordNode nodeWithoutOptions = new SimpleKeywordNode(0, Collections.emptyList());
        assertTrue(
                "Options list should be empty when constructed with an empty list",
                nodeWithoutOptions.getOptions().isEmpty()
        );
    }
}
