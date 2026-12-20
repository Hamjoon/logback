package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_removeMatching_Test {

    private List<String> stringToList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    private Collection<String> stringToCollection(String... values) {
        return stringToList(values);
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("Both \"apple\" and \"date\" match the regex patterns and should be removed, leaving only the non‑matching elements.", Arrays.asList("apple", "banana", "cherry", "date"), new String[] { "a.*", "d.*" }, Arrays.asList("banana", "cherry")), Arguments.of("Only \"three\" starts with 't' and matches the pattern, so it should be removed.", Arrays.asList("one", "two", "three"), new String[] { "^t" }, Arrays.asList("one", "two")), Arguments.of("No element matches the pattern; the collection should remain unchanged.", Arrays.asList("alpha", "beta", "gamma"), new String[] { "z.*" }, Arrays.asList("alpha", "beta", "gamma")));
    }

    @Test
    void testRemoveMatchingVarargsWithNoPatterns() {
        Collection<String> values = stringToList("A", "B", "C");
        // invoke with no patterns – should leave the collection unchanged
        StringCollectionUtil.removeMatching(values);
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")), "Collection must remain unchanged when no patterns are supplied");
    }

    @Test
    void testRemoveMatchingVarargsWithMatchingPattern() {
        Collection<String> values = stringToList("A", "B", "C");
        // pattern "B" matches one element
        StringCollectionUtil.removeMatching(values, "B");
        assertFalse(values.contains("B"), "Element matching the pattern must be removed");
        assertTrue(values.containsAll(Arrays.asList("A", "C")), "Other elements must stay untouched");
    }

    @Test
    void testRemoveMatchingVarargsWithNoMatchingPattern() {
        Collection<String> values = stringToList("A", "B", "C");
        // pattern "X" does not match any element
        StringCollectionUtil.removeMatching(values, "X");
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")), "Collection must stay unchanged when pattern does not match");
    }

    @Test
    void testRemoveMatchingVarargsWithMultiplePatterns() {
        Collection<String> values = stringToList("apple", "banana", "cherry", "date");
        // remove "banana" and any string ending with "e" (regex ".*e")
        StringCollectionUtil.removeMatching(values, "banana", ".*e");
        assertFalse(values.contains("banana"));
        // matches ".*e"
        assertFalse(values.contains("apple"));
        // matches ".*e"
        assertFalse(values.contains("date"));
        // does not match any pattern
        assertTrue(values.contains("cherry"));
    }

    @Test
    void testRemoveMatchingCollectionWithNoPatterns() {
        Collection<String> values = stringToList("X", "Y");
        // empty pattern collection
        Collection<String> patterns = stringToCollection();
        StringCollectionUtil.removeMatching(values, patterns);
        assertTrue(values.containsAll(Arrays.asList("X", "Y")), "When pattern collection is empty, values must stay unchanged");
    }

    @Test
    void testRemoveMatchingCollectionWithMatchingPattern() {
        Collection<String> values = stringToList("alpha", "beta");
        Collection<String> patterns = stringToCollection("beta");
        StringCollectionUtil.removeMatching(values, patterns);
        assertFalse(values.contains("beta"));
        assertTrue(values.contains("alpha"));
    }

    @Test
    void testRemoveMatchingCollectionWithMultiplePatterns() {
        Collection<String> values = stringToList("one", "two", "three", "four");
        // ".*e" matches "one" and "three"
        Collection<String> patterns = stringToCollection("two", "four", ".*e");
        StringCollectionUtil.removeMatching(values, patterns);
        assertTrue(values.isEmpty(), "All elements should be removed by the supplied patterns");
    }

    @Test
    void testRemoveMatchingCollectionWithNoMatchingPattern() {
        Collection<String> values = stringToList("dog", "cat");
        Collection<String> patterns = stringToCollection("mouse");
        StringCollectionUtil.removeMatching(values, patterns);
        assertTrue(values.containsAll(Arrays.asList("dog", "cat")), "No elements should be removed when patterns do not match");
    }

    /**
     * BASIC FUNCTIONALITY **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void testRemoveMatchingVarargs_BasicFunctionality(String description, List<String> initialValues, String[] patterns, List<String> expectedRemaining) {
        Collection<String> values = new ArrayList<>(initialValues);
        StringCollectionUtil.removeMatching(values, patterns);
        assertEquals(expectedRemaining, new ArrayList<>(values), description);
    }

    /**
     * NULL ARGUMENTS **
     */
    @Test
    void testRemoveMatchingVarargs_NullValuesCollection() {
        Collection<String> values = null;
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, ".*"), "Passing a null collection for `values` should throw NullPointerException");
    }

    @Test
    void testRemoveMatchingVarargs_NullPatternsArray() {
        Collection<String> values = stringToList("a", "b");
        String[] patterns = null;
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Passing a null array for `patterns` should throw NullPointerException");
    }

    /**
     * EMPTY COLLECTIONS **
     */
    @Test
    void testRemoveMatchingVarargs_EmptyValuesCollection() {
        // empty
        Collection<String> values = stringToList();
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty(), "An empty `values` collection should remain empty regardless of patterns.");
    }

    @Test
    void testRemoveMatchingVarargs_NoPatternsSuppliedOnNonEmptyValues() {
        Collection<String> values = stringToList("x", "y");
        // var‑args overload with zero patterns
        StringCollectionUtil.removeMatching(values);
        assertEquals(Arrays.asList("x", "y"), new ArrayList<>(values), "When no patterns are supplied, nothing should be removed from the collection.");
    }

    /**
     * INVALID REGEX PATTERN **
     */
    @Test
    void testRemoveMatchingVarargs_InvalidRegex() {
        Collection<String> values = stringToList("test");
        String invalidPattern = "[unclosed";
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.removeMatching(values, invalidPattern), "A malformed regex pattern should cause a PatternSyntaxException during processing.");
    }

    /**
     * ALL MATCHING PATTERN **
     */
    @Test
    void testRemoveMatchingVarargs_AllMatchingPattern() {
        Collection<String> values = stringToList("one", "two", "three");
        StringCollectionUtil.removeMatching(values, ".*");
        assertTrue(values.isEmpty(), "The pattern \".*\" matches any string, therefore all elements must be removed.");
    }

    /**
     * DUPLICATE VALUES AND PATTERNS **
     */
    @Test
    void testRemoveMatchingVarargs_DuplicateValuesAndPatterns() {
        Collection<String> values = stringToList("dup", "dup", "unique");
        StringCollectionUtil.removeMatching(values, "dup", "dup");
        assertEquals(Collections.singletonList("unique"), new ArrayList<>(values), "All occurrences of \"dup\" should be removed even when duplicates appear in values and patterns.");
    }

    /**
     * NULL ELEMENTS INSIDE COLLECTIONS **
     */
    @Test
    void testRemoveMatchingVarargs_NullElementInValues() {
        Collection<String> values = new ArrayList<>(Arrays.asList(null, "valid"));
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, ".*"), "If the `values` collection contains a null element, matching attempts should raise a NullPointerException.");
    }

    @Test
    void testRemoveMatchingVarargs_NullPatternInsideArray() {
        Collection<String> values = stringToList("ok");
        String[] patterns = new String[] { null };
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "A null pattern inside the patterns array should cause a NullPointerException.");
    }

    /**
     * SPECIAL REGEX CHARACTERS (ESCAPING) **
     */
    @Test
    void testRemoveMatchingVarargs_EscapedSpecialCharacters() {
        Collection<String> values = stringToList("file.txt", "file1txt", "file.txt.backup");
        // The pattern "file\\.txt" should match only the literal "file.txt"
        StringCollectionUtil.removeMatching(values, "file\\.txt");
        assertEquals(Arrays.asList("file1txt", "file.txt.backup"), new ArrayList<>(values), "Only the literal \"file.txt\" should be removed; other similar strings must stay.");
    }

    @Test
    void testRemoveMatchingCollection_NullPatternsCollection() {
        Collection<String> values = stringToList("a", "b");
        Collection<String> patterns = null;
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Passing a null collection for `patterns` should throw NullPointerException.");
    }

    @Test
    void testRemoveMatchingCollection_NullElementInPatternsCollection() {
        Collection<String> values = stringToList("ok");
        Collection<String> patterns = new ArrayList<>(Arrays.asList(null));
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "A null pattern inside the patterns collection should cause a NullPointerException.");
    }
}