package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class StringCollectionUtilTest {

    /* ----------------------------------------------------------------------
     *  List of public methods in StringCollectionUtil
     * ---------------------------------------------------------------------- 
     * 1. public static void retainMatching(Collection<String> values, String... patterns)
     * 2. public static void retainMatching(Collection<String> values, Collection<String> patterns)
     * 3. public static void removeMatching(Collection<String> values, String... patterns)
     * 4. public static void removeMatching(Collection<String> values, Collection<String> patterns)
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetainMatchingVarargsBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "cherry"));
        StringCollectionUtil.retainMatching(values, "a.*"); // keep strings starting with 'a'

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("apple", "banana"));
    }

    @Test
    public void testRetainMatchingCollectionBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "cherry"));
        Collection<String> patterns = Arrays.asList(".*e"); // keep strings ending with 'e'

        StringCollectionUtil.retainMatching(values, patterns);

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("apple", "cherry"));
    }

    @Test
    public void testRemoveMatchingVarargsBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "bar", "baz"));
        StringCollectionUtil.removeMatching(values, "b.*"); // remove strings starting with 'b'

        assertEquals(1, values.size());
        assertThat(values, contains("foo"));
    }

    @Test
    public void testRemoveMatchingCollectionBasic() {
        List<String> values = new ArrayList<>(Arrays.asList("dog", "cat", "mouse"));
        Collection<String> patterns = Arrays.asList("c.*", "m.*"); // remove cat and mouse

        StringCollectionUtil.removeMatching(values, patterns);

        assertEquals(1, values.size());
        assertThat(values, contains("dog"));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests – empty patterns / empty collections
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetainMatchingVarargsEmptyPatternsLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        StringCollectionUtil.retainMatching(values); // no patterns supplied

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("x", "y"));
    }

    @Test
    public void testRetainMatchingCollectionEmptyPatternsLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        StringCollectionUtil.retainMatching(values, Collections.emptyList());

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("x", "y"));
    }

    @Test
    public void testRemoveMatchingVarargsEmptyPatternsLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values); // no patterns supplied

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    @Test
    public void testRemoveMatchingCollectionEmptyPatternsLeavesCollectionUnchanged() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values, Collections.emptyList());

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("a", "b"));
    }

    @Test
    public void testRetainMatchingNoMatchResultsInEmptyCollection() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.retainMatching(values, "z.*"); // nothing matches

        assertTrue(values.isEmpty());
    }

    @Test
    public void testRemoveMatchingNoMatchLeavesCollectionIntact() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two"));
        StringCollectionUtil.removeMatching(values, "z.*"); // nothing matches

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("one", "two"));
    }

    @Test
    public void testRemoveMatchingAllMatchEmptiesCollection() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.removeMatching(values, ".*"); // matches everything

        assertTrue(values.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests – null arguments
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testRetainMatchingVarargsNullValues() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatchingCollectionNullValues() {
        StringCollectionUtil.retainMatching(null, Collections.singletonList(".*"));
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatchingVarargsNullPatternsArray() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, (String[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatchingCollectionNullPatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingVarargsNullValues() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingCollectionNullValues() {
        StringCollectionUtil.removeMatching(null, Collections.singletonList(".*"));
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingVarargsNullPatternsArray() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, (String[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingCollectionNullPatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, null);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests – invalid regular expressions
     * ---------------------------------------------------------------------- */

    @Test(expected = java.util.regex.PatternSyntaxException.class)
    public void testRetainMatchingInvalidPatternThrowsException() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.retainMatching(values, "*invalid");
    }

    @Test(expected = java.util.regex.PatternSyntaxException.class)
    public void testRemoveMatchingInvalidPatternThrowsException() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.removeMatching(values, "*invalid");
    }

    /* ----------------------------------------------------------------------
     *  Additional robustness tests – duplicate & overlapping patterns
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetainMatchingWithDuplicatePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        // duplicate pattern "a.*" appears twice
        StringCollectionUtil.retainMatching(values, "a.*", "a.*");

        assertEquals(2, values.size());
        assertThat(values, containsInAnyOrder("alpha", "gamma"));
    }

    @Test
    public void testRemoveMatchingWithOverlappingPatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "caterpillar", "dog"));
        Collection<String> patterns = Arrays.asList("cat", "c.*"); // "cat" is subset of "c.*"
        StringCollectionUtil.removeMatching(values, patterns);

        assertEquals(1, values.size());
        assertThat(values, contains("dog"));
    }
}
