package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(Collection, String...)}.
 */
public class StringCollectionUtil_retainMatching_1_SDTest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: patterns that match some elements
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "cherry", "date", "apricot"
        ));
        String[] patterns = new String[] { "^a.*", ".*e$" }; // starts with 'a' OR ends with 'e'

        StringCollectionUtil.retainMatching(values, patterns);

        // Expected: "apple" (starts with a & ends with e), "apricot" (starts with a), "date" (ends with e)
        assertThat(values, Matchers.containsInAnyOrder("apple", "apricot", "date"));
        assertEquals(3, values.size());

        // Scenario 2: empty pattern array should leave the collection unchanged
        Collection<String> otherValues = new ArrayList<>(Arrays.asList("x", "y", "z"));
        StringCollectionUtil.retainMatching(otherValues); // varargs empty

        // The collection should remain unchanged because no patterns were supplied.
        assertThat(otherValues, Matchers.containsInAnyOrder("x", "y", "z"));
        assertEquals(3, otherValues.size());
    }
}
