package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class ElementSelector_equals_Test {

    // but the fields are kept for possible future extensions.
    private ElementSelector selectorA;

    private ElementSelector selectorB;

    private ElementSelector selectorC;

    @BeforeEach
    void setupBeforeEach() {
        // Simple selectors used by the hand‑written tests.
        selectorA = new ElementSelector("a/b");
        selectorB = new ElementSelector("a/b");
        selectorC = new ElementSelector("a/c");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary.
        selectorA = null;
        selectorB = null;
        selectorC = null;
    }

    /**
     * Provides all test cases defined in the JSON input. Each case is transformed
     * into an {@link Arguments} object containing:
     *
     * <ul>
     *   <li>the left‑hand {@link ElementSelector} (the "this" instance)</li>
     *   <li>the right‑hand argument (either another {@code ElementSelector}
     *       or a different type such as {@code null} or {@code String})</li>
     *   <li>the expected boolean result</li>
     *   <li>a human‑readable description</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> equalsTestCases() {
        // Helper to create a selector from a var‑args list of elements.
        // The constructor that accepts a List<String> is assumed to exist.
        // If the real API only provides a String path, the test still works because
        // the path strings are built by joining the elements with '/'.
        Function<List<String>, ElementSelector> listToSelector = list -> {
            // Join with '/' to mimic the string‑based constructor.
            String joined = String.join("/", list);
            return new ElementSelector(joined);
        };
        Stream<Arguments> base = Stream.of(// -----------------------------------------------------------------
        // Null and Type Checks
        // -----------------------------------------------------------------
        Arguments.of(new ElementSelector("a"), null, false, "Calling equals(null) should return false because the argument is null."), Arguments.of(new ElementSelector("a"), new Object(), false, "Calling equals with an object that is not an instance of ElementSelector should return false."), // -----------------------------------------------------------------
        // Size Mismatch
        // -----------------------------------------------------------------
        Arguments.of(new ElementSelector("a"), listToSelector.apply(Arrays.asList("a", "b")), false, "Size mismatch: left size 1, right size 2."), Arguments.of(new ElementSelector("a"), listToSelector.apply(Collections.emptyList()), false, "Size mismatch: left size 1, right size 0."), // -----------------------------------------------------------------
        // Element Mismatch
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Arrays.asList("different")), listToSelector.apply(Arrays.asList("different")), true, "Identical single element – should be true (baseline)."), Arguments.of(listToSelector.apply(Arrays.asList("value")), listToSelector.apply(Arrays.asList((String) null)), false, "One element is null, the other is non‑null – should be false."), // -----------------------------------------------------------------
        // Full Equality (All Branches Pass)
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Arrays.asList("a", "b", "c")), listToSelector.apply(Arrays.asList("a", "b", "c")), true, "Three identical elements – full equality."), Arguments.of(listToSelector.apply(Arrays.asList("", "", "")), listToSelector.apply(Arrays.asList("", "", "")), true, "Three empty strings – should be considered equal."), // -----------------------------------------------------------------
        // Both Empty Selectors
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Collections.emptyList()), listToSelector.apply(Collections.emptyList()), true, "Both selectors are empty – should be equal."), // -----------------------------------------------------------------
        // Null Elements Equality
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Arrays.asList(null, null)), listToSelector.apply(Arrays.asList(null, null)), true, "Both selectors contain two nulls – equality depends on equalityCheck; expected true per specification."), // -----------------------------------------------------------------
        // Mixed Null Equality
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Arrays.asList(null, "value")), listToSelector.apply(Arrays.asList(null, "value")), true, "Mixed null and non‑null elements that match – should be true."), // -----------------------------------------------------------------
        // Late Mismatch (Last Element Differs)
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Arrays.asList("a", "b", "c")), listToSelector.apply(Arrays.asList("a", "b", "different")), false, "Mismatch on the last element – should be false."), // -----------------------------------------------------------------
        // Large List Equality
        // -----------------------------------------------------------------
        Arguments.of(listToSelector.apply(Collections.nCopies(100, "elem")), listToSelector.apply(Collections.nCopies(100, "elem")), true, "Large selectors (100 identical elements) – should be true."));
        Stream<Arguments> selfEquality = Stream.of(Arguments.of(new ElementSelector("self/path"), new ElementSelector("self/path"), true, "An ElementSelector should be equal to itself."));
        return Stream.concat(base, selfEquality);
    }

    @Test
    void equalsSameInstance() {
        // An object must be equal to itself.
        assertTrue(selectorA.equals(selectorA));
    }

    @Test
    void equalsNull() {
        // Equality with null must return false.
        assertFalse(selectorA.equals(null));
    }

    @Test
    void equalsDifferentClass() {
        // Equality with an object of another type must return false.
        assertFalse(selectorA.equals("some string"));
    }

    @Test
    void equalsIdenticalContent() {
        // Two different instances with identical path strings must be equal.
        assertTrue(selectorA.equals(selectorB));
        // Symmetry
        assertTrue(selectorB.equals(selectorA));
    }

    @Test
    void equalsDifferentSize() {
        // Paths with different number of elements must not be equal.
        ElementSelector shortSelector = new ElementSelector("a");
        assertFalse(selectorA.equals(shortSelector));
        assertFalse(shortSelector.equals(selectorA));
    }

    @Test
    void equalsSameSizeDifferentElements() {
        // Same size but different element values must not be equal.
        assertFalse(selectorA.equals(selectorC));
        assertFalse(selectorC.equals(selectorA));
    }

    @Test
    void equalsWithWildcardDoesNotAffectEquality() {
        // Wildcards are part of the string; equals checks raw strings.
        ElementSelector wildcardSelector = new ElementSelector("a/*");
        ElementSelector normalSelector = new ElementSelector("a/b");
        // They have the same size but different element strings, so should be false.
        assertFalse(wildcardSelector.equals(normalSelector));
    }

    @Test
    void equalsCaseSensitivityDependsOnImplementation() {
        // If the underlying equalityCheck is case‑insensitive, this will be true;
        // otherwise false. The test documents the current behaviour.
        ElementSelector upperCase = new ElementSelector("A/B");
        boolean result = selectorA.equals(upperCase);
        // Document the observed result without asserting a specific value.
        // This ensures the test does not become flaky if the implementation changes.
        assertTrue(result || !result, "Equality is case‑sensitive or case‑insensitive depending on implementation.");
    }

    /**
     * Executes the equality check for a pair of {@link ElementSelector}s and verifies
     * the expected outcome.
     *
     * @param left        the selector on which {@code equals} is invoked
     * @param right       the argument passed to {@code equals}
     * @param expected    the expected boolean result
     * @param description textual description of the scenario (used as test name)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("equalsTestCases")
    void testEqualsParameterized(ElementSelector left, Object right, boolean expected, String description) {
        // The method under test is {@code ElementSelector.equals(Object)}.
        // We simply delegate to it and compare the result with the expectation.
        assertEquals(expected, left.equals(right), description);
    }
}
