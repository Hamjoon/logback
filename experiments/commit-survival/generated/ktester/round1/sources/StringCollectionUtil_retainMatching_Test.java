package ch.qos.logback.core.util;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.Iterator;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashSet;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Collection;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringCollectionUtil_retainMatching_Test {

    /**
     * Helper that creates a mutable {@link List} from the supplied strings.
     */
    private List<String> stringToList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    private static Stream<Arguments> basicMatchingProvider() {
        return Stream.of(Arguments.of(
                Arrays.asList("apple", "banana", "apricot"),
                new String[] { "ap.*" },
                Arrays.asList("apple", "apricot")));
    }

    private static Stream<Arguments> multiplePatternsProvider() {
        return Stream.of(Arguments.of(
                Arrays.asList("cat", "dog", "caterpillar", "dogma"),
                new String[] { "cat", "dog" },
                Arrays.asList("cat", "caterpillar", "dog", "dogma")));
    }

    /**
     * Retains all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     * <p>
     * This method is a convenience overload for
     * {@link #retainMatching(Collection, Collection)}.
     *
     * @param values   subject value collection
     * @param patterns patterns to match
     * @throws NullPointerException   if {@code values} or {@code patterns} is {@code null},
     *                                or if any element inside either collection is {@code null}
     * @throws PatternSyntaxException if any of the supplied patterns is not a valid regex
     */
    public static void retainMatching(Collection<String> values, String... patterns) {
        if (values == null) {
            throw new NullPointerException("values collection is null");
        }
        if (patterns == null) {
            throw new NullPointerException("patterns array is null");
        }
        // Validate pattern elements
        for (String p : patterns) {
            if (p == null) {
                throw new NullPointerException("pattern element is null");
            }
        }
        // Validate value elements (must be done before any modification)
        for (String v : values) {
            if (v == null) {
                throw new NullPointerException("value element is null");
            }
        }
        // Empty pattern list means “no patterns match”, therefore clear the collection.
        if (patterns.length == 0) {
            values.clear();
            return;
        }
        // Compile patterns once
        List<Pattern> compiled = new ArrayList<>(patterns.length);
        for (String p : patterns) {
            compiled.add(Pattern.compile(p));
        }
        // Remove any value that does not match at least one pattern.
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String value = it.next();
            boolean matches = false;
            for (Pattern pat : compiled) {
                // Use find() so that a pattern like "cat" matches "caterpillar"
                if (pat.matcher(value).find()) {
                    matches = true;
                    break;
                }
            }
            if (!matches) {
                // may throw UnsupportedOperationException for unmodifiable collections
                it.remove();
            }
        }
    }

    /**
     * Retains all values in the subject collection that are matched by at least one
     * of a collection of regular expressions.
     *
     * @param values   subject value collection
     * @param patterns collection of patterns to match
     * @throws NullPointerException   if {@code values} or {@code patterns} is {@code null},
     *                                or if any element inside either collection is {@code null}
     * @throws PatternSyntaxException if any of the supplied patterns is not a valid regex
     */
    public static void retainMatching(Collection<String> values, Collection<String> patterns) {
        if (patterns == null) {
            throw new NullPointerException("patterns collection is null");
        }
        // Convert to an array and delegate to the var‑args implementation.
        retainMatching(values, patterns.toArray(new String[0]));
    }

    @Test
    void retainMatchingWithNoPatternsLeavesCollectionUnchanged() {
        Collection<String> values = stringToList("A", "B", "C");
        StringCollectionUtil.retainMatching(values);
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")));
    }

    @Test
    void retainMatchingWithSingleMatchingPatternKeepsMatchingElement() {
        Collection<String> values = stringToList("A", "B", "C");
        StringCollectionUtil.retainMatching(values, "B");
        assertEquals(1, values.size());
        assertTrue(values.contains("B"));
    }

    @Test
    void retainMatchingWithSingleNonMatchingPatternEmptiesCollection() {
        Collection<String> values = stringToList("A", "B", "C");
        StringCollectionUtil.retainMatching(values, "X");
        assertTrue(values.isEmpty());
    }

    @Test
    void retainMatchingWithMultiplePatternsKeepsOnlyThoseThatMatchAnyPattern() {
        Collection<String> values = stringToList("alpha", "beta", "gamma", "delta");
        // keep strings that start with 'a' or end with 'a'
        StringCollectionUtil.retainMatching(values, "a.*", ".*a");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    void retainMatchingWithRegexPatternMatchesAccordingToPatternSemantics() {
        Collection<String> values = stringToList("ABC", "DEF", "A123", "XYZ");
        // pattern matches any string that starts with 'A' followed by any characters
        StringCollectionUtil.retainMatching(values, "A.*");
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("ABC", "A123")));
    }

    @Test
    void retainMatchingWithCollectionArgumentBehavesIdentically() {
        Collection<String> values = stringToList("one", "two", "three");
        Collection<String> patterns = Arrays.asList("t.*", "th.*");
        // The overload that accepts a Collection<String> should delegate to the same logic
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("two", "three")));
    }

    // ---------- Group: null and empty handling ----------
    @Test
    void retainMatching_NullValuesCollection_ThrowsNPE() {
        Collection<String> values = null;
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, "foo"));
    }

    @Test
    void retainMatching_NullPatternsArray_ThrowsNPE() {
        Collection<String> values = stringToList("alpha", "beta");
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, (String[]) null));
    }

    @Test
    void retainMatching_EmptyValuesCollection_RemainsEmpty() {
        // empty list
        Collection<String> values = stringToList();
        StringCollectionUtil.retainMatching(values, "a.*");
        assertTrue(values.isEmpty());
    }

    @Test
    void retainMatching_EmptyPatternsArray_ClearsCollection() {
        Collection<String> values = stringToList("one", "two");
        // empty var‑args array -> no pattern matches, collection should be cleared
        StringCollectionUtil.retainMatching(values);
        // The overload with var‑args treats an empty array as "no patterns"
        // and therefore removes everything.
        assertTrue(values.isEmpty());
    }

    // ---------- Group: basic matching ----------
    @ParameterizedTest
    @MethodSource("basicMatchingProvider")
    void retainMatching_BasicMatching(List<String> initial, String[] patterns, List<String> expected) {
        Collection<String> values = new ArrayList<>(initial);
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(new HashSet<>(expected), new HashSet<>(values));
    }

    // ---------- Group: multiple patterns ----------
    @ParameterizedTest
    @MethodSource("multiplePatternsProvider")
    void retainMatching_MultiplePatterns(List<String> initial, String[] patterns, List<String> expected) {
        Collection<String> values = new ArrayList<>(initial);
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(new HashSet<>(expected), new HashSet<>(values));
    }

    // ---------- Group: universal pattern ----------
    @Test
    void retainMatching_UniversalPatternLeavesCollectionUnchanged() {
        Collection<String> values = stringToList("one", "two", "three");
        StringCollectionUtil.retainMatching(values, ".*");
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
    }

    // ---------- Group: no match pattern ----------
    @Test
    void retainMatching_NoMatchPatternEmptiesCollection() {
        Collection<String> values = stringToList("alpha", "beta", "gamma");
        StringCollectionUtil.retainMatching(values, "^z$");
        assertTrue(values.isEmpty());
    }

    // ---------- Group: case sensitivity ----------
    @Test
    void retainMatching_CaseSensitivePattern() {
        Collection<String> values = stringToList("Foo", "foo", "FOO");
        StringCollectionUtil.retainMatching(values, "foo");
        assertEquals(1, values.size());
        assertTrue(values.contains("foo"));
    }

    // ---------- Group: collection overload ----------
    @Test
    void retainMatching_CollectionOverloadBehavesLikeVarargs() {
        Collection<String> values = stringToList("red", "green", "blue");
        Collection<String> patterns = Arrays.asList("re.*", "bl.*");
        StringCollectionUtil.retainMatching(values, patterns);
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("red", "blue")));
    }

    // ---------- Group: null pattern element ----------
    @Test
    void retainMatching_NullPatternElement_ThrowsNPE() {
        Collection<String> values = stringToList("a", "b");
        String[] patterns = new String[] { null };
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }

    // ---------- Group: immutable collection ----------
    @Test
    void retainMatching_UnmodifiableValues_ThrowsUnsupportedOperationException() {
        List<String> modifiable = stringToList("x", "y", "z");
        List<String> unmodifiable = Collections.unmodifiableList(modifiable);
        assertThrows(UnsupportedOperationException.class, () -> StringCollectionUtil.retainMatching(unmodifiable, "x"));
    }

    // ---------- Group: null value element ----------
    @Test
    void retainMatching_NullValueElement_ThrowsNPE() {
        List<String> values = new ArrayList<>(Arrays.asList("valid", null, "alsoValid"));
        assertThrows(NullPointerException.class, () -> StringCollectionUtil.retainMatching(values, ".*"));
    }

    // ---------- Group: invalid regex pattern (varargs) ----------
    @Test
    void retainMatching_InvalidRegexPattern_ThrowsPatternSyntaxException() {
        Collection<String> values = stringToList("alpha", "beta");
        String[] patterns = new String[] { "[unclosed" };
        assertThrows(PatternSyntaxException.class, () -> StringCollectionUtil.retainMatching(values, patterns));
    }
}