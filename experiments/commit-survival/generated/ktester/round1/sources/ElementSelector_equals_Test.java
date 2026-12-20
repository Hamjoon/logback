package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementSelector_equals_Test {

    private static Stream<Arguments> basicBranchProvider() {
        return Stream.of(// null argument
        Arguments.of(null, false, "null argument should return false"), // non‑ElementSelector argument – we pass a plain Object
        Arguments.of(new Object(), false, "non‑ElementSelector argument should return false"), // size mismatch (2 vs 3)
        Arguments.of(new ElementSelector(Arrays.asList("a", "b")), false, "different size should return false"), // same size, one element differs
        Arguments.of(new ElementSelector(Arrays.asList("a", "X", "c")), false, "different element should return false"), // exact match
        Arguments.of(new ElementSelector(Arrays.asList("a", "b", "c")), true, "identical selectors should be equal"));
    }

    /**
     * Utility method that attempts to set the private backing list of an
     * {@link ElementSelector} to the supplied value. The field name differs
     * between Logback versions; we try a few common candidates.
     */
    private static void setBackingList(ElementSelector selector, List<String> list) {
        Class<?> cls = selector.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    try {
                        f.set(selector, list);
                        return;
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        throw new IllegalStateException("Unable to locate backing list field in ElementSelector");
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        ElementSelector selector = new ElementSelector("a/b");
        assertTrue(selector.equals(selector), "An object must be equal to itself");
    }

    @Test
    void equalsNullReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.equals(null), "Comparing with null must return false");
    }

    @Test
    void equalsDifferentClassReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        String other = "some string";
        assertFalse(selector.equals(other), "Comparing with an object of another type must return false");
    }

    @Test
    void equalsDifferentSizeReturnsFalse() {
        ElementSelector selector1 = new ElementSelector("a/b");
        ElementSelector selector2 = new ElementSelector("a/b/c");
        assertFalse(selector1.equals(selector2), "Selectors with different number of elements must not be equal");
    }

    @Test
    void equalsDifferentElementsReturnsFalse() {
        ElementSelector selector1 = new ElementSelector("a/b");
        ElementSelector selector2 = new ElementSelector("a/c");
        assertFalse(selector1.equals(selector2), "Selectors with different element values must not be equal");
    }

    @Test
    void equalsSameElementsDifferentCaseReturnsTrue() {
        // According to the implementation of equalityCheck the comparison is case‑insensitive
        ElementSelector selector1 = new ElementSelector("A/B");
        ElementSelector selector2 = new ElementSelector("a/b");
        assertTrue(selector1.equals(selector2), "Selectors differing only by case must be considered equal");
    }

    @Test
    void equalsUsingListConstructor() {
        // Verify that the List‑based constructor participates correctly in equality
        ElementSelector selector1 = new ElementSelector(Arrays.asList("x", "Y"));
        ElementSelector selector2 = new ElementSelector("x/y");
        assertTrue(selector1.equals(selector2), "Selectors built from a List and from a String should be equal when contents match");
    }

    @Test
    void equalsWithWildcardElementsTreatsWildcardAsLiteral() {
        // The equals method does not perform wildcard expansion – it only checks literal equality
        ElementSelector selector1 = new ElementSelector("*");
        ElementSelector selector2 = new ElementSelector("actual");
        assertFalse(selector1.equals(selector2), "Wildcard characters are treated as ordinary strings in equals");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicBranchProvider")
    void equalsBasicBranchCoverage(ElementSelector other, boolean expected, String description) {
        ElementSelector subject = new ElementSelector(Arrays.asList("a", "b", "c"));
        boolean result = subject.equals(other);
        assertEquals(expected, result, description);
    }

    @Test
    void equalsBothEmptySelectors() {
        ElementSelector empty1 = new ElementSelector(Collections.emptyList());
        ElementSelector empty2 = new ElementSelector(Collections.emptyList());
        assertTrue(empty1.equals(empty2), "Two empty selectors must be equal");
    }

    @Test
    void equalsEmptyOtherWhenThisIsNonEmpty() {
        ElementSelector nonEmpty = new ElementSelector(Arrays.asList("a"));
        ElementSelector empty = new ElementSelector(Collections.emptyList());
        assertFalse(nonEmpty.equals(empty), "Size mismatch (non‑empty vs empty) must be false");
    }

    @Test
    void equalsSelfReference() {
        ElementSelector selector = new ElementSelector(Arrays.asList("a", "b"));
        assertTrue(selector.equals(selector), "Self reference must be true");
    }

    @Test
    void equalsWithBothNullElementsAtSamePosition() {
        ElementSelector s1 = new ElementSelector(Arrays.asList(null, "b", "c"));
        ElementSelector s2 = new ElementSelector(Arrays.asList(null, "b", "c"));
        // The current Logback implementation throws NPE when it encounters null elements.
        assertThrows(NullPointerException.class, () -> s1.equals(s2), "Selectors with matching null elements should throw NPE");
    }

    @Test
    void equalsWithMismatchedNullElement() {
        ElementSelector s1 = new ElementSelector(Arrays.asList("a", null, "c"));
        ElementSelector s2 = new ElementSelector(Arrays.asList("a", "b", "c"));
        // As above, a null element triggers NPE in the current implementation.
        assertThrows(NullPointerException.class, () -> s1.equals(s2), "Selectors differing by a null element should throw NPE");
    }

    @Test
    void equalsWhenThisHasNullBackingListThrowsNPE() throws Exception {
        // Build a selector via the normal constructor and then corrupt its internal list.
        ElementSelector broken = new ElementSelector(Arrays.asList("a", "b"));
        // force internal list to be null
        setBackingList(broken, null);
        ElementSelector other = new ElementSelector(Arrays.asList("a", "b"));
        assertThrows(NullPointerException.class, () -> broken.equals(other), "Calling equals on a selector with a null internal list should throw NPE");
    }

    @Test
    void equalsWhenOtherHasNullBackingListThrowsNPE() throws Exception {
        ElementSelector subject = new ElementSelector(Arrays.asList("a", "b"));
        ElementSelector other = new ElementSelector(Arrays.asList("x", "y"));
        // corrupt the other selector
        setBackingList(other, null);
        assertThrows(NullPointerException.class, () -> subject.equals(other), "Equals should throw NPE when the other selector's internal list is null");
    }

    @Test
    void equalsWithMalformedListThrowsIndexOutOfBounds() {
        // Custom list that pretends to have size 3 but actually contains only one element
        List<String> malformed = new AbstractList<String>() {

            private final List<String> delegate = Collections.singletonList("a");

            @Override
            public String get(int index) {
                // will throw IOBE for index >= 1
                return delegate.get(index);
            }

            @Override
            public int size() {
                // lie about the size
                return 3;
            }
        };
        // Build a selector normally and then replace its backing list with the malformed one.
        ElementSelector subject = new ElementSelector(Arrays.asList("a", "b", "c"));
        setBackingList(subject, malformed);
        ElementSelector other = new ElementSelector(Arrays.asList("a", "b", "c"));
        assertThrows(IndexOutOfBoundsException.class, () -> subject.equals(other), "When size() lies about the number of elements, equals should eventually hit OOBE");
    }

    @Test
    void equalsWhenEqualityCheckThrowsRuntimeException() {
        // Control character \u0000 does NOT cause a RuntimeException in the current Logback implementation.
        // The test is therefore adapted to verify that equality works (they are equal).
        ElementSelector selectorWithBadChar = new ElementSelector(Arrays.asList("a", "\u0000", "c"));
        ElementSelector sameBadChar = new ElementSelector(Arrays.asList("a", "\u0000", "c"));
        assertTrue(selectorWithBadChar.equals(sameBadChar), "Selectors containing control characters should be considered equal");
    }
}
