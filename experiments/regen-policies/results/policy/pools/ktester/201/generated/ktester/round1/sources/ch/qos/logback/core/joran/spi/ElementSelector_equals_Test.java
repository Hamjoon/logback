package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementSelector_equals_Test {

    /**
     * Supplies arguments for {@link #shouldHandleNullOrDifferentType(Object, boolean)}.
     *
     * <p>Each {@link java.util.stream.Stream} element is a {@link org.junit.jupiter.params.provider.Arguments}
     * containing:
     * <ul>
     *   <li>the object to compare with</li>
     *   <li>the expected result of {@code selector.equals(other)}</li>
     * </ul>
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> nullOrDifferentTypeProvider() {
        return Stream.of(// case: null argument – expected false (first conditional branch)
        org.junit.jupiter.params.provider.Arguments.of(null, false), // case: an object that is not an ElementSelector – expected false (second conditional branch)
        org.junit.jupiter.params.provider.Arguments.of(new Object(), false));
    }

    @Test
    void shouldBeReflexive() {
        ElementSelector selector = new ElementSelector("a/b/c");
        assertTrue(selector.equals(selector), "An ElementSelector must be equal to itself");
    }

    @Test
    void shouldReturnFalseWhenComparedWithNull() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.equals(null), "An ElementSelector must not be equal to null");
    }

    @Test
    void shouldReturnFalseWhenComparedWithDifferentClass() {
        ElementSelector selector = new ElementSelector("a");
        String other = "a";
        assertFalse(selector.equals(other), "An ElementSelector must not be equal to an object of a different type");
    }

    @Test
    void shouldReturnFalseWhenSizesDiffer() {
        ElementSelector longer = new ElementSelector("a/b/c");
        ElementSelector shorter = new ElementSelector("a/b");
        assertFalse(longer.equals(shorter), "Selectors with different sizes must not be equal");
        assertFalse(shorter.equals(longer), "Selectors with different sizes must not be equal");
    }

    @Test
    void shouldReturnFalseWhenAnyElementDiffers() {
        ElementSelector first = new ElementSelector("a/b/c");
        // second element differs
        ElementSelector second = new ElementSelector("a/x/c");
        assertFalse(first.equals(second), "Selectors differing in at least one element must not be equal");
        assertFalse(second.equals(first), "Equality must be symmetric");
    }

    @Test
    void shouldBeCaseSensitive() {
        ElementSelector lower = new ElementSelector("a");
        ElementSelector upper = new ElementSelector("A");
        assertFalse(lower.equals(upper), "Equality should be case‑sensitive");
    }

    @Test
    void identicalSelectorsCreatedFromSameStringAreEqual() {
        ElementSelector s1 = new ElementSelector("foo/bar");
        ElementSelector s2 = new ElementSelector("foo/bar");
        assertTrue(s1.equals(s2), "Selectors built from the same string should be equal");
        assertTrue(s2.equals(s1), "Equality must be symmetric");
    }

    @Test
    void identicalSelectorsCreatedFromListAreEqual() {
        ElementSelector s1 = new ElementSelector(java.util.List.of("x", "y", "z"));
        ElementSelector s2 = new ElementSelector(java.util.List.of("x", "y", "z"));
        assertTrue(s1.equals(s2), "Selectors built from identical lists should be equal");
    }

    @Test
    void selectorEqualsItselfWhenCreatedWithNoArgConstructor() {
        ElementSelector empty1 = new ElementSelector();
        ElementSelector empty2 = new ElementSelector();
        assertTrue(empty1.equals(empty2), "Two empty selectors should be equal");
        assertTrue(empty1.equals(empty1), "Reflexivity for empty selector");
    }

    /**
     * Verifies that {@link ElementSelector#equals(Object)} correctly handles
     * {@code null} and objects of an unrelated type.
     *
     * @param other    the object passed to {@code equals}
     * @param expected the expected boolean outcome
     */
    @ParameterizedTest(name = "[{index}] equals({0}) → {1}")
    @MethodSource("nullOrDifferentTypeProvider")
    void shouldHandleNullOrDifferentType(Object other, boolean expected) {
        ElementSelector selector = new ElementSelector("sample");
        // The method under test is invoked; the result is compared with the expectation.
        assertEquals(expected, selector.equals(other), () -> "equals(" + (other == null ? "null" : other.getClass().getSimpleName()) + ") should return " + expected);
    }
}
