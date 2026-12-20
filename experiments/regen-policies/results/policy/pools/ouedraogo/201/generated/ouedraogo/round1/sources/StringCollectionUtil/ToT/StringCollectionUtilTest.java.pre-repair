package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class StringCollectionUtilTest {

    /* ---------------------------------------------------------------------- */
    /* retainMatching(Collection<String>, String...)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void retainMatching_Varargs_MatchesSomeValues() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "cherry", "date", "eggplant"));
        // keep only words that start with a vowel
        StringCollectionUtil.retainMatching(values, "^[aeiou].*");
        assertThat(values, contains("apple", "eggplant"));
    }

    @Test
    public void retainMatching_Varargs_NoPatternMatches() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three"));
        // pattern that matches nothing
        StringCollectionUtil.retainMatching(values, "^z.*$");
        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_Varargs_EmptyPatternsDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(copy); // no varargs supplied
        assertEquals(original, copy);
    }

    @Test
    public void retainMatching_Varargs_EmptyValuesRemainsEmpty() {
        List<String> values = new ArrayList<>();
        StringCollectionUtil.retainMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_Varargs_NullCollectionThrowsNPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    /* ---------------------------------------------------------------------- */
    /* retainMatching(Collection<String>, Collection<String>)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void retainMatching_Collection_MultiplePatternsWithOverlap() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "alpha", "beta", "gamma", "delta", "epsilon"));
        Collection<String> patterns = Arrays.asList("a.*", ".*a"); // overlap on "alpha" and "gamma"
        StringCollectionUtil.retainMatching(values, patterns);
        // Expected: alpha, gamma, delta (delta ends with 'a')
        assertThat(values, containsInAnyOrder("alpha", "gamma", "delta"));
    }

    @Test
    public void retainMatching_Collection_EmptyPatternCollectionLeavesValuesUntouched() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        StringCollectionUtil.retainMatching(values, Collections.emptyList());
        assertThat(values, contains("x", "y"));
    }

    @Test
    public void retainMatching_Collection_PatternMatchesAllValues() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "mouse"));
        Collection<String> patterns = Collections.singletonList(".*");
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, contains("cat", "dog", "mouse"));
    }

    @Test
    public void retainMatching_Collection_DuplicateMatchesDoNotCorruptResult() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "foobar", "bar"));
        Collection<String> patterns = Arrays.asList("foo.*", ".*bar");
        // "foobar" matches both patterns – should still appear only once after retain
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("foo", "foobar", "bar"));
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_Collection_NullValuesThrowsNPE() {
        StringCollectionUtil.retainMatching(null, Arrays.asList(".*"));
    }

    /* ---------------------------------------------------------------------- */
    /* removeMatching(Collection<String>, String...)                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void removeMatching_Varargs_RemovesMatchingValues() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "red", "green", "blue", "yellow"));
        // remove colors that contain the letter 'e'
        StringCollectionUtil.removeMatching(values, ".*e.*");
        assertThat(values, contains("red", "blue"));
    }

    @Test
    public void removeMatching_Varargs_NoPatternMatchesLeavesCollectionIntact() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta"));
        StringCollectionUtil.removeMatching(values, "^z.*$");
        assertThat(values, contains("alpha", "beta"));
    }

    @Test
    public void removeMatching_Varargs_EmptyPatternsDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("one", "two"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(copy); // no patterns supplied
        assertEquals(original, copy);
    }

    @Test
    public void removeMatching_Varargs_EmptyValuesStaysEmpty() {
        List<String> values = new ArrayList<>();
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_Varargs_NullCollectionThrowsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    /* ---------------------------------------------------------------------- */
    /* removeMatching(Collection<String>, Collection<String>)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void removeMatching_Collection_MultiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "spring", "summer", "autumn", "winter"));
        Collection<String> patterns = Arrays.asList("^s.*", ".*r$"); // matches spring, summer, winter
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, contains("autumn"));
    }

    @Test
    public void removeMatching_Collection_EmptyPatternCollectionDoesNothing() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values, Collections.emptyList());
        assertThat(values, contains("a", "b"));
    }

    @Test
    public void removeMatching_Collection_PatternMatchesAllValues() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> patterns = Collections.singletonList(".*");
        StringCollectionUtil.removeMatching(values, patterns);
        assertTrue(values.isEmpty());
    }

    @Test
    public void removeMatching_Collection_DuplicateMatchesDoNotCauseIssues() {
        List<String> values = new ArrayList<>(Arrays.asList("abc", "abcd", "bc"));
        Collection<String> patterns = Arrays.asList("a.*", ".*c");
        // "abc" matches both patterns, should be removed once without side‑effects
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, contains("bc"));
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_Collection_NullValuesThrowsNPE() {
        StringCollectionUtil.removeMatching(null, Arrays.asList(".*"));
    }
}
