package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(Collection, String[])}.
 */
public class StringCollectionUtil_retainMatching_1_SDTest {

    @Test
    public void testRetainMatching() {
        // Arrange: a mutable collection with a mix of strings
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // starts with 'a' and ends with 'e'
                "banana",  // does not match any pattern
                "cherry",  // does not match any pattern
                "date",    // ends with 'e'
                "apricot"  // starts with 'a'
        ));

        // Act: retain only those strings that start with 'a' or end with 'e'
        String[] patterns = new String[] { "^a.*", ".*e$" };
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: the collection should contain exactly the matching elements,
        // order is not guaranteed because the method works on the supplied collection.
        assertThat(values, Matchers.containsInAnyOrder("apple", "apricot", "date"));
        // Also verify the size is as expected
        assertEquals(3, values.size());

        // Additional sanity check: ensure that a non‑matching element is indeed absent
        assertFalse(values.contains("banana"));
        assertFalse(values.contains("cherry"));
    }
}
