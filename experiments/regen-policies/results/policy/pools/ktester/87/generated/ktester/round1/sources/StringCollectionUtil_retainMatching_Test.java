package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

// No mocks are actually needed, but kept to match the template
@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_retainMatching_Test {

    private List<String> stringToList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    private Collection<String> stringToCollection(String... values) {
        return stringToList(values);
    }

    private static Stream<Arguments> basicMatchingProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "blueberry")), new String[] { "^a.*" }, Arrays.asList("apple", "apricot"), "Only strings starting with 'a' should be retained when a single simple regex pattern is supplied."), Arguments.of(new ArrayList<>(Arrays.asList("cat", "dog", "cattle", "dove")), new String[] { "c.*", "d.*" }, Arrays.asList("cat", "dog", "cattle", "dove"), "All elements match at least one of the two patterns, so the collection remains unchanged."), Arguments.of(new ArrayList<>(Arrays.asList("red", "green", "blue", "yellow")), new String[] { "^g.*", "^b.*" }, Arrays.asList("green", "blue"), "Elements matching either 'g' or 'b' prefix should be retained; others are removed."));
    }

    private static Stream<Arguments> emptyInputsProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(), new String[] { "^.*$" }, Collections.emptyList(), "When the values collection is empty, it stays empty regardless of patterns."), Arguments.of(new ArrayList<>(Arrays.asList("one", "two")), new String[] {}, Collections.emptyList(), "When no patterns are supplied, nothing matches, so the collection should be cleared."), Arguments.of(new ArrayList<>(), new String[] {}, Collections.emptyList(), "Both values and patterns are empty; result is an empty collection."));
    }

    private static Stream<Arguments> regexEdgeCasesProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(Arrays.asList("123", "abc", "a1b2", "456")), new String[] { "\\d+" }, Arrays.asList("123", "456"), "Pattern '\\d+' matches strings consisting solely of digits."), Arguments.of(new ArrayList<>(Arrays.asList("file.txt", "file.jpeg", "image.png", "doc.pdf")), new String[] { ".*\\.txt$", ".*\\.png$" }, Arrays.asList("file.txt", "image.png"), "Patterns with escaped dot and end‑of‑string anchor should retain only .txt and .png files."), Arguments.of(new ArrayList<>(Arrays.asList("case", "Case", "CASE")), new String[] { "(?i)^case$" }, Arrays.asList("case", "Case", "CASE"), "Case‑insensitive regex should retain all variations of the word 'case'."));
    }

    @Test
    void retainMatching_WithNoPatterns_ShouldLeaveCollectionUnchanged() {
        Collection<String> values = stringToCollection("A", "B", "C");
        StringCollectionUtil.retainMatching(values);
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
    }

    @Test
    void retainMatching_WithExactMatchPattern_ShouldKeepMatchingElementsOnly() {
        Collection<String> values = stringToCollection("A", "B", "C");
        StringCollectionUtil.retainMatching(values, "B");
        assertEquals(1, values.size());
        assertTrue(values.contains("B"));
    }

    @Test
    void retainMatching_WithNonMatchingPattern_ShouldResultInEmptyCollection() {
        Collection<String> values = stringToCollection("A", "B");
        StringCollectionUtil.retainMatching(values, "Z");
        assertTrue(values.isEmpty());
    }

    @Test
    void retainMatching_WithMultiplePatterns_ShouldKeepElementsMatchingAnyPattern() {
        Collection<String> values = stringToCollection("apple", "banana", "cherry", "date");
        // regex patterns
        StringCollectionUtil.retainMatching(values, "a.*", "c.*");
        // Expected to keep "apple", "banana", "cherry"
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("apple", "banana", "cherry")));
        assertFalse(values.contains("date"));
    }

    @Test
    void retainMatching_WithNullCollection_ShouldThrowNullPointerException() {
        Collection<String> values = null;
        assertThrows(NullPointerException.class, () -> {
            StringCollectionUtil.retainMatching(values, ".*");
        });
    }

    @Test
    void retainMatching_WithNullPatternArray_ShouldTreatAsNoPatterns() {
        Collection<String> values = stringToCollection("A", "B");
        // Passing a null var‑args array is equivalent to calling the overload with no patterns.
        StringCollectionUtil.retainMatching(values, (String[]) null);
        // No patterns => collection unchanged
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    void retainMatching_WithPatternCollection_ShouldBehaveLikeVarArgsVersion() {
        Collection<String> values = stringToCollection("alpha", "beta", "gamma");
        // regexes
        Collection<String> patterns = Arrays.asList("a.*", "g.*");
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("alpha", "gamma")));
        assertFalse(values.contains("beta"));
    }

    @Test
    void retainMatching_WithEmptyPatternCollection_ShouldLeaveCollectionUnchanged() {
        Collection<String> values = stringToCollection("x", "y");
        // empty
        Collection<String> patterns = Arrays.asList();
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("x", "y")));
    }

    @Test
    void retainMatching_WithEmptyValuesCollection_ShouldRemainEmpty() {
        Collection<String> values = new ArrayList<String>();
        StringCollectionUtil.retainMatching(values, ".*");
        assertTrue(values.isEmpty());
    }

    // -------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicMatchingProvider")
    void retainMatching_BasicMatching(Collection<String> values, String[] patterns, Collection<String> expected, String description) {
        // Mutate the collection in‑place
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(new HashSet<>(expected), new HashSet<>(values), description);
    }

    // -------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("emptyInputsProvider")
    void retainMatching_EmptyInputs(Collection<String> values, String[] patterns, Collection<String> expected, String description) {
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(expected, values, description);
    }

    // -------------------------------------------------
    @Test
    void retainMatching_NullValues_ShouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(null, ".*"));
    }

    @Test
    void retainMatching_NullPatternsArray_ShouldThrowNPE() {
        Collection<String> values = stringToCollection("alpha", "beta");
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, (String[]) null));
    }

    // -------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("regexEdgeCasesProvider")
    void retainMatching_RegexEdgeCases(Collection<String> values, String[] patterns, Collection<String> expected, String description) {
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(new HashSet<>(expected), new HashSet<>(values), description);
    }

    // -------------------------------------------------
    @Test
    void retainMatching_DuplicateValuesRetained() {
        Collection<String> values = new ArrayList<>(Arrays.asList("dup", "dup", "unique"));
        StringCollectionUtil.retainMatching(values, "dup");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("dup", "dup")));
    }

    @Test
    void retainMatching_DuplicatePatternsIgnored() {
        Collection<String> values = new ArrayList<>(Arrays.asList("a", "b", "c"));
        StringCollectionUtil.retainMatching(values, "a", "a", "b");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("a", "b")));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_NullElementInValues_ShouldThrowNPE() {
        Collection<String> values = new ArrayList<>(Arrays.asList("alpha", null, "beta"));
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, "a.*"));
    }

    @Test
    void retainMatching_NullElementInPatternsArray_ShouldThrowNPE() {
        Collection<String> values = new ArrayList<>(Collections.singletonList("a"));
        String[] patterns = new String[] { "a", null };
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_EmptyPatternMatchesOnlyEmptyString() {
        Collection<String> values = new ArrayList<>(Arrays.asList("", "nonempty"));
        StringCollectionUtil.retainMatching(values, "");
        assertEquals(1, values.size());
        assertTrue(values.contains(""));
    }

    @Test
    void retainMatching_ExplicitEmptyRegexAnchorsEmptyString() {
        Collection<String> values = new ArrayList<>(Arrays.asList("", "a"));
        StringCollectionUtil.retainMatching(values, "^$");
        assertEquals(1, values.size());
        assertTrue(values.contains(""));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_WhitespacePattern() {
        Collection<String> values = new ArrayList<>(Arrays.asList("   ", "a b", "c"));
        StringCollectionUtil.retainMatching(values, "\\s+");
        assertEquals(1, values.size());
        assertTrue(values.contains("   "));
    }

    @Test
    void retainMatching_UnicodeLetterPattern() {
        Collection<String> values = new ArrayList<>(Arrays.asList("café", "naïve", "resume"));
        StringCollectionUtil.retainMatching(values, "\\p{L}+");
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("café", "naïve", "resume")));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_InvalidRegex_ShouldThrowPatternSyntaxException() {
        Collection<String> values = new ArrayList<>(Collections.singletonList("test"));
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.retainMatching(values, "["));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_CollectionOverload_MutatesOriginalCollection() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> patterns = Collections.singletonList("x");
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(1, values.size());
        assertTrue(values.contains("x"));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_UnmodifiableValues_ShouldThrowUnsupportedOperationException() {
        Collection<String> values = Collections.unmodifiableCollection(new ArrayList<>(Arrays.asList("apple", "banana")));
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.retainMatching(values, "apple"));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_ImmutableListValues_ShouldThrowUnsupportedOperationException() {
        Collection<String> values = List.of("cat", "dog");
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.retainMatching(values, "cat"));
    }

    // -------------------------------------------------
    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    void retainMatching_RawCollectionWithNonString_ShouldThrowClassCastException() {
        Collection raw = new ArrayList();
        // Integer
        raw.add(123);
        // String
        raw.add("valid");
        Collection<String> values = (Collection<String>) raw;
        assertThrows(ClassCastException.class, () -> StringCollectionUtil.retainMatching(values, "valid"));
    }

    // -------------------------------------------------
    @Test
    void retainMatching_UnmodifiablePatternsCollection_ShouldWork() {
        Collection<String> values = new ArrayList<>(Arrays.asList("x", "y", "z"));
        Collection<String> patterns = Collections.unmodifiableCollection(Collections.singletonList("x"));
        // Use the overload that accepts a Collection<String> for patterns
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(1, values.size());
        assertTrue(values.contains("x"));
    }
}
