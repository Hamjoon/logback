package ch.qos.logback.core.util;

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
 * Test suite for {@link StringCollectionUtil}.
 *
 * The test class covers:
 * <ul>
 *   <li>All public method signatures.</li>
 *   <li>Basic functional verification.</li>
 *   <li>Edge‑cases such as empty inputs, duplicate patterns, null arguments,
 *       invalid regular expressions and collections containing {@code null}.</li>
 * </ul>
 */
public class StringCollectionUtilTest {

    /* --------------------------------------------------------------
     *  Public method signatures (extracted from the class under test)
     * -------------------------------------------------------------- */
    // public static void retainMatching(Collection<String> values, String... patterns)
    // public static void retainMatching(Collection<String> values, Collection<String> patterns)
    // public static void removeMatching(Collection<String> values, String... patterns)
    // public static void removeMatching(Collection<String> values, Collection<String> patterns)

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testRetainMatching_varargs_basic() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        StringCollectionUtil.retainMatching(values, "a.*"); // keep strings starting with 'a'
        assertThat(values, containsInAnyOrder("apple", "apricot"));
    }

    @Test
    public void testRetainMatching_collection_basic() {
        List<String> values = new ArrayList<>(Arrays.asList("dog", "cat", "cow", "donkey"));
        Collection<String> patterns = Arrays.asList("d.*", "c.t");
        StringCollectionUtil.retainMatching(values, patterns);
        // Expected: "dog", "donkey" (match d.*) and "cat" (match c.t)
        assertThat(values, containsInAnyOrder("dog", "donkey", "cat"));
    }

    @Test
    public void testRemoveMatching_varargs_basic() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue", "yellow"));
        StringCollectionUtil.removeMatching(values, ".*e"); // remove strings ending with 'e'
        assertThat(values, containsInAnyOrder("red", "blue"));
    }

    @Test
    public void testRemoveMatching_collection_basic() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three", "four"));
        Collection<String> patterns = Arrays.asList("t.*", "f.*");
        StringCollectionUtil.removeMatching(values, patterns);
        // "two", "three", "four" should be removed
        assertThat(values, contains("one"));
    }

    /* --------------------------------------------------------------
     *  Edge‑case and exception tests
     * -------------------------------------------------------------- */

    @Test
    public void testRetainMatching_emptyPatterns_collectionDoesNotChange() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(copy, new ArrayList<String>());
        assertEquals(original, copy);
    }

    @Test
    public void testRetainMatching_emptyPatterns_varargsDoesNotChange() {
        List<String> original = new ArrayList<>(Arrays.asList("x", "y"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(copy); // no varargs supplied
        assertEquals(original, copy);
    }

    @Test
    public void testRemoveMatching_emptyPatterns_collectionDoesNotChange() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(copy, new ArrayList<String>());
        assertEquals(original, copy);
    }

    @Test
    public void testRemoveMatching_emptyPatterns_varargsDoesNotChange() {
        List<String> original = new ArrayList<>(Arrays.asList("x"));
        List<String> copy = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(copy); // no varargs supplied
        assertEquals(original, copy);
    }

    @Test
    public void testRetainMatching_duplicatePatterns_noDuplicateResults() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        // pattern ".*a" matches all three; duplicated should not cause duplicated entries
        StringCollectionUtil.retainMatching(values, ".*a", ".*a");
        // retainAll removes duplicates automatically, order is not guaranteed
        assertThat(values, containsInAnyOrder("alpha", "beta", "gamma"));
    }

    @Test
    public void testRemoveMatching_duplicatePatterns_noUnexpectedSideEffects() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three"));
        // pattern "t.*" matches "two" and "three" twice
        StringCollectionUtil.removeMatching(values, "t.*", "t.*");
        assertThat(values, contains("one"));
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatching_nullValues_throwsNPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatching_nullPatternsCollection_throwsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, (Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatching_nullValues_throwsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatching_nullPatternsCollection_throwsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, (Collection<String>) null);
    }

    @Test(expected = PatternSyntaxException.class)
    public void testRetainMatching_invalidRegex_throwsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.retainMatching(values, "[unclosed");
    }

    @Test(expected = PatternSyntaxException.class)
    public void testRemoveMatching_invalidRegex_throwsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("test"));
        StringCollectionUtil.removeMatching(values, "*invalid");
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatching_valuesContainNull_throwsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("good", null, "bad"));
        StringCollectionUtil.retainMatching(values, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatching_valuesContainNull_throwsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList(null, "foo"));
        StringCollectionUtil.removeMatching(values, ".*");
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks for mixed pattern collections
     * -------------------------------------------------------------- */

    @Test
    public void testRetainMatching_mixedPatterns_someMatchSomeDoNot() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "caterpillar", "dove"));
        Collection<String> patterns = Arrays.asList("cat.*", "do.*", "elephant");
        StringCollectionUtil.retainMatching(values, patterns);
        // "cat", "caterpillar", "dog", "dove" should be kept; "elephant" matches nothing
        assertThat(values, containsInAnyOrder("cat", "caterpillar", "dog", "dove"));
    }

    @Test
    public void testRemoveMatching_mixedPatterns_someMatchSomeDoNot() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        Collection<String> patterns = Arrays.asList("a.*", "z.*"); // only "alpha" matches
        StringCollectionUtil.removeMatching(values, patterns);
        assertThat(values, containsInAnyOrder("beta", "gamma", "delta"));
    }
}
