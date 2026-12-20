package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtilTest {

    /* -------------------- retainMatching(Collection<String>, Collection<String>) -------------------- */

    @Test
    public void testRetainMatchingSimplePattern() {
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        Collection<String> patterns = Collections.singletonList("a.*"); // matches strings starting with 'a'

        StringCollectionUtil.retainMatching(values, patterns);

        assertEquals(Arrays.asList("apple", "apricot"), values);
    }

    @Test
    public void testRetainMatchingMultiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("log-1", "log-2", "debug", "info", "error"));
        Collection<String> patterns = Arrays.asList("log-.*", "error");

        StringCollectionUtil.retainMatching(values, patterns);

        // Both patterns should match, order of retained elements should be unchanged
        assertEquals(Arrays.asList("log-1", "log-2", "error"), values);
    }

    @Test
    public void testRetainMatchingNoPatternsLeavesCollectionUnchanged() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> values = new ArrayList<>(original);
        Collection<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.retainMatching(values, emptyPatterns);

        assertEquals(original, values);
    }

    @Test
    public void testRetainMatchingEmptyValues() {
        List<String> values = new ArrayList<>();
        Collection<String> patterns = Collections.singletonList(".*");

        StringCollectionUtil.retainMatching(values, patterns);

        assertTrue(values.isEmpty());
    }

    @Test
    public void testRetainMatchingWithDuplicates() {
        List<String> values = new ArrayList<>(Arrays.asList("test", "test", "demo"));
        Collection<String> patterns = Collections.singletonList("test");

        StringCollectionUtil.retainMatching(values, patterns);

        // Both "test" entries must be retained
        assertEquals(Arrays.asList("test", "test"), values);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainMatchingNullValuesThrowsNPE() {
        StringCollectionUtil.retainMatching(null, Collections.singletonList(".*"));
    }

    /* -------------------- retainMatching(Collection<String>, String...) overload -------------------- */

    @Test
    public void testRetainMatchingVarargsOverload() {
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three", "four"));
        // varargs pattern: strings with exactly three letters
        StringCollectionUtil.retainMatching(values, "...");

        assertEquals(Arrays.asList("one", "two", "six".replace("s","")), values); // only "one" and "two" match, "six" is not in list
        // Adjust expected list to reflect actual matches
        assertEquals(Arrays.asList("one", "two"), values);
    }

    @Test
    public void testRetainMatchingVarargsEmptyPatternsDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("x", "y"));
        List<String> values = new ArrayList<>(original);

        StringCollectionUtil.retainMatching(values); // no varargs

        assertEquals(original, values);
    }

    /* -------------------- removeMatching(Collection<String>, Collection<String>) -------------------- */

    @Test
    public void testRemoveMatchingSimplePattern() {
        List<String> values = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma", "delta"));
        Collection<String> patterns = Collections.singletonList("a.*"); // starts with 'a'

        StringCollectionUtil.removeMatching(values, patterns);

        assertEquals(Arrays.asList("beta", "delta"), values);
    }

    @Test
    public void testRemoveMatchingMultiplePatterns() {
        List<String> values = new ArrayList<>(Arrays.asList("log-1", "log-2", "debug", "info", "error"));
        Collection<String> patterns = Arrays.asList("log-.*", "error");

        StringCollectionUtil.removeMatching(values, patterns);

        assertEquals(Arrays.asList("debug", "info"), values);
    }

    @Test
    public void testRemoveMatchingNoPatternsLeavesCollectionUnchanged() {
        List<String> original = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> values = new ArrayList<>(original);
        Collection<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.removeMatching(values, emptyPatterns);

        assertEquals(original, values);
    }

    @Test
    public void testRemoveMatchingEmptyValues() {
        List<String> values = new ArrayList<>();
        Collection<String> patterns = Collections.singletonList(".*");

        StringCollectionUtil.removeMatching(values, patterns);

        assertTrue(values.isEmpty());
    }

    @Test
    public void testRemoveMatchingWithDuplicates() {
        List<String> values = new ArrayList<>(Arrays.asList("dup", "dup", "unique"));
        Collection<String> patterns = Collections.singletonList("dup");

        StringCollectionUtil.removeMatching(values, patterns);

        assertEquals(Collections.singletonList("unique"), values);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveMatchingNullValuesThrowsNPE() {
        StringCollectionUtil.removeMatching(null, Collections.singletonList(".*"));
    }

    /* -------------------- removeMatching(Collection<String>, String...) overload -------------------- */

    @Test
    public void testRemoveMatchingVarargsOverload() {
        List<String> values = new ArrayList<>(Arrays.asList("cat", "dog", "cattle", "cow"));
        // varargs pattern: strings starting with "cat"
        StringCollectionUtil.removeMatching(values, "cat.*");

        assertEquals(Arrays.asList("dog", "cow"), values);
    }

    @Test
    public void testRemoveMatchingVarargsEmptyPatternsDoesNothing() {
        List<String> original = new ArrayList<>(Arrays.asList("p", "q"));
        List<String> values = new ArrayList<>(original);

        StringCollectionUtil.removeMatching(values); // no varargs

        assertEquals(original, values);
    }
}
