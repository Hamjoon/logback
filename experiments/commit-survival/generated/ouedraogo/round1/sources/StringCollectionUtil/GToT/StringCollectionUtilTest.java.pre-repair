package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.regex.PatternSyntaxException;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringCollectionUtil}.
 * <p>
 * The suite covers:
 * <ul>
 *   <li>basic functionality of all four public static methods</li>
 *   <li>edge‑case handling (empty collections, null arguments, duplicate values)</li>
 *   <li>exception propagation for malformed regular expressions</li>
 * </ul>
 */
public class StringCollectionUtilTest {

    /* -------------------------------------------------------------
     *  retainMatching(Collection<String>, String...)
     * ------------------------------------------------------------- */

    @Test
    public void retainMatchingVarargs_BasicMatch() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot"));
        StringCollectionUtil.retainMatching(values, "a.*"); // matches apple & apricot
        assertThat(values, containsInAnyOrder("apple", "apricot"));
    }

    @Test
    public void retainMatchingVarargs_EmptyPatterns_NoChange() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.retainMatching(values); // no patterns supplied
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test(expected = NullPointerException.class)
    public void retainMatchingVarargs_NullValues_ThrowsNPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void retainMatchingVarargs_NullPatternArray_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("x"));
        StringCollectionUtil.retainMatching(values, (String[]) null);
    }

    @Test(expected = PatternSyntaxException.class)
    public void retainMatchingVarargs_InvalidRegex_ThrowsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.retainMatching(values, "*invalid");
    }

    @Test
    public void retainMatchingVarargs_DuplicateValuesPreserved() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "a", "b"));
        StringCollectionUtil.retainMatching(values, "a");
        // Both "a" entries should stay
        assertEquals(2, values.size());
        assertThat(values, everyItem(equalTo("a")));
    }

    /* -------------------------------------------------------------
     *  retainMatching(Collection<String>, Collection<String>)
     * ------------------------------------------------------------- */

    @Test
    public void retainMatchingCollection_BasicMatch() {
        List<String> values = new ArrayList<>(Arrays.asList("banana", "cherry", "date"));
        Collection<String> patterns = Arrays.asList("b.*", "c.*");
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("banana", "cherry"));
    }

    @Test
    public void retainMatchingCollection_EmptyPatterns_NoChange() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> patterns = Arrays.asList(); // empty
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("x", "y"));
    }

    @Test(expected = NullPointerException.class)
    public void retainMatchingCollection_NullValues_ThrowsNPE() {
        Collection<String> patterns = Arrays.asList(".*");
        StringCollectionUtil.retainMatching(null, patterns);
    }

    @Test(expected = NullPointerException.class)
    public void retainMatchingCollection_NullPatterns_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.retainMatching(values, null);
    }

    @Test(expected = PatternSyntaxException.class)
    public void retainMatchingCollection_InvalidRegex_ThrowsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("foo"));
        Collection<String> patterns = Arrays.asList("[unclosed");
        StringCollectionUtil.retainMatching(values, patterns);
    }

    /* -------------------------------------------------------------
     *  removeMatching(Collection<String>, String...)
     * ------------------------------------------------------------- */

    @Test
    public void removeMatchingVarargs_BasicMatch() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "bar", "baz"));
        StringCollectionUtil.removeMatching(values, "b.*"); // removes bar & baz
        assertThat(values, containsInAnyOrder("foo"));
    }

    @Test
    public void removeMatchingVarargs_EmptyPatterns_NoChange() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.removeMatching(values); // no patterns
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test(expected = NullPointerException.class)
    public void removeMatchingVarargs_NullValues_ThrowsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void removeMatchingVarargs_NullPatternArray_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("x"));
        StringCollectionUtil.removeMatching(values, (String[]) null);
    }

    @Test(expected = PatternSyntaxException.class)
    public void removeMatchingVarargs_InvalidRegex_ThrowsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.removeMatching(values, "*bad");
    }

    @Test
    public void removeMatchingVarargs_AllMatch_ResultsEmpty() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values, ".*"); // matches everything
        assertTrue(values.isEmpty());
    }

    /* -------------------------------------------------------------
     *  removeMatching(Collection<String>, Collection<String>)
     * ------------------------------------------------------------- */

    @Test
    public void removeMatchingCollection_BasicMatch() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "bar", "baz"));
        Collection<String> patterns = Arrays.asList("foo", "baz");
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("bar"));
    }

    @Test
    public void removeMatchingCollection_EmptyPatterns_NoChange() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> patterns = Arrays.asList(); // empty
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    @Test(expected = NullPointerException.class)
    public void removeMatchingCollection_NullValues_ThrowsNPE() {
        Collection<String> patterns = Arrays.asList(".*");
        StringCollectionUtil.removeMatching(null, patterns);
    }

    @Test(expected = NullPointerException.class)
    public void removeMatchingCollection_NullPatterns_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("x"));
        StringCollectionUtil.removeMatching(values, null);
    }

    @Test(expected = PatternSyntaxException.class)
    public void removeMatchingCollection_InvalidRegex_ThrowsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("y"));
        Collection<String> patterns = Arrays.asList("[bad");
        StringCollectionUtil.removeMatching(values, patterns);
    }

    @Test
    public void removeMatchingCollection_DuplicateValuesAllRemoved() {
        List<String> values = new ArrayList<>(Arrays.asList("dup", "dup", "keep"));
        Collection<String> patterns = Arrays.asList("dup");
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("keep"));
    }
}
