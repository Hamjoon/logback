package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class StringCollectionUtilTest {

    /** Helper to create a mutable list from varargs */
    private List<String> list(String... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    /* -------- retainMatching (varargs) tests -------- */

    @Test
    public void retainMatching_Varargs_BasicMatch() {
        List<String> values = list("apple", "banana", "cherry");
        StringCollectionUtil.retainMatching(values, "a.*", ".*y");
        // "apple" matches a.* ; "cherry" matches .*y
        assertEquals(2, values.size());
        assertTrue(values.contains("apple"));
        assertTrue(values.contains("cherry"));
        assertFalse(values.contains("banana"));
    }

    @Test
    public void retainMatching_Varargs_NoPatternLeavesCollectionUnchanged() {
        List<String> values = list("one", "two", "three");
        StringCollectionUtil.retainMatching(values /* no patterns */);
        // No patterns -> method returns immediately, collection unchanged
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
    }

    @Test
    public void retainMatching_Varargs_NoMatchResultsInEmptyCollection() {
        List<String> values = list("alpha", "beta");
        StringCollectionUtil.retainMatching(values, "z.*");
        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_Varargs_MultiplePatternsAllMatch() {
        List<String> values = list("alpha", "beta", "gamma", "delta");
        // any string containing 'a' or 'e' should be retained -> all strings match at least one pattern
        StringCollectionUtil.retainMatching(values, ".*a.*", ".*e.*");
        assertEquals(4, values.size());
        assertTrue(values.containsAll(Arrays.asList("alpha", "beta", "gamma", "delta")));
    }

    @Test
    public void retainMatching_Varargs_DuplicateMatchesDoNotCorruptResult() {
        List<String> values = list("abc", "ac", "bc");
        // Both patterns match "abc" and "ac"
        StringCollectionUtil.retainMatching(values, "a.*", ".*c");
        // Expected retained values are "abc" and "ac" (no duplicates)
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("abc", "ac")));
        assertFalse(values.contains("bc"));
    }

    /* -------- retainMatching (Collection) tests -------- */

    @Test
    public void retainMatching_Collection_BasicMatch() {
        List<String> values = list("dog", "cat", "mouse");
        Collection<String> patterns = Arrays.asList("c.*", ".*e");
        StringCollectionUtil.retainMatching(values, patterns);
        // "cat" matches c.* ; "mouse" matches .*e
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("cat", "mouse")));
        assertFalse(values.contains("dog"));
    }

    @Test
    public void retainMatching_Collection_EmptyPatternCollectionLeavesValuesUntouched() {
        List<String> values = list("x", "y");
        Collection<String> emptyPatterns = Arrays.asList();
        StringCollectionUtil.retainMatching(values, emptyPatterns);
        // Empty patterns -> early return, collection unchanged
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("x", "y")));
    }

    /* -------- removeMatching (varargs) tests -------- */

    @Test
    public void removeMatching_Varargs_BasicRemoval() {
        List<String> values = list("one", "two", "three");
        StringCollectionUtil.removeMatching(values, "t.*");
        // "two" and "three" start with 't' and should be removed
        assertEquals(1, values.size());
        assertTrue(values.contains("one"));
        assertFalse(values.contains("two"));
        assertFalse(values.contains("three"));
    }

    @Test
    public void removeMatching_Varargs_NoPatternLeavesCollectionUnchanged() {
        List<String> values = list("alpha", "beta");
        StringCollectionUtil.removeMatching(values /* no patterns */);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("alpha", "beta")));
    }

    @Test
    public void removeMatching_Varargs_NoMatchLeavesCollectionUnchanged() {
        List<String> values = list("cat", "dog");
        StringCollectionUtil.removeMatching(values, "z.*");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("cat", "dog")));
    }

    @Test
    public void removeMatching_Varargs_MultiplePatternsSomeOverlap() {
        List<String> values = list("abc", "def", "ghi", "ac");
        StringCollectionUtil.removeMatching(values, "a.*", ".*c");
        // "abc" and "ac" match both patterns, should be removed once
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("def", "ghi")));
        assertFalse(values.contains("abc"));
        assertFalse(values.contains("ac"));
    }

    /* -------- removeMatching (Collection) tests -------- */

    @Test
    public void removeMatching_Collection_BasicRemoval() {
        List<String> values = list("red", "green", "blue");
        Collection<String> patterns = Arrays.asList("g.*", ".*e");
        StringCollectionUtil.removeMatching(values, patterns);
        // "green" matches g.* ; "blue" matches .*e
        assertEquals(1, values.size());
        assertTrue(values.contains("red"));
        assertFalse(values.contains("green"));
        assertFalse(values.contains("blue"));
    }

    @Test
    public void removeMatching_Collection_EmptyPatternCollectionLeavesValuesUntouched() {
        List<String> values = list("one", "two");
        Collection<String> emptyPatterns = Arrays.asList();
        StringCollectionUtil.removeMatching(values, emptyPatterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two")));
    }

    @Test
    public void removeMatching_Collection_NoMatchLeavesValuesUntouched() {
        List<String> values = list("apple", "banana");
        Collection<String> patterns = Arrays.asList("z.*");
        StringCollectionUtil.removeMatching(values, patterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("apple", "banana")));
    }
}
