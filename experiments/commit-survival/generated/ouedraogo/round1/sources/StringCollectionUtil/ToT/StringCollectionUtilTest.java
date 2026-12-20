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

/**
 * Comprehensive JUnit‑4 test suite for {@link StringCollectionUtil}.
 *
 * The tests are organised by the public static methods of the utility class.
 * Each test method verifies a distinct behavioural aspect:
 *
 * <ul>
 *   <li>Typical usage with one or more patterns</li>
 *   <li>Edge cases such as empty collections, empty pattern lists and duplicate matches</li>
 *   <li>Invalid input (null arguments) – the contract of the class does not guard against NPEs,
 *       therefore we assert that a {@link NullPointerException} is thrown.</li>
 *   <li>Regular‑expression specifics (wildcards, anchors, escaping)</li>
 * </ul>
 *
 * No external dependencies other than JUnit 4 and Hamcrest are used, and no mocking
 * framework is required.
 */
public class StringCollectionUtilTest {

    /* --------------------------------------------------------------------- *
     *  retainMatching(Collection<String>, String...)                       *
     * --------------------------------------------------------------------- */

    @Test
    public void retainMatching_varargs_typicalMatch() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry", "avocado"));
        // Keep only strings that start with 'a'
        StringCollectionUtil.retainMatching(values, "a.*");

        // Expected: apple, apricot, avocado (order preserved)
        assertThat(values, contains("apple", "apricot", "avocado"));
    }

    @Test
    public void retainMatching_varargs_multiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "error: null pointer", "warn: deprecated", "info: started", "debug: details"));
        // Keep entries that start with "error" OR contain "debug"
        StringCollectionUtil.retainMatching(values, "^error.*", ".*debug.*");

        assertThat(values, contains("error: null pointer", "debug: details"));
    }

    @Test
    public void retainMatching_varargs_emptyPatternArrayLeavesCollectionUnchanged() {
        List<String> original = new ArrayList<>(Arrays.asList("one", "two", "three"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(copy); // no patterns supplied
        assertEquals(original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_varargs_nullValuesThrowsNPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_varargs_nullPatternArrayThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        // Passing a null array reference – Arrays.asList(null) would produce a list with a single null element,
        // but the var‑args parameter itself being null triggers NPE before the method body is entered.
        StringCollectionUtil.retainMatching(values, (String[]) null);
    }

    /* --------------------------------------------------------------------- *
     *  retainMatching(Collection<String>, Collection<String>)               *
     * --------------------------------------------------------------------- */

    @Test
    public void retainMatching_collection_typicalMatch() {
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "foo-1", "foo-2", "bar-1", "baz"));
        Collection<String> patterns = Arrays.asList("foo-.*", "baz");

        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("foo-1", "foo-2", "baz"));
    }

    @Test
    public void retainMatching_collection_emptyPatternsNoChange() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.retainMatching(values, emptyPatterns);
        assertThat(values, containsInAnyOrder("x", "y"));
    }

    @Test
    public void retainMatching_collection_duplicateMatchesDoNotDuplicateElements() {
        Collection<String> values = new ArrayList<>(Arrays.asList("alpha", "beta"));
        // Both patterns match "alpha"
        Collection<String> patterns = Arrays.asList("a.*", "al.*");

        StringCollectionUtil.retainMatching(values, patterns);
        // "alpha" should appear only once in the resulting collection
        assertEquals(1, Collections.frequency(values, "alpha"));
        assertThat(values, contains("alpha"));
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_collection_nullValuesThrowsNPE() {
        StringCollectionUtil.retainMatching(null, Arrays.asList(".*"));
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_collection_nullPatternsThrowsNPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, null);
    }

    /* --------------------------------------------------------------------- *
     *  removeMatching(Collection<String>, String...)                       *
     * --------------------------------------------------------------------- */

    @Test
    public void removeMatching_varargs_typicalRemoval() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "log1", "log2", "debug1", "debug2"));
        // Remove all entries that start with "debug"
        StringCollectionUtil.removeMatching(values, "debug.*");

        assertThat(values, contains("log1", "log2"));
    }

    @Test
    public void removeMatching_varargs_multiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList(
                "err-01", "warn-01", "info-01", "err-02"));
        // Remove errors and warnings
        StringCollectionUtil.removeMatching(values, "^err-.*", "^warn-.*");

        assertThat(values, contains("info-01"));
    }

    @Test
    public void removeMatching_varargs_emptyPatternArrayLeavesCollectionUnchanged() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(copy); // no patterns
        assertEquals(original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_varargs_nullValuesThrowsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_varargs_nullPatternArrayThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, (String[]) null);
    }

    /* --------------------------------------------------------------------- *
     *  removeMatching(Collection<String>, Collection<String>)               *
     * --------------------------------------------------------------------- */

    @Test
    public void removeMatching_collection_typicalRemoval() {
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "svc-1", "svc-2", "test-1", "prod-1"));
        Collection<String> patterns = Arrays.asList("^svc-.*", "prod-.*");

        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, contains("test-1"));
    }

    @Test
    public void removeMatching_collection_emptyPatternsNoChange() {
        Collection<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.removeMatching(values, emptyPatterns);
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test
    public void removeMatching_collection_duplicateMatchesDoNotCauseErrors() {
        Collection<String> values = new ArrayList<>(Arrays.asList("dup", "unique"));
        // Both patterns match "dup"
        Collection<String> patterns = Arrays.asList("d.*", "du.*");

        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, contains("unique"));
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_collection_nullValuesThrowsNPE() {
        StringCollectionUtil.removeMatching(null, Arrays.asList(".*"));
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_collection_nullPatternsThrowsNPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, null);
    }
}
