package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class StringCollectionUtilTest {

    /* --------------------------------------------------------------------- *
     *  retainMatching – var‑args overload                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void retainMatching_varargs_basicPattern() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "bar", "baz", "qux"));
        StringCollectionUtil.retainMatching(values, "ba.*"); // keep bar & baz

        assertThat(values, containsInAnyOrder("bar", "baz"));
    }

    @Test
    public void retainMatching_varargs_multiplePatternsWithOverlap() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        // “beta” matches first pattern, “.*a” matches alpha, gamma, delta
        StringCollectionUtil.retainMatching(values, "beta", ".*a");

        // All elements match at least one pattern, order is not guaranteed
        assertThat(values, containsInAnyOrder("alpha", "beta", "gamma", "delta"));
    }

    @Test
    public void retainMatching_varargs_emptyPatternArrayLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.retainMatching(values); // no patterns supplied
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test
    public void retainMatching_varargs_noMatchResultsInEmptyCollection() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "mouse"));
        StringCollectionUtil.retainMatching(values, "elephant");
        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_varargs_preservesDuplicates() {
        List<String> values = new ArrayList<>(Arrays.asList("dup", "dup", "unique"));
        StringCollectionUtil.retainMatching(values, "dup");
        // Both “dup” entries must stay
        assertEquals(2, values.size());
        assertThat(values, everyItem(equalTo("dup")));
    }

    /* --------------------------------------------------------------------- *
     *  retainMatching – Collection‑based overload                           *
     * --------------------------------------------------------------------- */

    @Test
    public void retainMatching_collection_basicPattern() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "apricot", "banana"));
        Collection<String> patterns = Arrays.asList("ap.*"); // matches apple & apricot
        StringCollectionUtil.retainMatching(values, patterns);

        assertThat(values, containsInAnyOrder("apple", "apricot"));
    }

    @Test
    public void retainMatching_collection_emptyPatternCollectionDoesNothing() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> emptyPatterns = Arrays.asList(); // empty
        StringCollectionUtil.retainMatching(values, emptyPatterns);
        assertThat(values, containsInAnyOrder("x", "y"));
    }

    @Test
    public void retainMatching_collection_fullMatchRequirement() {
        List<String> values = new ArrayList<>(Arrays.asList("prefix-suffix", "suffix", "prefix-"));
        // Pattern ".*-suffix" matches only the first element (full match required)
        StringCollectionUtil.retainMatching(values, ".*-suffix");
        assertThat(values, contains("prefix-suffix"));
    }

    /* --------------------------------------------------------------------- *
     *  removeMatching – var‑args overload                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void removeMatching_varargs_basicPattern() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue", "yellow"));
        StringCollectionUtil.removeMatching(values, ".*e"); // remove red, green, blue, yellow (all end with e)
        // No element ends with 'e' except "blue" and "yellow"
        assertThat(values, containsInAnyOrder("red", "green"));
    }

    @Test
    public void removeMatching_varargs_multiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "caterpillar", "dog", "catalog"));
        // "cat.*" matches cat, caterpillar, catalog
        StringCollectionUtil.removeMatching(values, "cat.*", "dog");
        assertTrue(values.isEmpty());
    }

    @Test
    public void removeMatching_varargs_emptyPatternArrayLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values); // no patterns
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    @Test
    public void removeMatching_varargs_noMatchLeavesCollectionIntact() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.removeMatching(values, "three");
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test
    public void removeMatching_varargs_preservesNonMatchingDuplicates() {
        List<String> values = new ArrayList<>(Arrays.asList("keep", "keep", "discard"));
        StringCollectionUtil.removeMatching(values, "discard");
        assertEquals(2, values.size());
        assertThat(values, everyItem(equalTo("keep")));
    }

    /* --------------------------------------------------------------------- *
     *  removeMatching – Collection‑based overload                           *
     * --------------------------------------------------------------------- */

    @Test
    public void removeMatching_collection_basicPattern() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        Collection<String> patterns = Arrays.asList("a.*"); // matches alpha & gamma
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, contains("beta"));
    }

    @Test
    public void removeMatching_collection_emptyPatternCollectionDoesNothing() {
        List<String> values = new ArrayList<>(Arrays.asList("p", "q"));
        Collection<String> emptyPatterns = Arrays.asList(); // empty
        StringCollectionUtil.removeMatching(values, emptyPatterns);
        assertThat(values, containsInAnyOrder("p", "q"));
    }

    @Test
    public void removeMatching_collection_patternMatchesWholeStringOnly() {
        List<String> values = new ArrayList<>(Arrays.asList("abc", "abcd", "zabc"));
        // "^abc$" matches only the exact string "abc"
        StringCollectionUtil.removeMatching(values, "^abc$");
        assertThat(values, containsInAnyOrder("abcd", "zabc"));
    }
}
