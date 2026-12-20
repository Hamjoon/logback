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
class StringCollectionUtil_removeMatching_Test {

    /**
     * Creates a mutable {@link List} from the supplied strings.
     */
    private List<String> stringToList(String... values) {
        List<String> result = new ArrayList<>(values.length);
        result.addAll(Arrays.asList(values));
        return result;
    }

    /**
     * Supplies normal‑behaviour test data. Each entry contains:
     * <ul>
     *   <li>initial values collection</li>
     *   <li>patterns array (var‑args)</li>
     *   <li>expected collection content after removal</li>
     * </ul>
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(// All strings starting with 'a' should be removed.
        Arguments.of(Arrays.asList("apple", "banana", "apricot", "cherry"), new String[] { "^a.*" }, Arrays.asList("banana", "cherry")), // Multiple patterns: regex + literal
        Arguments.of(Arrays.asList("test1", "test2", "demo", "sample"), new String[] { "test\\d", "sample" }, Collections.singletonList("demo")), // Pattern that matches everything clears the collection.
        Arguments.of(Arrays.asList("one", "two", "three"), new String[] { ".*" }, Collections.emptyList()), // Empty pattern array – collection unchanged.
        Arguments.of(Arrays.asList("alpha", "beta", "gamma"), new String[] {}, Arrays.asList("alpha", "beta", "gamma")), // Two distinct patterns each matching one element.
        Arguments.of(Arrays.asList("cat", "dog", "mouse"), new String[] { "c.t", "d.g" }, Collections.singletonList("mouse")), // Duplicate patterns – should not cause errors.
        Arguments.of(Arrays.asList("cat", "cater", "dog"), new String[] { "cat.*", "cat.*" }, Collections.singletonList("dog")), // Duplicate values – all occurrences removed.
        Arguments.of(Arrays.asList("dup", "dup", "unique"), new String[] { "dup" }, Collections.singletonList("unique")), // Case‑sensitive regex – no removal.
        Arguments.of(Arrays.asList("Apple", "apricot", "Banana"), new String[] { "A.*" }, Arrays.asList("Apple", "apricot", "Banana")), // Empty string pattern – matches only empty strings.
        Arguments.of(Arrays.asList("", "nonempty", ""), new String[] { "" }, Collections.singletonList("nonempty")), // Overlapping patterns – removal should be idempotent.
        Arguments.of(Arrays.asList("apple", "ape", "banana"), new String[] { "a.*", ".*e" }, Collections.singletonList("banana")), // Empty values collection – remains empty.
        Arguments.of(Collections.emptyList(), new String[] { ".*" }, Collections.emptyList()));
    }

    @Test
    void removeMatching_WithNoPatterns_ShouldLeaveCollectionUnchanged() {
        // given
        Collection<String> values = stringToList("alpha", "beta");
        // when
        StringCollectionUtil.removeMatching(values);
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("alpha", "beta")));
    }

    @Test
    void removeMatching_WithExactMatchingPattern_ShouldRemoveMatchingElements() {
        // given
        Collection<String> values = stringToList("A", "B", "C");
        // when
        StringCollectionUtil.removeMatching(values, "B");
        // then
        assertEquals(2, values.size());
        assertFalse(values.contains("B"));
        assertTrue(values.containsAll(Arrays.asList("A", "C")));
    }

    @Test
    void removeMatching_WithNonMatchingPattern_ShouldLeaveCollectionUnchanged() {
        // given
        Collection<String> values = stringToList("X", "Y");
        // when
        StringCollectionUtil.removeMatching(values, "Z");
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("X", "Y")));
    }

    @Test
    void removeMatching_WithMultiplePatterns_ShouldRemoveAllMatches() {
        // given
        Collection<String> values = stringToList("one", "two", "three", "four");
        // when
        StringCollectionUtil.removeMatching(values, "one", "four", "nonexistent");
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("two", "three")));
        assertFalse(values.contains("one"));
        assertFalse(values.contains("four"));
    }

    @Test
    void removeMatching_WithRegexPattern_ShouldTreatPatternAsRegex() {
        // given
        Collection<String> values = stringToList("apple", "apricot", "banana", "application");
        // when
        // pattern "app.*" matches any string that starts with "app"
        StringCollectionUtil.removeMatching(values, "app.*");
        // then
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("banana", "apricot")));
        assertFalse(values.contains("apple"));
        assertFalse(values.contains("application"));
    }

    @Test
    void removeMatching_WithEmptyValuesCollection_ShouldRemainEmpty() {
        // given
        Collection<String> values = new ArrayList<>();
        // when
        StringCollectionUtil.removeMatching(values, "anything");
        // then
        assertTrue(values.isEmpty());
    }

    @Test
    void removeMatching_NullValuesCollection_ShouldThrowNullPointerException() {
        // given
        Collection<String> values = null;
        // when / then
        assertThrows(NullPointerException.class, () -> {
            StringCollectionUtil.removeMatching(values, "A");
        });
    }

    @Test
    void removeMatching_NullPatternArray_ShouldTreatAsNoPatterns() {
        // given
        Collection<String> values = stringToList("A", "B");
        // when
        // Passing a null var‑args array is equivalent to calling the overload with no patterns.
        StringCollectionUtil.removeMatching(values, (String[]) null);
        // then
        // The collection must stay unchanged.
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B")));
    }

    @ParameterizedTest(name = "[{index}] removeMatching normal behaviour")
    @MethodSource("normalBehaviourProvider")
    void removeMatching_NormalBehaviour(List<String> initialValues, String[] patterns, List<String> expected) {
        // given – make a mutable copy because the utility mutates the collection
        Collection<String> values = new ArrayList<>(initialValues);
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(expected.size(), values.size(), () -> "Expected size " + expected.size() + " but was " + values.size());
        assertTrue(values.containsAll(expected), () -> "Expected collection to contain " + expected + " but was " + values);
    }

    @Test
    void removeMatching_NullPatternElement_ShouldThrowNullPointerException() {
        // given
        Collection<String> values = stringToList("alpha", "beta");
        String[] patterns = new String[] { null, "a.*" };
        // when / then
        assertThrows(NullPointerException.class, () -> {
            StringCollectionUtil.removeMatching(values, patterns);
        });
    }

    @Test
    void removeMatching_ValueElementIsNull_ShouldThrowNullPointerException() {
        // given
        Collection<String> values = new ArrayList<>();
        values.add("good");
        values.add(null);
        values.add("bad");
        String[] patterns = new String[] { ".*" };
        // when / then
        assertThrows(NullPointerException.class, () -> {
            StringCollectionUtil.removeMatching(values, patterns);
        });
    }

    @Test
    void removeMatching_UnmodifiableCollection_ShouldThrowUnsupportedOperationException() {
        // given
        List<String> modifiable = Arrays.asList("x", "y", "z");
        Collection<String> values = Collections.unmodifiableList(modifiable);
        String[] patterns = new String[] { "y" };
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> {
            StringCollectionUtil.removeMatching(values, patterns);
        });
    }

    @Test
    void removeMatching_InvalidRegexPattern_ShouldThrowPatternSyntaxException() {
        // given
        Collection<String> values = stringToList("alpha", "beta", "gamma");
        String[] patterns = new String[] { "[unclosed" };
        // when / then
        assertThrows(PatternSyntaxException.class, () -> {
            StringCollectionUtil.removeMatching(values, patterns);
        });
    }

    @Test
    void removeMatching_NonStringElementInValues_ShouldThrowClassCastException() {
        // given
        List<Object> rawList = new ArrayList<>();
        rawList.add("good");
        // non‑String element
        rawList.add(123);
        rawList.add("bad");
        @SuppressWarnings("unchecked")
        Collection<String> values = (Collection<String>) (Collection<?>) rawList;
        String[] patterns = new String[] { ".*" };
        // when / then
        assertThrows(ClassCastException.class, () -> {
            StringCollectionUtil.removeMatching(values, patterns);
        });
    }

    @Test
    void removeMatching_NullPatternsCollection_CollectionOverload_ShouldThrowNullPointerException() {
        // given
        Collection<String> values = stringToList("one", "two");
        Collection<String> patterns = null;
        // when / then
        assertThrows(NullPointerException.class, () -> {
            // Directly invoke the collection‑based overload via reflection because it is not
            // visible in the source snippet but exists in the compiled class.
            // Using reflection keeps the test independent of the actual method signature.
            try {
                java.lang.reflect.Method m = StringCollectionUtil.class.getDeclaredMethod("removeMatching", Collection.class, Collection.class);
                m.setAccessible(true);
                m.invoke(null, values, patterns);
            } catch (ReflectiveOperationException e) {
                // Unwrap the cause to re‑throw the expected exception type.
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                } else {
                    throw new AssertionError("Unexpected reflection exception", e);
                }
            }
        });
    }

    @Test
    void removeMatching_VarArgsForwardsToCollectionOverload() {
        // given
        Collection<String> values = stringToList("foo", "bar", "baz");
        String[] patterns = new String[] { "b.*" };
        // when
        StringCollectionUtil.removeMatching(values, patterns);
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains("foo"));
    }
}