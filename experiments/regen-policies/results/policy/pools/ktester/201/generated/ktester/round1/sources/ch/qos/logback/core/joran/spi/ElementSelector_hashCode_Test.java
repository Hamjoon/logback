package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementSelector_hashCode_Test {

    /* --------------------------------------------------------------------- *
     *  Helper that injects a list of element strings (including null) into   *
     *  the internal storage of an ElementSelector via reflection.           *
     * --------------------------------------------------------------------- */
    private static ElementSelector createSelector(List<String> elements) {
        // empty selector
        ElementSelector selector = new ElementSelector();
        try {
            // ElementPath (the superclass) holds the mutable List<String>
            Class<?> clazz = selector.getClass().getSuperclass();
            Field listField = null;
            // locate the first field that is assignable from List
            for (Field f : clazz.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    listField = f;
                    break;
                }
            }
            // fallback to the concrete class if not found in the superclass
            if (listField == null) {
                for (Field f : selector.getClass().getDeclaredFields()) {
                    if (List.class.isAssignableFrom(f.getType())) {
                        listField = f;
                        break;
                    }
                }
            }
            if (listField == null) {
                throw new IllegalStateException("Unable to locate internal list field");
            }
            listField.setAccessible(true);
            // assign a mutable copy of the supplied elements
            listField.set(selector, new ArrayList<>(elements));
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject elements via reflection", e);
        }
        return selector;
    }

    /**
     * Provides all (elements, expectedHash) pairs where the expected value is an int.
     */
    private static Stream<Arguments> intHashCodeProvider() {
        return Stream.of(// Empty selector
        Arguments.of(List.of(), 0), // Single element – case‑insensitivity
        Arguments.of(List.of("Test"), 3556498), Arguments.of(List.of("TeSt"), 3556498), // Multiple elements – order independence (xor is commutative)
        Arguments.of(List.of("a", "b"), 3), Arguments.of(List.of("b", "a"), 3), Arguments.of(List.of("A", "b"), 3), // Multiple distinct elements – combined hash
        Arguments.of(List.of("abc", "def"), 64927), Arguments.of(List.of("ABC", "DEF"), 64927), // Duplicate elements – XOR cancellation
        Arguments.of(List.of("a", "a"), 0), Arguments.of(List.of("A", "a"), 0), // Empty string handling
        Arguments.of(List.of("", "a"), 97), Arguments.of(List.of("", ""), 0), // Three‑element selector – order independence
        Arguments.of(List.of("a", "b", "c"), 96), Arguments.of(List.of("A", "B", "C"), 96), // Special characters
        Arguments.of(List.of("@", "#"), 99), // Unicode handling – case conversion
        Arguments.of(List.of("Ä"), 228), Arguments.of(List.of("Ä", "a"), 133), // Long string element
        Arguments.of(List.of("java"), 3254818), Arguments.of(List.of("JaVa"), 3254818), // Four‑element selector – order independence
        Arguments.of(List.of("a", "b", "c", "d"), 4), Arguments.of(List.of("d", "c", "b", "a"), 4));
    }

    /**
     * Provides element lists that contain {@code null} and therefore must cause NPE.
     */
    private static Stream<Arguments> nullElementProvider() {
        return Stream.of(Arguments.of(List.of((String) null)), Arguments.of(List.of("a", null, "b")));
    }

    /**
     * Verify that an empty selector returns a hash code of {@code 0}.
     * The implementation starts with {@code hc = 0} and never modifies it
     * when the selector has no elements.
     */
    @Test
    void hashCode_ofEmptySelector_isZero() {
        ElementSelector selector = new ElementSelector();
        assertEquals(0, selector.hashCode(), "hashCode of an empty ElementSelector should be 0");
    }

    /**
     * The hash code is defined as the XOR of the lower‑cased element strings'
     * hash codes. Consequently, selectors that differ only by the case of their
     * elements must produce identical hash codes.
     */
    @Test
    void hashCode_isCaseInsensitive() {
        ElementSelector lowerCase = new ElementSelector("a/B/c");
        ElementSelector mixedCase = new ElementSelector("A/b/C");
        assertEquals(lowerCase.hashCode(), mixedCase.hashCode(), "hashCode should be case‑insensitive");
    }

    /**
     * Different element values must (almost certainly) lead to different hash
     * codes. This test uses two selectors that differ in the last element.
     */
    @Test
    void hashCode_differsForDifferentElements() {
        ElementSelector selector1 = new ElementSelector("a/b/c");
        ElementSelector selector2 = new ElementSelector("a/b/d");
        assertNotEquals(selector1.hashCode(), selector2.hashCode(), "Selectors with different elements should have different hash codes");
    }

    /**
     * The hash code must be stable – repeated invocations on the same instance
     * should return the same value.
     */
    @Test
    void hashCode_isStableAcrossCalls() {
        ElementSelector selector = new ElementSelector("x/Y/z");
        int first = selector.hashCode();
        int second = selector.hashCode();
        int third = selector.hashCode();
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(second, third, "hashCode should be consistent across calls");
    }

    /**
     * Verify the actual XOR calculation against a manually computed value.
     * This protects against accidental changes to the algorithm.
     */
    @Test
    void hashCode_manualVerification() {
        // selector built from three elements
        ElementSelector selector = new ElementSelector("One/Two/Three");
        // manual computation using lower‑cased strings
        int expected = "one".hashCode() ^ "two".hashCode() ^ "three".hashCode();
        assertEquals(expected, selector.hashCode(), "hashCode should equal XOR of lower‑cased element hash codes");
    }

    /**
     * Parameterised test for all cases where the expected result is an {@code int}.
     * The data source mirrors the JSON specification (excluding the null‑element
     * cases which are exercised separately).
     */
    @ParameterizedTest(name = "[{index}] elements={0} => expectedHash={1}")
    @MethodSource("intHashCodeProvider")
    void hashCode_computedCorrectly(List<String> elements, int expectedHash) {
        ElementSelector selector = createSelector(elements);
        assertEquals(expectedHash, selector.hashCode(), () -> "Unexpected hash for elements " + elements);
    }

    /**
     * Parameterised test that verifies a {@link NullPointerException} is thrown
     * when the internal element list contains {@code null}.
     */
    @ParameterizedTest(name = "[{index}] elements={0} => expect NPE")
    @MethodSource("nullElementProvider")
    void hashCode_nullElement_throwsNPE(List<String> elements) {
        ElementSelector selector = createSelector(elements);
        assertThrows(NullPointerException.class, selector::hashCode, () -> "hashCode should throw NPE for elements " + elements);
    }
}
