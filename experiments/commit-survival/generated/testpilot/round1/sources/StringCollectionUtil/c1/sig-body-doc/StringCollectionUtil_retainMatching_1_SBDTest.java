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
public class StringCollectionUtil_retainMatching_1_SBDTest {

    @Test
    public void testRetainMatching() {
        // ---- Scenario 1: retain values that match a simple regex ----
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry"
        ));
        // pattern that matches any string starting with 'a'
        String[] patterns = new String[] { "^a.*" };

        // invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // verify that only the matching elements remain
        assertThat(values, Matchers.containsInAnyOrder("apple", "apricot"));
        assertEquals(2, values.size());

        // ---- Scenario 2: no patterns supplied should clear the collection ----
        Collection<String> moreValues = new ArrayList<>(Arrays.asList(
                "dog", "cat", "mouse"
        ));
        // empty pattern array
        String[] emptyPatterns = new String[0];

        StringCollectionUtil.retainMatching(moreValues, emptyPatterns);

        // collection should be empty because nothing can match an empty pattern set
        assertTrue(moreValues.isEmpty());
    }
}
