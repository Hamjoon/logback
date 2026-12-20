package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(java.util.Collection, java.util.Collection)}.
 */
public class StringCollectionUtil_retainMatching_2_STest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: values that match at least one pattern are retained.
        List<String> values = new ArrayList<>(Arrays.asList("foobar", "foo123", "baz", "bar"));
        List<String> patterns = Arrays.asList("foo.*", "bar");
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, Matchers.containsInAnyOrder("foobar", "foo123", "bar"));

        // Scenario 2: an empty pattern collection should leave the values collection unchanged.
        List<String> values2 = new ArrayList<>(Arrays.asList("alpha", "beta"));
        List<String> emptyPatterns = Collections.emptyList();
        StringCollectionUtil.retainMatching(values2, emptyPatterns);
        // The method does not clear the collection when no patterns are supplied,
        // so we verify that the original values are still present.
        assertThat(values2, Matchers.containsInAnyOrder("alpha", "beta"));
    }
}
