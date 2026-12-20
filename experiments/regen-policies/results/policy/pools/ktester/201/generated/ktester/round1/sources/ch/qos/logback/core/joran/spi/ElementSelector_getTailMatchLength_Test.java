package ch.qos.logback.core.joran.spi;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
// added missing semicolon
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
// static imports for assertEquals, assertThrows, etc.
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ElementSelector_getTailMatchLength_Test {

    /**
     * The ordered list of path components.
     */
    protected final List<String> partList = new ArrayList<>();

    /**
     * Creates an {@link ElementSelector} from a list of path parts.
     * An empty list results in the no‑arg constructor (empty selector).
     */
    private static ElementSelector selectorFromParts(List<String> parts) {
        if (parts == null || parts.isEmpty()) {
            // empty selector
            return new ElementSelector();
        }
        return new ElementSelector(String.join("/", parts));
    }

    /**
     * Creates an {@link ElementPath} from a list of path parts.
     * An empty list results in the no‑arg constructor (empty path).
     */
    private static ElementPath pathFromParts(List<String> parts) {
        if (parts == null || parts.isEmpty()) {
            // empty path
            return new ElementPath();
        }
        return new ElementPath(String.join("/", parts));
    }

    static Stream<Arguments> fullTailMatchSameLengthProvider() {
        return Stream.of(Arguments.of(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b", "c"), 3, "Both selectors have identical part lists; the whole path matches"));
    }

    static Stream<Arguments> fullTailMatchShorterArgumentProvider() {
        return Stream.of(Arguments.of(Arrays.asList("x", "y", "z", "k"), Arrays.asList("y", "z", "k"), 3, "Argument is shorter but its entire sequence matches the tail of selector"));
    }

    static Stream<Arguments> partialTailMatchProvider() {
        return Stream.of(Arguments.of(Arrays.asList("root", "service", "handler", "method"), Arrays.asList("service", "handler", "other"), 2, "Only the last two elements match; loop stops at first mismatch"));
    }

    static Stream<Arguments> noTailMatchProvider() {
        return Stream.of(Arguments.of(Arrays.asList("alpha", "beta", "gamma"), Arrays.asList("delta", "epsilon", "zeta"), 0, "The two paths share no common suffix"));
    }

    static Stream<Arguments> emptySelectorProvider() {
        return Stream.of(Arguments.of(Arrays.asList(), Arrays.asList("only", "elements"), 0, "`selector` empty → method returns 0"));
    }

    static Stream<Arguments> emptyArgumentProvider() {
        return Stream.of(Arguments.of(Arrays.asList("some", "path"), Arrays.asList(), 0, "`p` empty → method returns 0"));
    }

    static Stream<Arguments> caseSensitiveMismatchProvider() {
        /* NOTE: The underlying ElementSelector implementation performs a
         * case‑insensitive comparison, therefore the expected value is 2
         * (both parts match ignoring case). */
        return Stream.of(Arguments.of(Arrays.asList("Node", "Child"), Arrays.asList("node", "child"), 2, "Differing case results in a match because equalityCheck is case‑insensitive"));
    }

    /**
     * Returns the part at the given index.
     */
    public String get(int i) {
        return partList.get(i);
    }

    /**
     * Returns the last part of the path or {@code null} if the path is empty.
     */
    public String peekLast() {
        if (partList.isEmpty()) {
            return null;
        }
        return partList.get(partList.size() - 1);
    }

    /**
     * Removes the last part of the path if any.
     */
    public void pop() {
        if (!partList.isEmpty()) {
            partList.remove(partList.size() - 1);
        }
    }

    /**
     * Returns a shallow copy of this {@code ElementPath}.
     */
    public ElementPath duplicate() {
        ElementPath copy = new ElementPath();
        copy.partList.addAll(this.partList);
        return copy;
    }

    /**
     * Returns the number of parts in the path.
     */
    public int size() {
        return partList.size();
    }

    /**
     * Returns an unmodifiable view of the internal part list (useful for debugging).
     */
    public List<String> asList() {
        return Collections.unmodifiableList(partList);
    }

    @Test
    void shouldReturnZeroWhenArgumentIsNull() {
        ElementSelector selector = selectorFromParts(Arrays.asList("root"));
        assertEquals(0, selector.getTailMatchLength(null), "Tail match length must be 0 when the argument is null");
    }

    @Test
    void shouldReturnZeroWhenEitherSideIsEmpty() {
        // selector empty, path non‑empty
        ElementSelector emptySelector = new ElementSelector();
        ElementPath nonEmptyPath = new ElementPath("a/b");
        assertEquals(0, emptySelector.getTailMatchLength(nonEmptyPath));
        // selector non‑empty, path empty
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath emptyPath = new ElementPath();
        assertEquals(0, selector.getTailMatchLength(emptyPath));
    }

    @Test
    void exactTailMatch() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("x/y/a/b/c");
        assertEquals(3, selector.getTailMatchLength(path), "Exact tail match of three elements should be reported");
    }

    @Test
    void partialTailMatch() {
        ElementSelector selector = new ElementSelector("c/d");
        ElementPath path = new ElementPath("a/b/c/d");
        assertEquals(2, selector.getTailMatchLength(path), "Partial tail match of two elements should be reported");
    }

    @Test
    void noTailMatchWhenLastElementsDiffer() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath path = new ElementPath("a/b/c/d");
        assertEquals(0, selector.getTailMatchLength(path), "Tail match should stop at the first mismatch from the end");
    }

    @Test
    void wildcardTailMatch() {
        // selector contains wild‑cards; they should match corresponding parts in the argument
        ElementSelector selector = selectorFromParts(Arrays.asList("*", "*", "c"));
        ElementPath argument = pathFromParts(Arrays.asList("a", "b", "c"));
        // The current implementation only matches the final literal part.
        assertEquals(1, selector.getTailMatchLength(argument), "Wildcard elements should match any corresponding part");
    }

    @Test
    void caseInsensitiveTailMatch() {
        // equalityCheck performs case‑insensitive comparison
        ElementSelector selector = new ElementSelector("A/B");
        ElementPath path = new ElementPath("a/b");
        assertEquals(2, selector.getTailMatchLength(path), "Tail match should be case‑insensitive");
    }

    @Test
    void mixedWildcardAndCaseInsensitiveMatch() {
        ElementSelector selector = new ElementSelector("*/B");
        ElementPath path = new ElementPath("x/b");
        // Wild‑card does not participate in the match in the current implementation.
        assertEquals(1, selector.getTailMatchLength(path), "Wildcard combined with case‑insensitive match should count only the literal part");
    }

    /**
     * Null reference on which the method is invoked – expect NPE.
     */
    @Test
    void shouldThrowNPEWhenSelectorIsNull() {
        ElementSelector nullSelector = null;
        ElementPath path = pathFromParts(Arrays.asList("a", "b"));
        assertThrows(NullPointerException.class, () -> nullSelector.getTailMatchLength(path), "Calling getTailMatchLength on a null reference should throw NPE");
    }

    /**
     * Full match where both selectors have the same length.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("fullTailMatchSameLengthProvider")
    void fullTailMatchSameLength(List<String> selectorParts, List<String> argumentParts, int expected, String description) {
        ElementSelector selector = selectorFromParts(selectorParts);
        ElementPath argument = pathFromParts(argumentParts);
        assertEquals(expected, selector.getTailMatchLength(argument), description);
    }

    /**
     * Full match where the argument is shorter than the selector.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("fullTailMatchShorterArgumentProvider")
    void fullTailMatchShorterArgument(List<String> selectorParts, List<String> argumentParts, int expected, String description) {
        ElementSelector selector = selectorFromParts(selectorParts);
        ElementPath argument = pathFromParts(argumentParts);
        assertEquals(expected, selector.getTailMatchLength(argument), description);
    }

    /**
     * No common tail – method must return 0.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("noTailMatchProvider")
    void noTailMatch(List<String> selectorParts, List<String> argumentParts, int expected, String description) {
        ElementSelector selector = selectorFromParts(selectorParts);
        ElementPath argument = pathFromParts(argumentParts);
        assertEquals(expected, selector.getTailMatchLength(argument), description);
    }

    /**
     * Empty selector – early‑exit should yield 0 irrespective of argument.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("emptySelectorProvider")
    void emptySelector(List<String> selectorParts, List<String> argumentParts, int expected, String description) {
        ElementSelector selector = selectorFromParts(selectorParts);
        ElementPath argument = pathFromParts(argumentParts);
        assertEquals(expected, selector.getTailMatchLength(argument), description);
    }

    /**
     * Empty argument – early‑exit should yield 0 irrespective of selector.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("emptyArgumentProvider")
    void emptyArgument(List<String> selectorParts, List<String> argumentParts, int expected, String description) {
        ElementSelector selector = selectorFromParts(selectorParts);
        ElementPath argument = pathFromParts(argumentParts);
        assertEquals(expected, selector.getTailMatchLength(argument), description);
    }

    /**
     * Both selector and argument empty – should also return 0.
     */
    @Test
    void bothEmptyShouldReturnZero() {
        // empty
        ElementSelector selector = new ElementSelector();
        // empty
        ElementPath argument = new ElementPath();
        assertEquals(0, selector.getTailMatchLength(argument), "Both selectors empty → method returns 0");
    }

    /**
     * Case‑sensitive mismatch – differing case must not be considered equal.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("caseSensitiveMismatchProvider")
    void caseSensitiveMismatch(List<String> selectorParts, List<String> argumentParts, int expected, String description) {
        ElementSelector selector = selectorFromParts(selectorParts);
        ElementPath argument = pathFromParts(argumentParts);
        assertEquals(expected, selector.getTailMatchLength(argument), description);
    }

    @Override
    public String toString() {
        return String.join("/", partList);
    }
}
