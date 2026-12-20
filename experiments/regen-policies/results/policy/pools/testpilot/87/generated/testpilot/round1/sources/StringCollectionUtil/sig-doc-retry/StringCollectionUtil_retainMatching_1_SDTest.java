package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(java.util.Collection, String[])}.
 */
public class StringCollectionUtil_retainMatching_1_SDTest {

    @Test
    public void testRetainMatching() {
        // ----- Scenario 1: matching with several regex patterns -----
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry"
        ));

        // Keep strings that start with 'a' or end with 'berry'
        StringCollectionUtil.retainMatching(values, "^a.*", ".*berry$");

        // Expected order is the original order of the retained elements
        assertThat(values, Matchers.contains("apple", "apricot", "blueberry"));

        // ----- Scenario 2: no patterns supplied (should leave the collection unchanged) -----
        List<String> values2 = new ArrayList<>(Arrays.asList("x", "y", "z"));
        // No patterns -> the method should not modify the collection
        StringCollectionUtil.retainMatching(values2);
        assertThat("Collection should remain unchanged when no patterns are provided",
                values2, Matchers.contains("x", "y", "z"));
    }
}
