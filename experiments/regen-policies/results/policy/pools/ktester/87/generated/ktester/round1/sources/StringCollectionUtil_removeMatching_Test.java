package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_removeMatching_Test {

    /* --------------------------------------------------------------------- *
     *  Helper – mirrors the private helper used in the original test suite *
     * --------------------------------------------------------------------- */
    private List<String> stringToList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// both arguments null
        Arguments.of(null, null, NullPointerException.class), // values null, patterns non‑null
        Arguments.of(null, new String[] { ".*" }, NullPointerException.class), // values non‑null, patterns null
        Arguments.of(new ArrayList<String>(), null, NullPointerException.class));
    }

    @Test
    void removeMatchingWithNoPatternsLeavesCollectionUnchanged() {
        Collection<String> values = stringToList("A", "B");
        StringCollectionUtil.removeMatching(values);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    void removeMatchingWithSingleMatchingPatternRemovesElement() {
        Collection<String> values = stringToList("A", "B");
        StringCollectionUtil.removeMatching(values, "A");
        assertEquals(1, values.size());
        assertTrue(values.contains("B"));
        assertFalse(values.contains("A"));
    }

    @Test
    void removeMatchingWithSingleNonMatchingPatternLeavesCollectionUnchanged() {
        Collection<String> values = stringToList("A", "B");
        StringCollectionUtil.removeMatching(values, "C");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    void removeMatchingWithMultiplePatternsRemovesAllMatches() {
        Collection<String> values = stringToList("A", "B", "C", "D");
        StringCollectionUtil.removeMatching(values, "A", "C", "X");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("B", "D")));
        assertFalse(values.contains("A"));
        assertFalse(values.contains("C"));
    }

    @Test
    void removeMatchingWithRegexPatternRemovesMatchingElements() {
        // The implementation treats patterns as regular expressions.
        Collection<String> values = stringToList("apple", "apricot", "banana", "application");
        // pattern "app.*" should match "apple", "application"
        StringCollectionUtil.removeMatching(values, "app.*");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("apricot", "banana")));
        assertFalse(values.contains("apple"));
        assertFalse(values.contains("application"));
    }

    @Test
    void removeMatchingWhenAllElementsMatchResultsInEmptyCollection() {
        Collection<String> values = stringToList("X", "Y", "Z");
        // matches everything
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: values={0}, patterns={1}")
    @MethodSource("nullHandlingProvider")
    void removeMatching_NullHandling(Collection<String> values, String[] patterns, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_BasicMatching() {
        Collection<String> values = stringToList("apple", "banana", "apricot");
        StringCollectionUtil.removeMatching(values, "^ap.*");
        assertEquals(List.of("banana"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_NoMatches() {
        Collection<String> values = stringToList("cat", "dog", "mouse");
        StringCollectionUtil.removeMatching(values, "^z");
        assertEquals(List.of("cat", "dog", "mouse"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_EmptyValuesCollection() {
        // empty list
        Collection<String> values = stringToList();
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_EmptyPatternsArray() {
        Collection<String> values = stringToList("one", "two");
        // no patterns passed
        StringCollectionUtil.removeMatching(values);
        assertEquals(List.of("one", "two"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_MultiplePatterns() {
        Collection<String> values = stringToList("alpha", "beta", "gamma", "delta");
        StringCollectionUtil.removeMatching(values, "a.*", ".*a");
        assertEquals(List.of("beta", "delta"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_ComplexRegex() {
        Collection<String> values = stringToList("file1.txt", "file2.log", "image.png", "file3.txt");
        // patterns: ".*\.txt$", "file[0-9]\.log"
        StringCollectionUtil.removeMatching(values, ".*\\.txt$", "file[0-9]\\.log");
        assertEquals(List.of("image.png"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_PatternWithSpecialCharacters() {
        Collection<String> values = stringToList("a+b", "a*b", "a?b", "ab");
        StringCollectionUtil.removeMatching(values, "a\\+b", "a\\*b");
        assertEquals(List.of("a?b", "ab"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_DuplicatePatterns() {
        Collection<String> values = stringToList("dup", "unique", "dup");
        StringCollectionUtil.removeMatching(values, "dup", "dup");
        assertEquals(List.of("unique"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_PatternMatchingEntireString() {
        Collection<String> values = stringToList("exact", "partial", "exacting");
        StringCollectionUtil.removeMatching(values, "exact");
        assertEquals(List.of("partial", "exacting"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_PatternMatchingSubset() {
        Collection<String> values = stringToList("contain", "container", "content", "other");
        StringCollectionUtil.removeMatching(values, ".*tain.*");
        assertEquals(List.of("other"), new ArrayList<>(values));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_InvalidRegexPattern() {
        Collection<String> values = stringToList("alpha", "beta", "gamma");
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.removeMatching(values, "[unclosed", "beta"));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_UnmodifiableCollection() {
        List<String> mutable = new ArrayList<>(Arrays.asList("keep", "remove"));
        Collection<String> values = Collections.unmodifiableList(mutable);
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.removeMatching(values, "remove"));
    }

    // --------------------------------------------------------------------- //
    @Test
    void removeMatching_NullElementInsidePatternsArray() {
        Collection<String> values = stringToList("one", "two");
        String[] patterns = new String[] { null, ".*" };
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }
}