package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(Collection, String...)}.
 */
public class StringCollectionUtil_retainMatching_1_SBTest {

    @Test
    public void testRetainMatching() {
        // ----- Scenario 1 : single wildcard pattern -----
        List<String> values1 = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry", "date"));
        String[] patterns1 = new String[] { "a*" }; // keep strings that start with 'a'

        // invoke the method under test and capture the returned collection
        Collection<String> result1 = StringCollectionUtil.retainMatching(values1, patterns1);

        // verify that only the matching elements remain
        assertThat(result1, Matchers.containsInAnyOrder("apple", "apricot"));

        // ----- Scenario 2 : multiple patterns (prefix and suffix) -----
        List<String> values2 = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry", "date", "blueberry"));
        String[] patterns2 = new String[] { "*e", "b*" }; // keep strings ending with 'e' or starting with 'b'

        // invoke the method under test and capture the returned collection
        Collection<String> result2 = StringCollectionUtil.retainMatching(values2, patterns2);

        // expected: "apple" (ends with e), "banana" (starts with b), "cherry" (ends with e), "blueberry" (starts with b)
        assertThat(result2, Matchers.containsInAnyOrder("apple", "banana", "cherry", "blueberry"));
    }
}
