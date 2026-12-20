package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_removeMatching_2_Test {

    /**
     * Convenience method to create a mutable {@link List} from an array of strings.
     */
    private List<String> stringToList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    /**
     * Data for the "Basic functionality" group.
     */
    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Standard case: two patterns, each matches a distinct element
        Arguments.of(new String[] { "apple", "banana", "cherry", "date" }, new String[] { "a.*", ".*e" }, Arrays.asList("banana", "date"), "Standard case: two patterns, each matches a distinct element"), // Single pattern that matches every element
        Arguments.of(new String[] { "alpha", "beta", "gamma", "delta" }, new String[] { "[a-z]+" }, Collections.emptyList(), "Single pattern that matches every element"), // Pattern does not match any value
        Arguments.of(new String[] { "one", "two", "three" }, new String[] { "z.*" }, Arrays.asList("one", "two", "three"), "Pattern does not match any value"), // Duplicate values – both occurrences should be removed
        Arguments.of(new String[] { "repeat", "repeat", "unique" }, new String[] { "repeat" }, Arrays.asList("unique"), "Duplicate values are all removed"), // Case‑insensitive regex flag
        Arguments.of(new String[] { "case", "CASE", "cAsE" }, new String[] { "(?i)case" }, Collections.emptyList(), "Case‑insensitive pattern removes all variations"), // Duplicate patterns – removal should still happen only once per matching value
        Arguments.of(new String[] { "foo", "bar" }, new String[] { "f.*", "f.*" }, Arrays.asList("bar"), "Duplicate patterns do not cause double‑removal"), // Overlapping matches – all elements removed
        Arguments.of(new String[] { "abc", "abd", "a" }, new String[] { "a.*", "ab.*" }, Collections.emptyList(), "Overlapping patterns remove all matching elements"), // Empty string pattern matches only empty value
        Arguments.of(new String[] { "", "nonempty" }, new String[] { "" }, Arrays.asList("nonempty"), "Empty pattern matches only empty string"));
    }

    /**
     * Data for the "Empty inputs" group.
     */
    static Stream<Arguments> emptyInputsProvider() {
        return Stream.of(// Empty values, non‑empty patterns
        Arguments.of(new String[] {}, new String[] { "x.*" }, Collections.emptyList(), "Empty values collection stays empty"), // Non‑empty values, empty patterns
        Arguments.of(new String[] { "alpha", "beta" }, new String[] {}, Arrays.asList("alpha", "beta"), "No patterns means nothing is removed"), // Both collections empty
        Arguments.of(new String[] {}, new String[] {}, Collections.emptyList(), "Both collections empty – nothing to do"));
    }

    @Test
    void testRemoveMatchingWithNoPatternsCollection() {
        // GIVEN
        Collection<String> values = stringToList("A", "B");
        // empty
        Collection<String> patterns = new ArrayList<>();
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(2, values.size(), "Values should remain unchanged when no patterns are supplied");
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    void testRemoveMatchingWithMatchingPatternCollection() {
        // GIVEN
        Collection<String> values = stringToList("A", "B", "C");
        Collection<String> patterns = Arrays.asList("B");
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "C")));
        assertFalse(values.contains("B"));
    }

    @Test
    void testRemoveMatchingWithNoMatchingPatternCollection() {
        // GIVEN
        Collection<String> values = stringToList("A", "B");
        Collection<String> patterns = Arrays.asList("X", "Y");
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @Test
    void testRemoveMatchingMultiplePatternsCollection() {
        // GIVEN
        Collection<String> values = stringToList("A", "B", "C", "D");
        Collection<String> patterns = Arrays.asList("A", "C");
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("B", "D")));
        assertFalse(values.contains("A"));
        assertFalse(values.contains("C"));
    }

    @Test
    void testRemoveMatchingPatternMatchesMultipleValues() {
        // GIVEN
        Collection<String> values = stringToList("AB", "AC", "AD", "BA");
        // regex matches any string starting with 'A'
        Collection<String> patterns = Arrays.asList("A.*");
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(1, values.size());
        assertTrue(values.contains("BA"));
        assertFalse(values.contains("AB"));
        assertFalse(values.contains("AC"));
        assertFalse(values.contains("AD"));
    }

    @Test
    void testRemoveMatchingWithOverlappingPatterns() {
        // GIVEN
        Collection<String> values = stringToList("test1", "test2", "example");
        // Two patterns that both match "test1" and "test2"
        Collection<String> patterns = Arrays.asList("test.*", ".*1");
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        // Both "test1" and "test2" should be removed (only "example" remains)
        assertEquals(1, values.size());
        assertTrue(values.contains("example"));
        assertFalse(values.contains("test1"));
        assertFalse(values.contains("test2"));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String[] valuesArray, String[] patternsArray, List<String> expectedRemaining, String description) {
        // GIVEN
        Collection<String> values = stringToList(valuesArray);
        Collection<String> patterns = Arrays.asList(patternsArray);
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(expectedRemaining.size(), values.size(), "Unexpected number of elements after removal: " + description);
        assertTrue(values.containsAll(expectedRemaining), "Remaining collection does not match expectation: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptyInputsProvider")
    void testEmptyInputs(String[] valuesArray, String[] patternsArray, List<String> expectedRemaining, String description) {
        // GIVEN
        Collection<String> values = stringToList(valuesArray);
        Collection<String> patterns = Arrays.asList(patternsArray);
        // WHEN
        StringCollectionUtil.removeMatching(values, patterns);
        // THEN
        assertEquals(expectedRemaining.size(), values.size(), "Unexpected size for empty‑input scenario: " + description);
        assertTrue(values.containsAll(expectedRemaining), "Remaining collection mismatch for empty‑input scenario: " + description);
    }

    @Test
    void testRemoveMatching_NullValuesCollection() {
        Collection<String> values = null;
        Collection<String> patterns = Arrays.asList("a.*");
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Method should throw NPE when values collection is null");
    }

    @Test
    void testRemoveMatching_NullPatternsCollection() {
        Collection<String> values = stringToList("one", "two");
        Collection<String> patterns = null;
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Method should throw NPE when patterns collection is null");
    }

    @Test
    void testRemoveMatching_NullElementInValues() {
        // values contains a null element; matcher(null) will NPE
        List<String> values = new ArrayList<>(Arrays.asList("one", null, "two"));
        Collection<String> patterns = Arrays.asList(".*");
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Method should throw NPE when a null element is present in values");
    }

    @Test
    void testRemoveMatching_NullElementInPatterns() {
        // patterns contains a null element; Pattern.compile(null) throws NPE
        Collection<String> values = stringToList("one", "two");
        List<String> patterns = new ArrayList<>(Arrays.asList(".*", null));
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Method should throw NPE when a null element is present in patterns");
    }

    @Test
    void testRemoveMatching_InvalidRegexPattern() {
        Collection<String> values = stringToList("test");
        // malformed regex
        Collection<String> patterns = Arrays.asList("[unclosed");
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Method should propagate PatternSyntaxException for invalid regex");
    }

    @Test
    void testRemoveMatching_UnmodifiableValuesCollection() {
        List<String> mutable = stringToList("a", "b");
        Collection<String> values = Collections.unmodifiableList(mutable);
        Collection<String> patterns = Arrays.asList("a");
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.removeMatching(values, patterns), "Calling removeMatching on an unmodifiable collection should throw UOE");
    }
}