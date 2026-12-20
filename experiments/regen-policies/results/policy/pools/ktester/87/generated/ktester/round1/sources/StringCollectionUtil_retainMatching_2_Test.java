package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.PatternSyntaxException;

class StringCollectionUtil_retainMatching_2_Test {

    /* --------------------------------------------------------------------- */
    private List<String> stringToList(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    @Test
    void retainMatching_EmptyPatterns_NoChange() {
        // given
        Collection<String> values = stringToList("A", "B");
        Collection<String> patterns = Collections.emptyList();
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    void retainMatching_SingleMatchingPattern_RetainsMatch() {
        // given
        Collection<String> values = stringToList("apple", "banana", "apricot");
        Collection<String> patterns = stringToList("a.*");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("apple", "apricot")));
        assertFalse(values.contains("banana"));
    }

    @Test
    void retainMatching_SingleNonMatchingPattern_EmptiesCollection() {
        // given
        Collection<String> values = stringToList("cat", "dog");
        Collection<String> patterns = stringToList("z.*");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertTrue(values.isEmpty());
    }

    @Test
    void retainMatching_MultiplePatterns_CombinedMatches() {
        // given
        Collection<String> values = stringToList("one", "two", "three", "four", "five");
        Collection<String> patterns = stringToList("t.*", "f.*");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        // Expected matches: "two", "three", "four"
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("two", "three", "four")));
    }

    @Test
    void retainMatching_PatternMatchesSameValueMultipleTimes_NoDuplicates() {
        // given
        Collection<String> values = stringToList("abc", "def");
        Collection<String> patterns = stringToList("a.*", ".*c");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        // "abc" matches both patterns but should appear only once in the result.
        assertEquals(1, values.size());
        assertTrue(values.contains("abc"));
    }

    @Test
    void retainMatching_NoMatches_EmptiesValues() {
        // given
        Collection<String> values = stringToList("dog", "cat", "mouse");
        Collection<String> patterns = stringToList("^z.*$", ".*123");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertTrue(values.isEmpty(), "All values should be removed when no pattern matches");
    }

    @Test
    void retainMatching_PartialMatches_RetainsOnlyMatchingElements() {
        // given
        Collection<String> values = stringToList("apple", "banana", "apricot", "cherry");
        Collection<String> patterns = stringToList("^ap.*$", ".*erry$");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("apple", "apricot", "cherry")));
        assertFalse(values.contains("banana"));
    }

    @Test
    void retainMatching_OverlappingPatterns_NoDuplicateEffect() {
        // given
        Collection<String> values = stringToList("one", "two", "three");
        // ".*" matches everything
        Collection<String> patterns = stringToList(".*", "t.*");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        // The collection should stay unchanged (all three elements)
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
    }

    @Test
    void retainMatching_InvalidRegexPattern_ThrowsPatternSyntaxException() {
        // given
        Collection<String> values = stringToList("test");
        // malformed regex
        Collection<String> patterns = stringToList("[unclosed");
        // when / then
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.retainMatching(values, patterns), "PatternSyntaxException should propagate for invalid regex");
    }

    @Test
    void retainMatching_NullValuesArgument_ThrowsNullPointerException() {
        // given
        Collection<String> values = null;
        Collection<String> patterns = stringToList(".*");
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void retainMatching_NullPatternsArgument_ThrowsNullPointerException() {
        // given
        Collection<String> values = stringToList("a", "b");
        Collection<String> patterns = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void retainMatching_EmptyValuesCollection_RemainsEmpty() {
        // given
        // empty list
        Collection<String> values = stringToList();
        Collection<String> patterns = stringToList("a.*");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertTrue(values.isEmpty(), "Empty values collection should stay empty");
    }

    @Test
    void retainMatching_DuplicateValuesRetained_AllOccurrences() {
        // given
        Collection<String> values = new ArrayList<>(Arrays.asList("dup", "dup", "unique"));
        Collection<String> patterns = stringToList("dup");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("dup", "dup")));
        assertFalse(values.contains("unique"));
    }

    @Test
    void retainMatching_DuplicatePatterns_NoExtraDuplicatesInResult() {
        // given
        Collection<String> values = stringToList("a", "b");
        // duplicate pattern
        Collection<String> patterns = stringToList("a", "a");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("a"));
        assertFalse(values.contains("b"));
    }

    @Test
    void retainMatching_NullPatternElement_ThrowsNullPointerException() {
        // given
        Collection<String> values = stringToList("x");
        // Create a list containing a null element
        Collection<String> patterns = new ArrayList<>();
        patterns.add(null);
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void retainMatching_NullValueElement_ThrowsNullPointerException() {
        // given
        Collection<String> values = new ArrayList<>();
        values.add("x");
        values.add(null);
        values.add("y");
        Collection<String> patterns = stringToList("x", "y");
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    void retainMatching_EmptyStringPattern_MatchesOnlyEmptyValue() {
        // given
        Collection<String> values = stringToList("", "nonempty");
        // empty regex
        Collection<String> patterns = stringToList("");
        // when
        StringCollectionUtil.retainMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains(""));
        assertFalse(values.contains("nonempty"));
    }

    @Test
    void retainMatching_UnmodifiableValuesCollection_ThrowsUnsupportedOperationException() {
        // given
        List<String> mutable = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> values = Collections.unmodifiableList(mutable);
        Collection<String> patterns = stringToList("a");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    @Test
    @SuppressWarnings("unchecked")
    void retainMatching_RawListWithNonStringElement_ThrowsClassCastException() {
        // given
        // Create a raw List that contains an Integer and a String
        List rawList = new ArrayList();
        // non‑String element
        rawList.add(1);
        // String element
        rawList.add("a");
        // unchecked assignment
        Collection<String> values = rawList;
        Collection<String> patterns = stringToList("a");
        // when / then
        assertThrows(ClassCastException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }
}
