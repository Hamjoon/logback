package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

class ElementSelector_getPrefixMatchLength_Test {

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String selector;

        final String path;

        final int expected;

        ArgumentsHolder(String selector, String path, int expected) {
            this.selector = selector;
            this.path = path;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return String.format("selector='%s', path='%s', expected=%d", selector, path, expected);
        }
    }

    /**
     * Provides data for prefix‑matching scenarios described in the JSON file.
     * Each entry consists of:
     * - the selector string (this)
     * - the path string (parameter p)
     * - the expected match length
     */
    private static Stream<ArgumentsHolder> prefixMatchingProvider() {
        return Stream.of(// First elements differ → 0
        new ArgumentsHolder("a/b", "x/y", 0), // First matches, second differs → 1
        new ArgumentsHolder("a/b", "a/z", 1), // Identical lists → full length (shorter list size = 2)
        new ArgumentsHolder("a/b", "a/b", 2), // this shorter, all match → this size = 2
        new ArgumentsHolder("a/b", "a/b/c/d", 2), // p shorter, match up to its size → 1
        // note: both first two match, p size =2
        new ArgumentsHolder("a/b/c/d", "a/b", 2));
    }

    /**
     * Helper that sets the private {@code partList} field of an {@link ElementPath}
     * (or subclass) to {@code null} via reflection.
     */
    private static void nullifyPartList(ElementPath ep) {
        try {
            Field f = ElementPath.class.getDeclaredField("partList");
            f.setAccessible(true);
            f.set(ep, null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void whenArgumentIsNull_thenReturnZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    void whenSelectorOrPathIsEmpty_thenReturnZero() {
        // Empty selector
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath path = new ElementPath("a/b");
        assertEquals(0, emptySelector.getPrefixMatchLength(path));
        // Empty path
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath emptyPath = new ElementPath("");
        assertEquals(0, selector.getPrefixMatchLength(emptyPath));
    }

    @Test
    void whenExactMatch_thenReturnFullLength() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertEquals(3, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenSelectorShorterThanPath_thenReturnSelectorSize() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c/d");
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenSelectorLongerThanPath_thenReturnPathSize() {
        ElementSelector selector = new ElementSelector("a/b/c/d");
        ElementPath path = new ElementPath("a/b");
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenCaseDiffers_thenMatchIsCaseInsensitive() {
        ElementSelector selector = new ElementSelector("A/B");
        ElementPath path = new ElementPath("a/b");
        assertEquals(2, selector.getPrefixMatchLength(path));
        // Mixed case
        selector = new ElementSelector("a/B");
        path = new ElementPath("A/b");
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenWildcardPartIsPresent_thenItDoesNotIncreaseMatchLength() {
        // Wildcard is the second part – only the first part should match
        ElementSelector selector = new ElementSelector("a/*/c");
        ElementPath path = new ElementPath("a/b/c");
        // Expected match: "a" matches, "*" does not count, stop at second part
        assertEquals(1, selector.getPrefixMatchLength(path));
        // Wildcard as the first part – no prefix match should be counted
        selector = new ElementSelector("*/b");
        path = new ElementPath("a/b");
        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenNoCommonPrefix_thenReturnZero() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath path = new ElementPath("a/b");
        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @ParameterizedTest(name = "[{index}] selector=''{0}'' path=''{1}'' → expected={2}")
    @MethodSource("prefixMatchingProvider")
    void whenPrefixMatchingScenarios_thenReturnExpected(ArgumentsHolder ah) {
        ElementSelector selector = new ElementSelector(ah.selector);
        ElementPath path = new ElementPath(ah.path);
        assertEquals(ah.expected, selector.getPrefixMatchLength(path), () -> String.format("selector=%s, path=%s", ah.selector, ah.path));
    }

    /**
     * Test the situation where both selectors are empty.
     */
    @Test
    void whenBothSelectorsEmpty_thenReturnZero() {
        ElementSelector selector = new ElementSelector("");
        ElementPath path = new ElementPath("");
        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenThisPartListIsNull_thenThrowNPE() {
        ElementSelector selector = new ElementSelector("a/b");
        // make this.partList null
        nullifyPartList(selector);
        ElementPath path = new ElementPath("a/b");
        assertThrows(NullPointerException.class, () -> selector.getPrefixMatchLength(path), "Expected NPE because this.partList is null");
    }

    @Test
    void whenArgumentPartListIsNull_thenThrowNPE() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("x/y");
        // make p.partList null
        nullifyPartList(path);
        assertThrows(NullPointerException.class, () -> selector.getPrefixMatchLength(path), "Expected NPE because p.partList is null");
    }
}
