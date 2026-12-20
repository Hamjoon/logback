package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtilTest {

    /* -------------------------------------------------------------
     * retainMatching – var‑args overload
     * ------------------------------------------------------------- */

    @Test
    public void retainMatching_varArgs_simpleMatch() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "cherry"));
        StringCollectionUtil.retainMatching(values, "ba.*");   // should keep only "banana"

        assertEquals(Collections.singletonList("banana"), values);
    }

    @Test
    public void retainMatching_varArgs_multiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "cow", "donkey"));
        // pattern "d.*" matches dog and donkey, pattern "c.t" matches cat
        StringCollectionUtil.retainMatching(values, "d.*", "c.t");

        // order must be the same as original list for the retained elements
        List<String> expected = Arrays.asList("cat", "dog", "donkey");
        assertEquals(expected, values);
    }

    @Test
    public void retainMatching_varArgs_noMatchLeavesCollectionEmpty() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three"));
        StringCollectionUtil.retainMatching(values, "four", "five");

        assertTrue(values.isEmpty());
    }

    @Test
    public void retainMatching_varArgs_emptyPatternArrayDoesNothing() {
        List<String> original = Arrays.asList("x", "y", "z");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.retainMatching(values); // no patterns supplied

        // collection must stay unchanged
        assertEquals(original, values);
    }

    @Test
    public void retainMatching_varArgs_duplicatePatternsDoNotDuplicateElements() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta"));
        // pattern "a.*" matches "alpha" twice because we pass it twice,
        // but retainMatching must not duplicate entries.
        StringCollectionUtil.retainMatching(values, "a.*", "a.*");

        assertEquals(Collections.singletonList("alpha"), values);
    }

    /* -------------------------------------------------------------
     * retainMatching – collection overload
     * ------------------------------------------------------------- */

    @Test
    public void retainMatching_collection_simpleMatch() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue"));
        Collection<String> patterns = Arrays.asList("g.*", "b.*"); // keep green and blue
        StringCollectionUtil.retainMatching(values, patterns);

        List<String> expected = Arrays.asList("green", "blue");
        assertEquals(expected, values);
    }

    @Test
    public void retainMatching_collection_emptyPatternsDoesNothing() {
        List<String> original = Arrays.asList("a", "b");
        List<String> values = new ArrayList<>(original);
        Collection<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.retainMatching(values, emptyPatterns);

        // early return – collection must be unchanged
        assertEquals(original, values);
    }

    @Test
    public void retainMatching_collection_patternMatchesAll() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three"));
        Collection<String> patterns = Collections.singletonList(".*"); // matches everything

        StringCollectionUtil.retainMatching(values, patterns);

        assertEquals(Arrays.asList("one", "two", "three"), values);
    }

    /* -------------------------------------------------------------
     * removeMatching – var‑args overload
     * ------------------------------------------------------------- */

    @Test
    public void removeMatching_varArgs_simpleRemoval() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "cow"));
        StringCollectionUtil.removeMatching(values, "c.*"); // should remove cat and cow

        assertEquals(Collections.singletonList("dog"), values);
    }

    @Test
    public void removeMatching_varArgs_multiplePatternsWithOverlap() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        // "a.*" matches alpha and alpha (again) and gamma; ".*a" matches beta and delta
        StringCollectionUtil.removeMatching(values, "a.*", ".*a");

        // All elements contain an 'a' either at start or end, so collection becomes empty
        assertTrue(values.isEmpty());
    }

    @Test
    public void removeMatching_varArgs_noPatternMatchesNothing() {
        List<String> original = Arrays.asList("one", "two");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(values, "three", "four");

        // No element matches – collection stays the same
        assertEquals(original, values);
    }

    @Test
    public void removeMatching_varArgs_emptyPatternArrayDoesNothing() {
        List<String> original = Arrays.asList("x", "y");
        List<String> values = new ArrayList<>(original);
        StringCollectionUtil.removeMatching(values); // no patterns

        assertEquals(original, values);
    }

    @Test
    public void removeMatching_varArgs_duplicatePatternsDoNotCauseIssues() {
        List<String> values = new ArrayList<>(Arrays.asList("foo", "bar"));
        // pattern "f.*" matches "foo". Duplicate should not cause a ConcurrentModificationException.
        StringCollectionUtil.removeMatching(values, "f.*", "f.*");

        assertEquals(Collections.singletonList("bar"), values);
    }

    /* -------------------------------------------------------------
     * removeMatching – collection overload
     * ------------------------------------------------------------- */

    @Test
    public void removeMatching_collection_simpleRemoval() {
        List<String> values = new ArrayList<>(Arrays.asList("red", "green", "blue"));
        Collection<String> patterns = Collections.singletonList("g.*"); // remove green
        StringCollectionUtil.removeMatching(values, patterns);

        List<String> expected = Arrays.asList("red", "blue");
        assertEquals(expected, values);
    }

    @Test
    public void removeMatching_collection_emptyPatternsDoesNothing() {
        List<String> original = Arrays.asList("a", "b", "c");
        List<String> values = new ArrayList<>(original);
        Collection<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.removeMatching(values, emptyPatterns);

        assertEquals(original, values);
    }

    @Test
    public void removeMatching_collection_patternMatchesAllElements() {
        List<String> values = new ArrayList<>(Arrays.asList("x1", "x2", "x3"));
        Collection<String> patterns = Collections.singletonList("x\\d"); // matches all three

        StringCollectionUtil.removeMatching(values, patterns);

        assertTrue(values.isEmpty());
    }

    @Test
    public void removeMatching_collection_multiplePatternsPartialOverlap() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "apricot", "banana", "blueberry"));
        Collection<String> patterns = Arrays.asList("a.*", ".*berry"); // remove apple, apricot, blueberry

        StringCollectionUtil.removeMatching(values, patterns);

        List<String> expected = Collections.singletonList("banana");
        assertEquals(expected, values);
    }
}
