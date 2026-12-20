package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtilTest {

    /* -------------------------------------------------------------
     *  List of public methods (signatures) in StringCollectionUtil
     * ------------------------------------------------------------- */
    // 1. public static void retainMatching(Collection<String> values, String... patterns)
    // 2. public static void retainMatching(Collection<String> values, Collection<String> patterns)
    // 3. public static void removeMatching(Collection<String> values, String... patterns)
    // 4. public static void removeMatching(Collection<String> values, Collection<String> patterns)

    /* -------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testRetainMatching_Varargs_Basic() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "bar", "baz", "qux"));
        StringCollectionUtil.retainMatching(values, "b.*"); // matches "bar" and "baz"
        assertEquals(Arrays.asList("bar", "baz"), values);
    }

    @Test
    public void testRetainMatching_Collection_Basic() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "apricot", "banana", "blueberry"));
        Collection<String> patterns = Arrays.asList("a.*", "b.*");
        StringCollectionUtil.retainMatching(values, patterns);
        // all values match either "a.*" or "b.*"
        assertEquals(Arrays.asList("apple", "apricot", "banana", "blueberry"), values);
    }

    @Test
    public void testRemoveMatching_Varargs_Basic() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "cattle", "dove"));
        StringCollectionUtil.removeMatching(values, "c.*"); // removes "cat" and "cattle"
        assertEquals(Arrays.asList("dog", "dove"), values);
    }

    @Test
    public void testRemoveMatching_Collection_Basic() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue", "yellow"));
        Collection<String> patterns = Arrays.asList(".*e", "y.*"); // matches "green","blue","yellow"
        StringCollectionUtil.removeMatching(values, patterns);
        assertEquals(Collections.singletonList("red"), values);
    }

    /* -------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ------------------------------------------------------------- */

    // ---- Empty patterns -------------------------------------------------

    @Test
    public void testRetainMatching_EmptyPatterns_NoChange() {
        List<String> original = Arrays.asList("one", "two", "three");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(values); // varargs overload with no patterns
        assertEquals(original, values);
    }

    @Test
    public void testRemoveMatching_EmptyPatterns_NoChange() {
        List<String> original = Arrays.asList("alpha", "beta");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(values, Collections.emptyList());
        assertEquals(original, values);
    }

    // ---- Empty values collection ---------------------------------------

    @Test
    public void testRetainMatching_EmptyValues_RemainsEmpty() {
        List<String> values = new ArrayList<>();
        StringCollectionUtil.retainMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    @Test
    public void testRemoveMatching_EmptyValues_RemainsEmpty() {
        List<String> values = new ArrayList<>();
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    // ---- Patterns that match nothing ------------------------------------

    @Test
    public void testRetainMatching_NoMatches_EmptiesCollection() {
        List<String> values = new ArrayList<>(Arrays.asList("a", "b", "c"));
        StringCollectionUtil.retainMatching(values, "z.*");
        assertTrue(values.isEmpty());
    }

    @Test
    public void testRemoveMatching_NoMatches_CollectionUnchanged() {
        List<String> original = Arrays.asList("x", "y", "z");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(values, "no_match");
        assertEquals(original, values);
    }

    // ---- Patterns that match everything ---------------------------------

    @Test
    public void testRetainMatching_AllMatch_NoChange() {
        List<String> original = Arrays.asList("cat", "dog", "mouse");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(values, ".*");
        assertEquals(original, values);
    }

    @Test
    public void testRemoveMatching_AllMatch_EmptiesCollection() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue"));
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    // ---- Duplicate patterns ------------------------------------------------

    @Test
    public void testRetainMatching_DuplicatePatterns_NoSideEffect() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "apricot", "banana"));
        StringCollectionUtil.retainMatching(values, "a.*", "a.*"); // duplicate pattern
        assertEquals(Arrays.asList("apple", "apricot"), values);
    }

    @Test
    public void testRemoveMatching_DuplicatePatterns_NoSideEffect() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "caterpillar", "dog"));
        StringCollectionUtil.removeMatching(values, "c.*", "c.*");
        assertEquals(Collections.singletonList("dog"), values);
    }

    // ---- Duplicate values in the collection --------------------------------

    @Test
    public void testRetainMatching_WithDuplicateValues() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "foo", "bar"));
        StringCollectionUtil.retainMatching(values, "foo");
        // retainAll on a list with duplicates keeps all matching duplicates
        assertEquals(Arrays.asList("foo", "foo"), values);
    }

    @Test
    public void testRemoveMatching_WithDuplicateValues() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "foo", "bar"));
        StringCollectionUtil.removeMatching(values, "foo");
        assertEquals(Collections.singletonList("bar"), values);
    }

    // ---- Null arguments -----------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testRetainMatching_NullValues_ThrowsNPE() {
        StringCollectionUtil.retainMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatching_NullPatternsCollection_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, (Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatching_NullValues_ThrowsNPE() {
        StringCollectionUtil.removeMatching(null, ".*");
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatching_NullPatternsCollection_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, (Collection<String>) null);
    }

    // ---- Null pattern element ------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testRetainMatching_NullPatternElement_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, (String) null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatching_NullPatternElement_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, (String) null);
    }

    // ---- Invalid regex pattern ------------------------------------------------

    @Test(expected = java.util.regex.PatternSyntaxException.class)
    public void testRetainMatching_InvalidRegex_ThrowsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.retainMatching(values, "[unclosed");
    }

    @Test(expected = java.util.regex.PatternSyntaxException.class)
    public void testRemoveMatching_InvalidRegex_ThrowsPatternSyntaxException() {
        List<String> values = new ArrayList<>(Arrays.asList("a"));
        StringCollectionUtil.removeMatching(values, "[unclosed");
    }

    /* -------------------------------------------------------------
     *  Consistency between varargs and collection overloads
     * ------------------------------------------------------------- */

    @Test
    public void testRetainMatching_VarargsEqualsCollection() {
        List<String> values1 = new ArrayList<>(Arrays.asList("one", "two", "three"));
        List<String> values2 = new ArrayList<>(values1);
        String[] patterns = {"t.*", "th.*"};

        StringCollectionUtil.retainMatching(values1, patterns);
        StringCollectionUtil.retainMatching(values2, Arrays.asList(patterns));

        assertEquals(values1, values2);
    }

    @Test
    public void testRemoveMatching_VarargsEqualsCollection() {
        List<String> values1 = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        List<String> values2 = new ArrayList<>(values1);
        String[] patterns = {"a.*", "g.*"};

        StringCollectionUtil.removeMatching(values1, patterns);
        StringCollectionUtil.removeMatching(values2, Arrays.asList(patterns));

        assertEquals(values1, values2);
    }

}
