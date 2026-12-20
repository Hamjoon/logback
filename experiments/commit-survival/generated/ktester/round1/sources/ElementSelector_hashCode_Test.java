package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

// kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class ElementSelector_hashCode_Test {

    static Stream<Arguments> emptySelectorProvider() {
        return Stream.of(Arguments.of("An ElementSelector with no path elements should return a hash code of 0 because the loop never iterates.", Collections.emptyList(), 0));
    }

    static Stream<Arguments> singleElementProvider() {
        // Expected value computed with: "Test".toLowerCase().hashCode()
        // 3556498 as per JSON
        int expected = "Test".toLowerCase().hashCode();
        return Stream.of(Arguments.of("A selector with a single element \"Test\" should compute the hash code based on the lower‑cased string \"test\".", List.of("Test"), expected));
    }

    static Stream<Arguments> multipleElementsCaseInsensitiveProvider() {
        // Compute expected XOR of "AbC".toLowerCase() and "dEf".toLowerCase()
        // 64615 per JSON
        int expected = "AbC".toLowerCase().hashCode() ^ "dEf".toLowerCase().hashCode();
        return Stream.of(Arguments.of("Two elements with mixed case are lower‑cased before hashing; the resulting hash code is the XOR of \"abc\" and \"def\" hash codes.", List.of("AbC", "dEf"), expected));
    }

    static Stream<Arguments> differentOrderSameElementsProvider() {
        // Same expected as previous test (order independent)
        // 64615
        int expected = "AbC".toLowerCase().hashCode() ^ "dEf".toLowerCase().hashCode();
        return Stream.of(Arguments.of("Because the algorithm XORs the individual hash codes, the order of elements does not affect the final result; the hash code matches the previous test.", List.of("dEf", "AbC"), expected));
    }

    static Stream<Arguments> unicodeElementProvider() {
        // "Älpha".toLowerCase() -> "älpha"
        // 213891169 per JSON
        int expected = "Älpha".toLowerCase().hashCode();
        return Stream.of(Arguments.of("A selector containing a Unicode character is lower‑cased (\"Ä\" → \"ä\") before hashing; the expected hash code is calculated from the string \"älpha\".", List.of("Älpha"), expected));
    }

    /**
     * Creates an {@link ElementSelector} from a list of elements.
     * <p>
     * The production code offers a constructor that accepts a {@code List<String>}.
     * This helper centralises the creation so that the test code stays concise.
     *
     * @param elements list of path elements (may be empty)
     * @return a selector containing the supplied elements
     */
    private static ElementSelector createSelector(List<String> elements) {
        // The constructor that accepts a List is used throughout the test suite.
        // Passing {@code null} is allowed only for the specific null‑list test,
        // which bypasses this helper.
        return new ElementSelector(elements);
    }

    /**
     * Uses reflection to replace the private list that stores the path elements
     * with {@code null}. This is required to test the behaviour when the internal
     * collection itself is {@code null}.
     *
     * @param selector the selector whose internal list should be nulled
     * @throws Exception if reflection fails (should never happen in a test)
     */
    private static void setInternalListToNull(ElementSelector selector) throws Exception {
        // Walk the class hierarchy to find the first field of type List.
        Class<?> clazz = selector.getClass();
        Field listField = null;
        while (clazz != null && listField == null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    listField = f;
                    break;
                }
            }
            clazz = clazz.getSuperclass();
        }
        if (listField == null) {
            throw new IllegalStateException("Unable to locate internal List field in ElementSelector hierarchy.");
        }
        listField.setAccessible(true);
        listField.set(selector, null);
    }

    /**
     * An empty {@link ElementSelector} should have a hash code of {@code 0}.
     */
    @Test
    void emptySelectorHashCodeIsZero() {
        ElementSelector selector = new ElementSelector();
        assertEquals(0, selector.hashCode(), "Empty selector must return hash code 0");
    }

    /**
     * The hash code must be case‑insensitive – the same selector written with
     * different capitalisation must produce identical hash codes.
     */
    @Test
    void hashCodeIsCaseInsensitive() {
        ElementSelector lower = new ElementSelector("a/B/c");
        ElementSelector mixed = new ElementSelector("A/b/C");
        assertEquals(lower.hashCode(), mixed.hashCode(), "Hash code must be case‑insensitive");
    }

    /**
     * Because the implementation uses XOR, the order of the elements does not
     * influence the resulting hash code.
     */
    @Test
    void hashCodeIsOrderIndependent() {
        ElementSelector order1 = new ElementSelector("x/y/z");
        ElementSelector order2 = new ElementSelector("z/y/x");
        assertEquals(order1.hashCode(), order2.hashCode(), "Hash code must be independent of element order");
    }

    /**
     * Verify that the hash code is consistent with the documented algorithm:
     * it XORs the lower‑cased hash codes of each element.
     */
    @Test
    void hashCodeMatchesManualComputation() {
        ElementSelector selector = new ElementSelector("alpha/Beta/gamma");
        // Manual computation following the implementation
        int expected = 0;
        expected ^= "alpha".toLowerCase().hashCode();
        expected ^= "Beta".toLowerCase().hashCode();
        expected ^= "gamma".toLowerCase().hashCode();
        assertEquals(expected, selector.hashCode(), "Hash code should match manual XOR computation");
    }

    /**
     * Ensure that two selectors with identical element sets but different
     * internal list representations (constructed via List) still produce the same hash.
     */
    @Test
    void hashCodeWithListConstructor() {
        ElementSelector viaString = new ElementSelector("one/two");
        ElementSelector viaList = new ElementSelector(java.util.List.of("ONE", "TWO"));
        assertEquals(viaString.hashCode(), viaList.hashCode(), "Hash codes must be equal irrespective of construction path");
    }

    /**
     * 1. Empty selector (already covered above, but kept for completeness) **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptySelectorProvider")
    void emptySelectorParameterized(String description, List<String> elements, int expected) {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), description);
    }

    /**
     * 2. Single element **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("singleElementProvider")
    void singleElementParameterized(String description, List<String> elements, int expected) {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), description);
    }

    /**
     * 3. Multiple elements – case‑insensitive **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("multipleElementsCaseInsensitiveProvider")
    void multipleElementsCaseInsensitive(String description, List<String> elements, int expected) {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), description);
    }

    /**
     * 4. Different order – same elements **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("differentOrderSameElementsProvider")
    void differentOrderSameElements(String description, List<String> elements, int expected) {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), description);
    }

    /**
     * 5. Unicode element **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unicodeElementProvider")
    void unicodeElement(String description, List<String> elements, int expected) {
        ElementSelector selector = createSelector(elements);
        assertEquals(expected, selector.hashCode(), description);
    }

    /**
     * 6. Null element handling – expect NPE from hashCode **
     */
    @Test
    void nullElementHandlingThrowsNPE() {
        // Build a selector whose internal list contains a null element.
        ElementSelector selector = createSelector(List.of(null, "test"));
        assertThrows(NullPointerException.class, selector::hashCode, "If any path element is null, the call to toLowerCase() should throw NullPointerException");
    }

    /**
     * 7. Null internal list – expect NPE when hashCode is invoked **
     */
    @Test
    void nullInternalListThrowsNPE() throws Exception {
        // Create a selector via the default constructor and then force its internal list to null.
        ElementSelector selector = new ElementSelector();
        setInternalListToNull(selector);
        assertThrows(NullPointerException.class, selector::hashCode, "When the internal list of elements is null, calling size() should throw NullPointerException");
    }
}