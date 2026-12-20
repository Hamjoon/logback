package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.PatternSyntaxException;

class StringCollectionUtil_retainMatching_2_Test {

    /**
     * Helper to create a mutable list from var‑args.
     */
    private List<String> toList(String... elements) {
        return new ArrayList<>(Arrays.asList(elements));
    }

    @Test
    void testRetainMatchingWithEmptyPatternsCollection() {
        Collection<String> values = toList("A", "B", "C");
        Collection<String> patterns = Collections.emptyList();
        // invoke the focal method
        StringCollectionUtil.retainMatching(values, patterns);
        // When patterns are empty the original collection must stay unchanged
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
    }

    @Test
    void testRetainMatchingWithSinglePatternThatMatches() {
        Collection<String> values = toList("alpha", "beta", "gamma");
        Collection<String> patterns = toList("beta");
        StringCollectionUtil.retainMatching(values, patterns);
        // Only the matching element should remain
        assertEquals(1, values.size());
        assertTrue(values.contains("beta"));
    }

    @Test
    void testRetainMatchingWithSinglePatternThatDoesNotMatch() {
        Collection<String> values = toList("alpha", "beta", "gamma");
        Collection<String> patterns = toList("delta");
        StringCollectionUtil.retainMatching(values, patterns);
        // No element matches, collection must become empty
        assertTrue(values.isEmpty());
    }

    @Test
    void testRetainMatchingWithMultiplePatternsAndOverlappingMatches() {
        Collection<String> values = toList("cat", "cater", "dog", "cattle", "catalog");
        Collection<String> patterns = toList("cat.*", ".*log");
        StringCollectionUtil.retainMatching(values, patterns);
        // Expected matches: "cat", "cater", "cattle", "catalog"
        List<String> expected = Arrays.asList("cat", "cater", "cattle", "catalog");
        assertEquals(expected.size(), values.size());
        assertTrue(values.containsAll(expected));
        // Ensure non‑matching element is gone
        assertFalse(values.contains("dog"));
    }

    @Test
    void testRetainMatchingDoesNotDuplicateMatchesWhenMultiplePatternsMatchSameValue() {
        Collection<String> values = toList("test123", "example", "sample");
        // Both patterns match "test123"
        Collection<String> patterns = toList("test\\d+", "test.*");
        StringCollectionUtil.retainMatching(values, patterns);
        // "test123" should appear only once in the resulting collection
        assertEquals(1, values.size());
        assertTrue(values.contains("test123"));
    }

    @Test
    void testRetainMatchingWithEmptyValuesCollection() {
        // empty collection
        Collection<String> values = toList();
        // any pattern
        Collection<String> patterns = toList(".*");
        StringCollectionUtil.retainMatching(values, patterns);
        // Empty values collection stays empty
        assertTrue(values.isEmpty());
    }

    @Test
    void testRetainMatchingWildcardPatternMatchesAll() {
        Collection<String> values = toList("one", "two", "three");
        Collection<String> patterns = toList(".*");
        StringCollectionUtil.retainMatching(values, patterns);
        // All elements should remain unchanged
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
    }

    @Test
    void testRetainMatchingWithDuplicateValuesAndDuplicatePatterns() {
        // values contain duplicate "dup"
        Collection<String> values = toList("dup", "dup", "unique");
        // patterns also contain duplicate "dup"
        Collection<String> patterns = toList("dup", "dup");
        StringCollectionUtil.retainMatching(values, patterns);
        // Both occurrences of "dup" must be retained; "unique" removed
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("dup", "dup")));
        assertFalse(values.contains("unique"));
    }

    @Test
    void testRetainMatchingNullPatternsCollection() {
        Collection<String> values = toList("a", "b");
        Collection<String> patterns = null;
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void testRetainMatchingNullValuesCollection() {
        Collection<String> values = null;
        Collection<String> patterns = toList(".*");
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void testRetainMatchingNullPatternElement() {
        Collection<String> values = toList("alpha", "beta");
        // patterns list contains a null element
        Collection<String> patterns = new ArrayList<>();
        patterns.add(null);
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void testRetainMatchingInvalidRegexPattern() {
        Collection<String> values = toList("test1", "test2");
        // malformed regex
        Collection<String> patterns = toList("[unclosed");
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void testRetainMatchingNullValueElement() {
        Collection<String> values = new ArrayList<>();
        values.add("valid");
        // null element
        values.add(null);
        values.add("alsoValid");
        Collection<String> patterns = toList(".*");
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void testRetainMatchingUnmodifiableValuesCollection() {
        // Create an unmodifiable view of a mutable list
        Collection<String> values = Collections.unmodifiableCollection(toList("x", "y"));
        Collection<String> patterns = toList("x");
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }
}
