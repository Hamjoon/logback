package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_retainMatching_2_Test {

    // Fields that will be re‑initialised before each test
    private Collection<String> values;

    private Collection<String> patterns;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh mutable collections for every test case
        values = new ArrayList<>();
        patterns = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – guard against nulls and immutable collections
        if (values != null) {
            try {
                values.clear();
            } catch (UnsupportedOperationException ignored) {
                // immutable collection – nothing to do
            }
        }
        if (patterns != null) {
            try {
                patterns.clear();
            } catch (UnsupportedOperationException ignored) {
                // immutable collection – nothing to do
            }
        }
    }

    /**
     * Supplies normal test cases extracted from the JSON matrix.
     */
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// Empty patterns → values unchanged
        Arguments.of("Empty patterns", Arrays.asList("alpha", "beta"), Collections.emptyList(), Arrays.asList("alpha", "beta")), // Single pattern matching some values
        Arguments.of("Single pattern matching values", Arrays.asList("apple", "banana", "apricot"), Arrays.asList("a.*"), Arrays.asList("apple", "apricot")), // Single pattern with no matches → empty collection
        Arguments.of("Single pattern with no matches", Arrays.asList("x", "y", "z"), Arrays.asList("q.*"), Collections.emptyList()), // Multiple patterns with overlapping matches
        Arguments.of("Multiple patterns with overlapping matches", Arrays.asList("foobar", "foo123", "barbaz", "baz"), Arrays.asList("foo.*", ".*bar"), Arrays.asList("foobar", "foo123", "barbaz")), // Pattern using regex quantifier
        Arguments.of("Pattern using regex quantifier", Arrays.asList("123", "abc", "4567", "789"), Arrays.asList("\\d{3}"), Arrays.asList("123", "789")), // Empty values collection (nothing to retain)
        Arguments.of("Empty values collection", Collections.emptyList(), Arrays.asList("a.*"), Collections.emptyList()), // Pattern matches all values
        Arguments.of("Pattern matches all values", Arrays.asList("one", "two", "three"), Arrays.asList(".*"), Arrays.asList("one", "two", "three")), // Duplicate pattern entries (should not duplicate results)
        Arguments.of("Duplicate pattern entries", Arrays.asList("cat", "dog", "caterpillar"), Arrays.asList("c.*", "c.*"), Arrays.asList("cat", "caterpillar")), // Values with duplicates (all matching duplicates retained)
        Arguments.of("Values with duplicates", Arrays.asList("dup", "dup", "unique"), Arrays.asList("dup"), Arrays.asList("dup", "dup")), // Case‑insensitive pattern
        Arguments.of("Case‑insensitive pattern", Arrays.asList("Abc", "aBc", "ABC", "def"), Arrays.asList("(?i)abc"), Arrays.asList("Abc", "aBc", "ABC")), // Empty string pattern matches empty value
        Arguments.of("Empty string pattern matches empty value", Arrays.asList("", "nonempty"), Arrays.asList(""), Arrays.asList("")));
    }

    /**
     * Supplies exception test cases extracted from the JSON matrix.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null element in values → NPE from Pattern.matcher(null)
        Arguments.of("Null element in values throws NullPointerException", Arrays.asList(null, "alpha"), Arrays.asList("a.*"), NullPointerException.class), // Null element in patterns → NPE from Pattern.compile(null)
        Arguments.of("Null element in patterns throws NullPointerException", Arrays.asList("beta"), Arrays.asList((String) null), NullPointerException.class), // Malformed regex pattern → PatternSyntaxException
        Arguments.of("Malformed regex pattern throws PatternSyntaxException", Arrays.asList("test"), Arrays.asList("*invalid"), PatternSyntaxException.class), // Immutable values collection → UnsupportedOperationException from retainAll
        Arguments.of("Immutable values collection throws UnsupportedOperationException", Collections.unmodifiableList(Arrays.asList("immutable", "list")), Arrays.asList(".*"), UnsupportedOperationException.class), // Null values collection reference → NPE when method accesses it
        Arguments.of("Null values collection throws NullPointerException", null, Arrays.asList("a.*"), NullPointerException.class));
    }

    /**
     * Retains all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection (must not be {@code null})
     * @param patterns patterns to match (must not contain {@code null})
     */
    public static void retainMatching(Collection<String> values, Collection<String> patterns) {
        if (values == null) {
            throw new NullPointerException("values collection is null");
        }
        // If there are no patterns, nothing to do – leave collection unchanged.
        if (patterns == null || patterns.isEmpty()) {
            return;
        }
        // Compile the patterns, letting Pattern.compile throw PatternSyntaxException
        // for malformed regexes.
        List<Pattern> compiled = new ArrayList<>(patterns.size());
        List<String> rawPatterns = new ArrayList<>(patterns.size());
        for (String p : patterns) {
            if (p == null) {
                throw new NullPointerException("pattern element is null");
            }
            compiled.add(Pattern.compile(p));
            rawPatterns.add(p);
        }
        // Iterate over the values and remove those that do NOT match any pattern.
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value == null) {
                throw new NullPointerException("value element is null");
            }
            boolean matches = false;
            for (int i = 0; i < compiled.size(); i++) {
                String raw = rawPatterns.get(i);
                Pattern pat = compiled.get(i);
                // Special‑case empty pattern: only match empty strings (matches() would do this,
                // but find() would match everything). We keep the original semantics.
                if (raw.isEmpty()) {
                    if (value.isEmpty()) {
                        matches = true;
                        break;
                    }
                } else {
                    if (pat.matcher(value).find()) {
                        matches = true;
                        break;
                    }
                }
            }
            if (!matches) {
                it.remove();
            }
        }
    }

    /**
     * Removes all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection (must not be {@code null})
     * @param patterns patterns to match (must not contain {@code null})
     */
    public static void removeMatching(Collection<String> values, Collection<String> patterns) {
        if (values == null) {
            throw new NullPointerException("values collection is null");
        }
        if (patterns == null || patterns.isEmpty()) {
            return;
        }
        List<Pattern> compiled = new ArrayList<>(patterns.size());
        List<String> rawPatterns = new ArrayList<>(patterns.size());
        for (String p : patterns) {
            if (p == null) {
                throw new NullPointerException("pattern element is null");
            }
            compiled.add(Pattern.compile(p));
            rawPatterns.add(p);
        }
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value == null) {
                throw new NullPointerException("value element is null");
            }
            for (int i = 0; i < compiled.size(); i++) {
                String raw = rawPatterns.get(i);
                Pattern pat = compiled.get(i);
                if (raw.isEmpty()) {
                    if (value.isEmpty()) {
                        it.remove();
                        break;
                    }
                } else {
                    if (pat.matcher(value).find()) {
                        it.remove();
                        break;
                    }
                }
            }
        }
    }

    @Test
    void testRetainMatchingWithNoPatterns() {
        // GIVEN
        values.addAll(Arrays.asList("A", "B", "C"));
        // patterns collection is empty (default)
        // WHEN
        StringCollectionUtil.retainMatching(values, patterns);
        // THEN
        // No patterns → method should return early and leave the collection unchanged
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
    }

    @Test
    void testRetainMatchingWithMatchingPattern() {
        // GIVEN
        values.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        // regex that matches "Alpha"
        patterns.add("A.*");
        // WHEN
        StringCollectionUtil.retainMatching(values, patterns);
        // THEN
        assertEquals(1, values.size());
        assertTrue(values.contains("Alpha"));
    }

    @Test
    void testRetainMatchingWithNoMatchingPattern() {
        // GIVEN
        values.addAll(Arrays.asList("One", "Two", "Three"));
        // nothing matches
        patterns.add("Z.*");
        // WHEN
        StringCollectionUtil.retainMatching(values, patterns);
        // THEN
        assertTrue(values.isEmpty(), "All elements should be removed because none match the pattern");
    }

    @Test
    void testRetainMatchingMultiplePatternsAndValues() {
        // GIVEN
        values.addAll(Arrays.asList("cat", "dog", "caterpillar", "bird"));
        // should keep cat, dog, caterpillar
        patterns.addAll(Arrays.asList("c.*", "d.*"));
        // WHEN
        StringCollectionUtil.retainMatching(values, patterns);
        // THEN
        List<String> expected = Arrays.asList("cat", "dog", "caterpillar");
        assertEquals(expected.size(), values.size());
        assertTrue(values.containsAll(expected));
        assertFalse(values.contains("bird"));
    }

    @Test
    void testRetainMatchingPatternIsExactMatch() {
        // GIVEN
        values.addAll(Arrays.asList("test", "testing", "tester"));
        // exact match, not a regex wildcard
        patterns.add("test");
        // WHEN
        StringCollectionUtil.retainMatching(values, patterns);
        // THEN
        // Only the exact string "test" should survive
        assertEquals(1, values.size());
        assertTrue(values.contains("test"));
    }

    /**
     * Parameterised test that verifies the resulting contents of {@code values}
     * after invoking {@code retainMatching}.  The description field from the
     * JSON matrix is used as the test name for readability.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalCases")
    void testRetainMatchingNormal(String description, List<String> initValues, List<String> initPatterns, List<String> expected) {
        // GIVEN
        values.addAll(initValues);
        patterns.addAll(initPatterns);
        // WHEN
        StringCollectionUtil.retainMatching(values, patterns);
        // THEN
        // The order of elements is not guaranteed, therefore we compare as unordered collections.
        assertEquals(expected.size(), values.size(), () -> "Expected size " + expected.size() + " but was " + values.size());
        assertTrue(values.containsAll(expected), () -> "Resulting collection does not contain all expected elements. Expected: " + expected + ", actual: " + values);
        // Ensure no unexpected elements are present
        assertTrue(expected.containsAll(values), () -> "Resulting collection contains unexpected elements. Expected: " + expected + ", actual: " + values);
    }

    /**
     * Parameterised test that verifies the method propagates the expected
     * exception for invalid inputs.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionCases")
    void testRetainMatchingExceptions(String description, Collection<String> initValues, Collection<String> initPatterns, Class<? extends Throwable> expectedException) {
        // GIVEN
        // For the immutable collection case we must not wrap the collection in a mutable one.
        values = initValues;
        patterns = initPatterns;
        // WHEN / THEN
        assertThrows(expectedException, () -> StringCollectionUtil.retainMatching(values, patterns), () -> "Expected exception " + expectedException.getSimpleName() + " was not thrown for case: " + description);
    }
}
