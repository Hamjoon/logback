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
 * The tests are organised by the public static methods of the class and cover:
 *
 * <ul>
 *   <li>Typical use cases (basic matching, regex features, var‑arg overloads)</li>
 *   <li>Edge cases (empty collections, empty pattern strings, duplicate matches)</li>
 *   <li>Error scenarios (null arguments – expecting {@link NullPointerException})</li>
 * </ul>
 *
 * No mocking is required; the tests use only the API that is visible in the
 * source file and the permitted testing libraries (JUnit 4, Hamcrest).
 */
public class StringCollectionUtilTest {

    /* --------------------------------------------------------------------- *
     *  retainMatching(Collection<String>, String...) – var‑arg overload      *
     * --------------------------------------------------------------------- */

    @Test
    public void retainMatching_VarArgs_BasicMatch() {
        Collection<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        // keep only strings that start with "ap"
        StringCollectionUtil.retainMatching(values, "ap.*");
        assertThat(values, containsInAnyOrder("apple", "apricot"));
    }

    @Test
    public void retainMatching_VarArgs_EmptyPatternArrayLeavesCollectionUnchanged() {
        Collection<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        // empty var‑arg array → patterns.isEmpty() is true → method returns early
        StringCollectionUtil.retainMatching(values);
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_VarArgs_NullValuesThrowsNPE() {
        // values is null → NPE when trying to call retainAll on it
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void retainMatching_VarArgs_NullPatternArrayThrowsNPE() {
        // patterns array itself is null → Arrays.asList(null) creates a list with one null element,
        // but the iteration over patterns will cause Pattern.compile(null) → NPE
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, (String[]) null);
    }

    /* --------------------------------------------------------------------- *
     *  retainMatching(Collection<String>, Collection<String>)               *
     * --------------------------------------------------------------------- */

    @Test
    public void retainMatching_Collection_MultiplePatterns() {
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "logback-1.0.jar", "logback-2.0.jar", "slf4j-api.jar", "commons-io.jar"));
        Collection<String> patterns = Arrays.asList("logback-.*\\.jar", ".*-api\\.jar");
        StringCollectionUtil.retainMatching(values, patterns);
        // Both patterns match, so we expect three entries
        assertThat(values, containsInAnyOrder("logback-1.0.jar", "logback-2.0.jar", "slf4j-api.jar"));
    }

    @Test
    public void retainMatching_Collection_NoMatchesClearsCollection() {
        Collection<String> values = new ArrayList<>(Arrays.asList("alpha", "beta"));
        Collection<String> patterns = Collections.singleton("gamma.*");
        StringCollectionUtil.retainMatching(values, patterns);
        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_Collection_EmptyValuesRemainsEmpty() {
        Collection<String> values = new ArrayList<>();
        Collection<String> patterns = Arrays.asList(".*");
        StringCollectionUtil.retainMatching(values, patterns);
        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_Collection_DuplicateMatchesDoNotAffectResult() {
        // "test" matches both patterns; it should appear only once after retainAll
        Collection<String> values = new ArrayList<>(Arrays.asList("test", "example"));
        Collection<String> patterns = Arrays.asList("t.*", ".*t");
        StringCollectionUtil.retainMatching(values, patterns);
        assertThat(values, containsInAnyOrder("test"));
    }

    /* --------------------------------------------------------------------- *
     *  removeMatching(Collection<String>, String...) – var‑arg overload      *
     * --------------------------------------------------------------------- */

    @Test
    public void removeMatching_VarArgs_BasicRemoval() {
        Collection<String> values = new ArrayList<>(Arrays.asList("debug", "info", "warn", "error"));
        // remove all levels that contain the letter 'e'
        StringCollectionUtil.removeMatching(values, ".*e.*");
        assertThat(values, containsInAnyOrder("debug", "info", "warn"));
    }

    @Test
    public void removeMatching_VarArgs_EmptyPatternArrayDoesNothing() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values);
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_VarArgs_NullValuesThrowsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_VarArgs_NullPatternArrayThrowsNPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x"));
        StringCollectionUtil.removeMatching(values, (String[]) null);
    }

    /* --------------------------------------------------------------------- *
     *  removeMatching(Collection<String>, Collection<String>)               *
     * --------------------------------------------------------------------- */

    @Test
    public void removeMatching_Collection_MultiplePatterns() {
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "file1.log", "file2.txt", "file3.log", "readme.md"));
        Collection<String> patterns = Arrays.asList(".*\\.log", "readme.*");
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("file2.txt"));
    }

    @Test
    public void removeMatching_Collection_NoMatchesLeavesCollectionIntact() {
        Collection<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> patterns = Collections.singleton("three");
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test
    public void removeMatching_Collection_EmptyValuesRemainsEmpty() {
        Collection<String> values = new ArrayList<>();
        Collection<String> patterns = Arrays.asList(".*");
        StringCollectionUtil.removeMatching(values, patterns);
        assertTrue(values.isEmpty());
    }

    @Test
    public void removeMatching_Collection_DuplicateMatchesDoNotCauseErrors() {
        // "dup" matches both patterns; removal should be safe and idempotent
        Collection<String> values = new ArrayList<>(Arrays.asList("dup", "unique"));
        Collection<String> patterns = Arrays.asList("d.*", ".*p");
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("unique"));
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks (null pattern strings inside collections)   *
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void retainMatching_Collection_NullPatternStringThrowsNPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        Collection<String> patterns = Arrays.asList((String) null);
        StringCollectionUtil.retainMatching(values, patterns);
    }

    @Test(expected = NullPointerException.class)
    public void removeMatching_Collection_NullPatternStringThrowsNPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a"));
        Collection<String> patterns = Arrays.asList((String) null);
        StringCollectionUtil.removeMatching(values, patterns);
    }
}
