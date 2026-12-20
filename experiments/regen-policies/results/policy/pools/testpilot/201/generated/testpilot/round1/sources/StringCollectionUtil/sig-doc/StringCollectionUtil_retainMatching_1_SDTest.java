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
        // Arrange: a mutable collection with a mix of matching and non‑matching strings
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple",    // matches "^a.*"
                "banana",   // does not match any pattern
                "apricot",  // matches "^a.*"
                "cherry",   // matches ".*rry$"
                "date"      // does not match any pattern
        ));

        // Act: retain only those strings that match at least one of the supplied regexes
        String[] patterns = new String[] { "^a.*", ".*rry$" };
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: the collection now contains exactly the matching elements, order is not important
        assertThat(values, Matchers.containsInAnyOrder("apple", "apricot", "cherry"));
        // Also verify that the size is as expected
        assertEquals(3, values.size());
    }
}
