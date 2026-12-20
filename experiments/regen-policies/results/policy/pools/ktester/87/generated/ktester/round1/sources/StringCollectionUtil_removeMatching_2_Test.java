package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_removeMatching_2_Test {

    /* --------------------------------------------------------------------- */
    private List<String> stringToList(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("Basic functionality - single pattern match", Arrays.asList("apple", "banana", "apricot"), Collections.singletonList("a.*"), Collections.singletonList("banana")), Arguments.of("Basic functionality - multiple patterns with overlapping matches", Arrays.asList("cat", "caterpillar", "dog", "cattle", "bird"), Arrays.asList("cat.*", ".*dog"), Collections.singletonList("bird")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithEmptyPatternCollection_DoesNotModifyValues() {
        // given
        Collection<String> values = stringToList("A", "B", "C");
        Collection<String> patterns = Collections.emptyList();
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithSingleExactPattern_RemovesMatchingValue() {
        // given
        Collection<String> values = stringToList("alpha", "beta", "gamma");
        Collection<String> patterns = Collections.singletonList("beta");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("alpha", "gamma")));
        assertFalse(values.contains("beta"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithRegexPattern_RemovesAllMatchingValues() {
        // given
        Collection<String> values = stringToList("test1", "test2", "demo");
        // pattern "test.*" matches both "test1" and "test2"
        Collection<String> patterns = Collections.singletonList("test.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("demo"));
        assertFalse(values.contains("test1"));
        assertFalse(values.contains("test2"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithMultiplePatterns_RemovesAllMatches() {
        // given
        Collection<String> values = stringToList("cat", "cater", "dog", "dogma", "bird");
        Collection<String> patterns = Arrays.asList("cat.*", "dog");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        // "cat" and "cater" match "cat.*", "dog" matches "dog"
        // "dogma" does NOT match either pattern
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("dogma", "bird")));
        assertFalse(values.contains("cat"));
        assertFalse(values.contains("cater"));
        assertFalse(values.contains("dog"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithNonMatchingPatterns_LeavesCollectionUnchanged() {
        // given
        Collection<String> values = stringToList("one", "two", "three");
        Collection<String> patterns = Arrays.asList("four", "five.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithEmptyValuesCollection_RemainsEmpty() {
        // given
        Collection<String> values = new ArrayList<String>();
        Collection<String> patterns = Arrays.asList(".*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertTrue(values.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void removeMatching_BasicFunctionality(String description, List<String> initialValues, List<String> patternList, List<String> expectedRemaining) {
        // given
        Collection<String> values = stringToList(initialValues.toArray(new String[0]));
        Collection<String> patterns = new ArrayList<>(patternList);
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(expectedRemaining.size(), values.size(), "Unexpected collection size after removal");
        assertTrue(values.containsAll(expectedRemaining), "Remaining collection does not contain expected elements");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithEscapedRegexPattern_RemovesCorrectValue() {
        // given
        Collection<String> values = stringToList("file.txt", "file1.txt", "file2.log", "document.pdf");
        // pattern "file\\d+\\.txt" matches "file1.txt" only
        Collection<String> patterns = Collections.singletonList("file\\d+\\.txt");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("file.txt", "file2.log", "document.pdf")));
        assertFalse(values.contains("file1.txt"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_NullValuesCollection_ThrowsNPE() {
        // given
        Collection<String> values = null;
        Collection<String> patterns = Collections.singletonList(".*");
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_NullPatternsCollection_ThrowsNPE() {
        // given
        Collection<String> values = stringToList("a", "b");
        Collection<String> patterns = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_InvalidRegexPattern_ThrowsPatternSyntaxException() {
        // given
        Collection<String> values = stringToList("test");
        Collection<String> patterns = Collections.singletonList("[unclosed");
        // when / then
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_DuplicatePatterns_RemovesMatchingValuesOnlyOnce() {
        // given
        Collection<String> values = stringToList("alpha", "beta", "gamma", "delta");
        // duplicate
        Collection<String> patterns = Arrays.asList("a.*", "a.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("beta", "gamma", "delta")));
        assertFalse(values.contains("alpha"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_DuplicateValues_AllOccurrencesRemoved() {
        // given
        Collection<String> values = stringToList("repeat", "repeat", "unique");
        Collection<String> patterns = Collections.singletonList("repeat");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("unique"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_NullElementInsidePatterns_ThrowsNPE() {
        // given
        Collection<String> values = stringToList("one", "two");
        // Create a list with a null entry
        List<String> patterns = new ArrayList<>();
        patterns.add(null);
        patterns.add("t.*");
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_NullElementInsideValues_ThrowsNPE() {
        // given
        List<String> rawValues = new ArrayList<>();
        rawValues.add("valid");
        rawValues.add(null);
        rawValues.add("alsoValid");
        @SuppressWarnings("unchecked")
        Collection<String> // bypass generic check
        values = (Collection) rawValues;
        Collection<String> patterns = Collections.singletonList("v.*");
        // when / then
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_EmptyStringPattern_RemovesEmptyValuesOnly() {
        // given
        Collection<String> values = stringToList("", "nonEmpty");
        Collection<String> patterns = Collections.singletonList("");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("nonEmpty"));
        assertFalse(values.contains(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_MatchAllPattern_EmptiesCollection() {
        // given
        Collection<String> values = stringToList("a", "b", "c");
        Collection<String> patterns = Collections.singletonList(".*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertTrue(values.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_WithHashSetValues_RemovesMatchingElement() {
        // given
        Set<String> values = new HashSet<>(Arrays.asList("set1", "set2", "set3"));
        Collection<String> patterns = Collections.singletonList("set2");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("set1", "set3")));
        assertFalse(values.contains("set2"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_CaseSensitivePattern_RemovesOnlyExactCaseMatches() {
        // given
        Collection<String> values = stringToList("Apple", "apricot", "BANANA");
        Collection<String> patterns = Collections.singletonList("A.*");
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("apricot", "BANANA")));
        assertFalse(values.contains("Apple"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_UnmodifiableValuesCollection_ThrowsUnsupportedOperationException() {
        // given
        Collection<String> mutable = stringToList("keep", "removeMe");
        Collection<String> values = Collections.unmodifiableCollection(mutable);
        Collection<String> patterns = Collections.singletonList("remove.*");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeMatching_NonStringElementInValues_ThrowsClassCastException() {
        // given
        List rawValues = new ArrayList();
        rawValues.add("validString");
        // Integer, not a String
        rawValues.add(123);
        rawValues.add("another");
        @SuppressWarnings("unchecked")
        Collection<String> // bypass compile‑time generic check
        values = (Collection) rawValues;
        Collection<String> patterns = Collections.singletonList(".*");
        // when / then
        assertThrows(ClassCastException.class, () -> StringCollectionUtil.removeMatching(values, patterns));
    }
}
