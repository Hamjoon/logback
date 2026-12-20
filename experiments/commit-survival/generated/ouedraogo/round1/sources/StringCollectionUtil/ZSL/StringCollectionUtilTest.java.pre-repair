package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link StringCollectionUtil}.
 */
public class StringCollectionUtilTest {

    /**
     * Helper to create a mutable list from given elements.
     */
    private List<String> mutableList(String... elements) {
        return new ArrayList<>(Arrays.asList(elements));
    }

    /* -------------------------------------------------------------
     * retainMatching – varargs overload
     * ------------------------------------------------------------- */

    @Test
    public void retainMatching_Varargs_MultiplePatterns_MatchSome() {
        List<String> values = mutableList("apple", "banana", "cherry", "apricot", "blueberry");
        // Patterns: start with 'a' or end with 'berry'
        StringCollectionUtil.retainMatching(values, "a.*", ".*berry");

        // Expected: "apple", "apricot", "blueberry"
        assertThat(values, containsInAnyOrder("apple", "apricot", "blueberry"));
    }

    @Test
    public void retainMatching_Varargs_NoPatternLeavesCollectionUnchanged() {
        List<String> original = mutableList("one", "two", "three");
        List<String> copy = mutableList("one", "two", "three");

        // Empty varargs array
        StringCollectionUtil.retainMatching(copy /* values */, new String[0]);

        // Should be unchanged because method returns early when patterns.isEmpty()
        assertEquals(original, copy);
    }

    @Test
    public void retainMatching_Varargs_PatternMatchesNone_ResultsEmpty() {
        List<String> values = mutableList("cat", "dog", "mouse");
        StringCollectionUtil.retainMatching(values, "z.*"); // No value starts with 'z'

        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_Varargs_OverlappingPatterns_NoDuplicateEntries() {
        List<String> values = mutableList("test1", "test2", "sample");
        // Both patterns match "test1" and "test2"
        StringCollectionUtil.retainMatching(values, "test.*", ".*1");

        // Ensure duplicates are not introduced; collection should contain each matching element once
        assertThat(values, containsInAnyOrder("test1", "test2"));
    }

    /* -------------------------------------------------------------
     * retainMatching – collection overload
     * ------------------------------------------------------------- */

    @Test
    public void retainMatching_Collection_MultiplePatterns_MatchSome() {
        List<String> values = mutableList("alpha", "beta", "gamma", "delta", "epsilon");
        Collection<String> patterns = Arrays.asList("a.*", ".*a"); // matches alpha, gamma, delta

        StringCollectionUtil.retainMatching(values, patterns);

        assertThat(values, containsInAnyOrder("alpha", "gamma", "delta"));
    }

    @Test
    public void retainMatching_Collection_EmptyPatterns_LeavesUnchanged() {
        List<String> values = mutableList("x", "y", "z");
        Collection<String> emptyPatterns = Arrays.asList();

        StringCollectionUtil.retainMatching(values, emptyPatterns);

        // Method returns early; collection must stay unchanged
        assertThat(values, containsInAnyOrder("x", "y", "z"));
    }

    @Test
    public void retainMatching_Collection_PatternMatchesAll() {
        List<String> values = mutableList("one", "two", "three");
        Collection<String> patterns = Arrays.asList(".*"); // matches everything

        StringCollectionUtil.retainMatching(values, patterns);

        assertThat(values, containsInAnyOrder("one", "two", "three"));
    }

    /* -------------------------------------------------------------
     * removeMatching – varargs overload
     * ------------------------------------------------------------- */

    @Test
    public void removeMatching_Varargs_MultiplePatterns_RemoveSome() {
        List<String> values = mutableList("red", "green", "blue", "yellow", "purple");
        // Remove colors that contain 'e' or start with 'y'
        StringCollectionUtil.removeMatching(values, ".*e.*", "y.*");

        // Expected remaining: "blue", "purple"
        assertThat(values, containsInAnyOrder("blue", "purple"));
    }

    @Test
    public void removeMatching_Varargs_NoPatternLeavesCollectionUnchanged() {
        List<String> values = mutableList("a", "b", "c");
        StringCollectionUtil.removeMatching(values, new String[0]); // empty varargs

        // No patterns -> nothing removed
        assertThat(values, containsInAnyOrder("a", "b", "c"));
    }

    @Test
    public void removeMatching_Varargs_PatternMatchesNone_CollectionUnchanged() {
        List<String> values = mutableList("dog", "cat", "mouse");
        StringCollectionUtil.removeMatching(values, "z.*"); // no match

        assertThat(values, containsInAnyOrder("dog", "cat", "mouse"));
    }

    @Test
    public void removeMatching_Varargs_OverlappingPatterns_NoSideEffect() {
        List<String> values = mutableList("item1", "item2", "item3");
        // Both patterns match "item1" and "item2"
        StringCollectionUtil.removeMatching(values, "item.*", ".*1");

        // After removal, only "item3" should remain
        assertThat(values, contains("item3"));
    }

    /* -------------------------------------------------------------
     * removeMatching – collection overload
     * ------------------------------------------------------------- */

    @Test
    public void removeMatching_Collection_MultiplePatterns_RemoveSome() {
        List<String> values = mutableList("alpha", "beta", "gamma", "delta");
        Collection<String> patterns = Arrays.asList("a.*", ".*a"); // matches alpha, gamma, delta

        StringCollectionUtil.removeMatching(values, patterns);

        // Only "beta" should survive
        assertThat(values, contains("beta"));
    }

    @Test
    public void removeMatching_Collection_EmptyPatterns_LeavesUnchanged() {
        List<String> values = mutableList("one", "two");
        Collection<String> emptyPatterns = Arrays.asList();

        StringCollectionUtil.removeMatching(values, emptyPatterns);

        // No patterns => nothing removed
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test
    public void removeMatching_Collection_PatternMatchesAll_ResultsEmpty() {
        List<String> values = mutableList("x1", "x2", "x3");
        Collection<String> patterns = Arrays.asList("x.*"); // matches everything

        StringCollectionUtil.removeMatching(values, patterns);

        assertTrue(values.isEmpty());
    }

    /* -------------------------------------------------------------
     * Miscellaneous edge cases
     * ------------------------------------------------------------- */

    @Test
    public void retainMatching_DoesNotModifyPatternCollection() {
        List<String> values = mutableList("foo", "bar");
        List<String> patterns = mutableList("f.*", "b.*");

        // Clone patterns list for later comparison
        List<String> before = new ArrayList<>(patterns);

        StringCollectionUtil.retainMatching(values, patterns);

        // Ensure the pattern collection was not altered
        assertEquals(before, patterns);
    }

    @Test
    public void removeMatching_DoesNotModifyPatternCollection() {
        List<String> values = mutableList("foo", "bar");
        List<String> patterns = mutableList("f.*", "b.*");

        List<String> before = new ArrayList<>(patterns);

        StringCollectionUtil.removeMatching(values, patterns);

        // Ensure the pattern collection was not altered
        assertEquals(before, patterns);
    }
}
