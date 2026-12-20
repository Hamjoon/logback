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
import java.util.regex.PatternSyntaxException;

/**
 * Comprehensive JUnit4 test suite for {@link StringCollectionUtil}.
 */
public class StringCollectionUtilTest {

    /* --------------------- retainMatching (varargs) --------------------- */

    @Test
    public void retainMatchingVarargs_simplePattern_retainsMatchingElements() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        StringCollectionUtil.retainMatching(values, "a.*"); // keep strings starting with 'a'
        assertThat(values, containsInAnyOrder("apple", "apricot"));
    }

    @Test
    public void retainMatchingVarargs_multiplePatterns_unionOfMatches() {
        List<String> values = new ArrayList<>(Arrays.asList("dog", "cat", "bird", "cow"));
        // keep strings ending with 'g' OR starting with 'c'
        StringCollectionUtil.retainMatching(values, ".*g", "^c.*");
        assertThat(values, containsInAnyOrder("dog", "cat", "cow"));
    }

    @Test
    public void retainMatchingVarargs_noPatternLeavesCollectionUnchanged() {
        List<String> original = new ArrayList<>(Arrays.asList("one", "two", "three"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(copy); // no patterns supplied
        assertEquals(original, copy);
    }

    @Test
    public void retainMatchingVarargs_noMatchesResultsInEmptyCollection() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        StringCollectionUtil.retainMatching(values, "z.*"); // nothing starts with 'z'
        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatchingVarargs_duplicateValuesPreservedWhenMatched() {
        List<String> values = new ArrayList<>(Arrays.asList("test", "demo", "test"));
        StringCollectionUtil.retainMatching(values, "test");
        // both occurrences of "test" should remain
        assertEquals(2, values.size());
        assertThat(values, contains("test", "test"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void retainMatchingVarargs_invalidRegexPropagatesException() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        // '[' is an illegal regex start without a closing bracket
        StringCollectionUtil.retainMatching(values, "[");
    }

    /* --------------------- retainMatching (Collection) --------------------- */

    @Test
    public void retainMatchingCollection_simplePattern_retainsMatchingElements() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue", "yellow"));
        Collection<String> patterns = Arrays.asList(".*e"); // ends with 'e'
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("red", "blue"));
    }

    @Test
    public void retainMatchingCollection_emptyPatternCollectionLeavesValuesUntouched() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> emptyPatterns = Arrays.asList();
        StringCollectionUtil.retainMatching(values, emptyPatterns);
        assertThat(values, containsInAnyOrder("x", "y"));
    }

    @Test
    public void retainMatchingCollection_multiplePatterns_unionOfMatches() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        Collection<String> patterns = Arrays.asList("^a", ".*a$"); // starts with a OR ends with a
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("alpha", "beta", "gamma", "delta"));
        // All strings contain an 'a' at start or end, verify all are kept
        assertEquals(4, values.size());
    }

    /* --------------------- removeMatching (varargs) --------------------- */

    @Test
    public void removeMatchingVarargs_simplePattern_removesMatchingElements() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "cow", "donkey"));
        StringCollectionUtil.removeMatching(values, "d.*"); // remove strings starting with 'd'
        assertThat(values, containsInAnyOrder("cat", "cow"));
    }

    @Test
    public void removeMatchingVarargs_multiplePatterns_unionOfRemovals() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three", "four"));
        // remove strings containing 'o' OR ending with 'e'
        StringCollectionUtil.removeMatching(values, ".*o.*", ".*e");
        assertThat(values, containsInAnyOrder("two"));
    }

    @Test
    public void removeMatchingVarargs_noPatternLeavesCollectionUnchanged() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(copy); // no patterns supplied
        assertEquals(original, copy);
    }

    @Test
    public void removeMatchingVarargs_noMatchesLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana"));
        StringCollectionUtil.removeMatching(values, "z.*"); // nothing matches
        assertThat(values, containsInAnyOrder("apple", "banana"));
    }

    @Test
    public void removeMatchingVarargs_duplicateValuesAllRemovedWhenMatched() {
        List<String> values = new ArrayList<>(Arrays.asList("dup", "unique", "dup"));
        StringCollectionUtil.removeMatching(values, "dup");
        assertThat(values, contains("unique"));
        assertEquals(1, values.size());
    }

    @Test(expected = PatternSyntaxException.class)
    public void removeMatchingVarargs_invalidRegexPropagatesException() {
        List<String> values = new ArrayList<>(Arrays.asList("x"));
        StringCollectionUtil.removeMatching(values, "*invalid*");
    }

    /* --------------------- removeMatching (Collection) --------------------- */

    @Test
    public void removeMatchingCollection_simplePattern_removesMatchingElements() {
        List<String> values = new ArrayList<>(Arrays.asList("spring", "summer", "autumn", "winter"));
        Collection<String> patterns = Arrays.asList(".*er"); // ends with 'er'
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("spring", "autumn"));
    }

    @Test
    public void removeMatchingCollection_emptyPatternCollectionLeavesValuesUntouched() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> emptyPatterns = Arrays.asList();
        StringCollectionUtil.removeMatching(values, emptyPatterns);
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    @Test
    public void removeMatchingCollection_multiplePatterns_unionOfRemovals() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        Collection<String> patterns = Arrays.asList("^a", ".*a$"); // starts with a OR ends with a
        StringCollectionUtil.removeMatching(values, patterns);
        // All strings either start or end with 'a', so collection should become empty
        assertTrue(values.isEmpty());
    }
}
