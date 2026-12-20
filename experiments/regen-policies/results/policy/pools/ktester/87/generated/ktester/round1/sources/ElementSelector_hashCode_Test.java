package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementSelector_hashCode_Test {

    /**
     * Helper that reproduces the hashCode algorithm used by {@link ElementSelector}.
     */
    private static int expectedHashCode(String... elements) {
        int hc = 0;
        for (String e : elements) {
            hc ^= e.toLowerCase().hashCode();
        }
        return hc;
    }

    /**
     * Factory that builds an {@link ElementSelector} from an array of element strings.
     * <p>
     * The public constructor of {@code ElementSelector} accepts a single path string
     * where elements are separated by '/'.  This helper joins the supplied array with
     * '/' to obtain such a path.  If any element in the array is {@code null}, the
     * method uses reflection to replace the corresponding entry in the internal list
     * with {@code null} so that {@code hashCode()} will throw a {@link NullPointerException}
     * as required by the test data.
     *
     * @param elements element values; may contain {@code null}
     * @return a fully initialised {@code ElementSelector}
     */
    private static ElementSelector createSelector(String... elements) throws Exception {
        // Join non‑null elements with '/' – a {@code null} will be represented as the string "null"
        // temporarily; it will be overwritten later via reflection.
        String path = String.join("/", Arrays.stream(elements).map(e -> e == null ? "null" : e).toArray(String[]::new));
        ElementSelector selector = new ElementSelector(path);
        // If the test case contains a null element we must inject it into the internal list.
        if (Arrays.stream(elements).anyMatch(Objects::isNull)) {
            // Locate the first List<String> field in the class hierarchy (the element storage).
            Field listField = null;
            Class<?> cls = selector.getClass();
            while (cls != null && listField == null) {
                for (Field f : cls.getDeclaredFields()) {
                    if (List.class.isAssignableFrom(f.getType())) {
                        listField = f;
                        break;
                    }
                }
                cls = cls.getSuperclass();
            }
            if (listField == null) {
                throw new IllegalStateException("Unable to locate internal element list field");
            }
            listField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) listField.get(selector);
            // Replace the appropriate positions with null.
            for (int i = 0; i < elements.length; i++) {
                if (elements[i] == null) {
                    list.set(i, null);
                }
            }
        }
        return selector;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> emptyProvider() {
        return Stream.of(Arguments.of(new String[] {}, 0));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(// pre‑computed hash of "test"
        Arguments.of(new String[] { "Test" }, 3556498));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> caseInsensitiveDuplicateProvider() {
        return Stream.of(Arguments.of(new String[] { "Test", "test" }, 0));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> duplicateElementsCancelProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "a" }, 0));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> orderIndependenceProvider() {
        return Stream.of(Arguments.of(new String[] { "x", "y" }, 1), Arguments.of(new String[] { "y", "x" }, 1));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> nullElementProvider() {
        // The cast to Object forces the array to be treated as a single argument
        // for the var‑args method Arguments.of(...).
        return Stream.of(Arguments.of((Object) new String[] { null }), Arguments.of((Object) new String[] { "valid", null, "test" }));
    }

    @Test
    void hashCode_singleElement() {
        ElementSelector selector = new ElementSelector("A");
        int expected = expectedHashCode("a");
        assertEquals(expected, selector.hashCode(), "hashCode should be based on lower‑cased element values");
    }

    @Test
    void hashCode_multipleElements() {
        ElementSelector selector = new ElementSelector("a/B/c");
        // ElementSelector splits the path on '/' and removes empty parts.
        // The resulting elements are ["a", "b", "c"] (lower‑cased already).
        int expected = expectedHashCode("a", "b", "c");
        assertEquals(expected, selector.hashCode(), "hashCode should XOR the lower‑cased hash codes of all elements");
    }

    @Test
    void hashCode_caseInsensitivity() {
        ElementSelector selector1 = new ElementSelector("a/B");
        ElementSelector selector2 = new ElementSelector("A/b");
        assertEquals(selector1.hashCode(), selector2.hashCode(), "hashCode must be case‑insensitive – different capitalisation should yield the same value");
    }

    @Test
    void hashCode_emptySelector() {
        // no elements
        ElementSelector selector = new ElementSelector();
        assertEquals(0, selector.hashCode(), "An empty selector should produce a hash code of 0");
    }

    @Test
    void hashCode_commutativity() {
        // Order of elements does not affect XOR result
        ElementSelector selector1 = new ElementSelector("a/b");
        ElementSelector selector2 = new ElementSelector("b/a");
        assertEquals(selector1.hashCode(), selector2.hashCode(), "hashCode should be independent of element order because XOR is commutative");
    }

    @ParameterizedTest(name = "[{index}] empty selector → expected {1}")
    @MethodSource("emptyProvider")
    void hashCode_empty(String[] elements, int expected) throws Exception {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), "Empty selector should yield hash code 0");
    }

    @ParameterizedTest(name = "[{index}] case‑insensitive duplicate {0} → expected {2}")
    @MethodSource("caseInsensitiveDuplicateProvider")
    void hashCode_caseInsensitiveDuplicate(String[] elements, int expected) throws Exception {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), "Identical elements after lower‑casing must cancel each other (XOR)");
    }

    @ParameterizedTest(name = "[{index}] duplicate elements {0} → expected {2}")
    @MethodSource("duplicateElementsCancelProvider")
    void hashCode_duplicateElementsCancel(String[] elements, int expected) throws Exception {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), "Two identical elements must cancel out due to XOR");
    }

    @ParameterizedTest(name = "[{index}] order independence {0} → expected {2}")
    @MethodSource("orderIndependenceProvider")
    void hashCode_orderIndependence(String[] elements, int expected) throws Exception {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), "XOR is commutative – order of elements must not affect the result");
    }

    @ParameterizedTest(name = "[{index}] null element {0} → expect NPE")
    @MethodSource("nullElementProvider")
    void hashCode_nullElement(String[] elements) throws Exception {
        ElementSelector selector = createSelector(elements);
        assertThrows(NullPointerException.class, selector::hashCode, "Presence of a null element must cause NullPointerException");
    }

    @Test
    void hashCode_multipleElements_sanityCheck() {
        // This test mirrors the original example in the scaffold.
        ElementSelector selector = new ElementSelector("a/B/c");
        int expected = expectedHashCode("a", "b", "c");
        assertEquals(expected, selector.hashCode(), "Multiple elements should be XORed after lower‑casing");
    }

    @Test
    void hashCode_caseInsensitivity_sanityCheck() {
        ElementSelector s1 = new ElementSelector("a/B");
        ElementSelector s2 = new ElementSelector("A/b");
        assertEquals(s1.hashCode(), s2.hashCode(), "Different capitalisation must yield identical hash codes");
    }

    @Test
    void hashCode_commutativity_sanityCheck() {
        ElementSelector s1 = new ElementSelector("a/b");
        ElementSelector s2 = new ElementSelector("b/a");
        assertEquals(s1.hashCode(), s2.hashCode(), "XOR commutativity should make order irrelevant");
    }
}
