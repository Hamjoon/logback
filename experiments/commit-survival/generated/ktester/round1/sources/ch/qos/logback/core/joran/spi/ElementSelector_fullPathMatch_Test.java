package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementSelector_fullPathMatch_Test {

    /**
     * Simple concrete {@link ElementPath} that stores the path elements in a list.
     */
    private static class SimpleElementPath extends ElementPath {

        private final List<String> elements;

        SimpleElementPath(List<String> elements) {
            this.elements = new ArrayList<>(elements);
        }

        @Override
        public int size() {
            return elements.size();
        }

        @Override
        public String get(int index) {
            return elements.get(index);
        }

        @Override
        public boolean equals(Object o) {
            // Not needed for the tests but required to satisfy the abstract contract.
            return super.equals(o);
        }

        @Override
        public int hashCode() {
            return super.hashCode();
        }
    }

    /**
     * Variant of {@link SimpleElementPath} that can be instructed to throw an
     * exception from {@link #size()} – used to test propagation of runtime
     * exceptions from the {@code path} or {@code selector}.
     */
    private static abstract class FaultyElementPath extends SimpleElementPath {

        FaultyElementPath() {
            super(Collections.emptyList());
        }
    }

    // ---------- Size Mismatch ----------
    static Stream<Arguments> sizeMismatchProvider() {
        return Stream.of(Arguments.of(// selector
        new SimpleElementPath(Arrays.asList("a", "b")), // path
        new SimpleElementPath(Arrays.asList("a", "b", "c")), false, "Selector has fewer elements than the path"), Arguments.of(// selector
        new SimpleElementPath(Collections.singletonList("only")), // path
        new SimpleElementPath(Collections.emptyList()), false, "Selector contains one element while the path is empty"));
    }

    // ---------- Element Mismatch ----------
    static Stream<Arguments> elementMismatchProvider() {
        return Stream.of(Arguments.of(new SimpleElementPath(Arrays.asList("a", "b", "c")), new SimpleElementPath(Arrays.asList("a", "different", "c")), false, "Second element differs"), Arguments.of(new SimpleElementPath(Arrays.asList("a", "y")), new SimpleElementPath(Arrays.asList("x", "y")), false, "First element differs"));
    }

    // ---------- Full Match ----------
    static Stream<Arguments> fullMatchProvider() {
        return Stream.of(Arguments.of(new SimpleElementPath(Arrays.asList("alpha", "beta", "gamma")), new SimpleElementPath(Arrays.asList("alpha", "beta", "gamma")), true, "Identical non‑empty paths"), Arguments.of(new SimpleElementPath(Collections.emptyList()), new SimpleElementPath(Collections.emptyList()), true, "Both selector and path are empty"));
    }

    // ---------- Wildcard & Case‑insensitive ----------
    static Stream<Arguments> specialMatchingProvider() {
        return Stream.of(// wildcard
        Arguments.of(new ElementSelector("a/*/c"), new SimpleElementPath(Arrays.asList("a", "b", "c")), true, "Wildcard '*' matches any single element"), // multiple wildcards
        Arguments.of(new ElementSelector("*/*"), new SimpleElementPath(Arrays.asList("x", "y")), true, "Multiple wildcards match any path of same length"), // case‑insensitive
        Arguments.of(new ElementSelector("A/B"), new SimpleElementPath(Arrays.asList("a", "b")), true, "Matching should be case‑insensitive"));
    }

    // ---------- Null argument ----------
    static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, new SimpleElementPath(Arrays.asList("a")), NullPointerException.class, "Null path argument should cause NPE"));
    }

    // ---------- Null element in selector ----------
    static Stream<Arguments> nullElementInSelectorProvider() {
        return Stream.of(Arguments.of(// selector with null
        new SimpleElementPath(Arrays.asList("a", null, "c")), new SimpleElementPath(Arrays.asList("a", "b", "c")), NullPointerException.class, "Null element inside selector should cause NPE"));
    }

    // ---------- Null element in path ----------
    static Stream<Arguments> nullElementInPathProvider() {
        return Stream.of(Arguments.of(// selector
        new SimpleElementPath(Arrays.asList("a", "b", "c")), // path with null
        new SimpleElementPath(Arrays.asList("a", null, "c")), NullPointerException.class, "Null element inside path should cause NPE"));
    }

    // ---------- Path size method exception ----------
    static Stream<Arguments> pathSizeExceptionProvider() {
        return Stream.of(Arguments.of(// selector
        new SimpleElementPath(Arrays.asList("x")), new FaultyElementPath() {

            @Override
            public int size() {
                throw new IllegalStateException("size broken");
            }
        }, IllegalStateException.class, "Path.size() throws IllegalStateException"));
    }

    // ---------- Selector size method exception ----------
    static Stream<Arguments> selectorSizeExceptionProvider() {
        return Stream.of(Arguments.of(new FaultyElementPath() {

            @Override
            public int size() {
                throw new IllegalStateException("selector size broken");
            }
        }, new SimpleElementPath(Arrays.asList("x")), IllegalStateException.class, "Selector.size() throws IllegalStateException"));
    }

    /**
     * Helper that creates an {@link ElementSelector} from an {@link ElementPath}
     * instance.  If the supplied {@code path} is already an {@code ElementSelector}
     * we simply cast it; otherwise we build a selector from the string
     * representation (elements joined by '/').  This keeps the test code concise
     * while still exercising the real {@code ElementSelector} implementation.
     */
    private static ElementSelector asElementSelector(ElementPath path) {
        if (path instanceof ElementSelector) {
            return (ElementSelector) path;
        }
        // Build a pattern string by joining the elements with '/'.
        List<String> elems = new ArrayList<>();
        for (int i = 0; i < path.size(); i++) {
            elems.add(path.get(i));
        }
        String pattern = String.join("/", elems);
        return new ElementSelector(pattern);
    }

    @Test
    void fullPathMatch_exactMatch() {
        // selector and path are identical
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path), "Selector should fully match an identical path");
    }

    @Test
    void fullPathMatch_differentSize() {
        // selector has fewer elements than the path
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(path), "Selector with fewer elements must not match a longer path");
    }

    @Test
    void fullPathMatch_wildcardElement() {
        // '*' should match any single element
        ElementSelector selector = new ElementSelector("a/*/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path), "Wildcard '*' should match any single element in the corresponding position");
    }

    @Test
    void fullPathMatch_multipleWildcards() {
        // multiple wildcards in the selector
        ElementSelector selector = new ElementSelector("*/*");
        ElementPath path = new ElementPath("x/y");
        assertTrue(selector.fullPathMatch(path), "Selector with multiple wildcards should match any path of the same length");
    }

    @Test
    void fullPathMatch_caseInsensitive() {
        // equalityCheck is case‑insensitive according to the library’s contract
        ElementSelector selector = new ElementSelector("A/B");
        ElementPath path = new ElementPath("a/b");
        assertTrue(selector.fullPathMatch(path), "Matching should be case‑insensitive");
    }

    @Test
    void fullPathMatch_elementMismatch() {
        // same size but one element differs
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/c");
        assertFalse(selector.fullPathMatch(path), "Selector should not match when any element differs");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sizeMismatchProvider")
    void fullPathMatch_sizeMismatch(ElementPath selector, ElementPath path, boolean expected, String description) {
        ElementSelector es = asElementSelector(selector);
        assertEquals(expected, es.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("fullMatchProvider")
    void fullPathMatch_fullMatch(ElementPath selector, ElementPath path, boolean expected, String description) {
        ElementSelector es = asElementSelector(selector);
        assertEquals(expected, es.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("specialMatchingProvider")
    void fullPathMatch_specialCases(ElementSelector selector, ElementPath path, boolean expected, String description) {
        assertEquals(expected, selector.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullArgumentProvider")
    void fullPathMatch_nullArgument(ElementPath selector, ElementPath path, Class<? extends Throwable> expectedException, String description) {
        ElementSelector es = asElementSelector(selector);
        assertThrows(expectedException, () -> es.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullElementInSelectorProvider")
    void fullPathMatch_nullElementInSelector(ElementPath selector, ElementPath path, Class<? extends Throwable> expectedException, String description) {
        ElementSelector es = asElementSelector(selector);
        assertThrows(expectedException, () -> es.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullElementInPathProvider")
    void fullPathMatch_nullElementInPath(ElementPath selector, ElementPath path, Class<? extends Throwable> expectedException, String description) {
        ElementSelector es = asElementSelector(selector);
        assertThrows(expectedException, () -> es.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("pathSizeExceptionProvider")
    void fullPathMatch_pathSizeException(ElementPath selector, ElementPath path, Class<? extends Throwable> expectedException, String description) {
        ElementSelector es = asElementSelector(selector);
        assertThrows(expectedException, () -> es.fullPathMatch(path), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("selectorSizeExceptionProvider")
    void fullPathMatch_selectorSizeException(ElementPath selector, ElementPath path, Class<? extends Throwable> expectedException, String description) {
        ElementSelector es = asElementSelector(selector);
        assertThrows(expectedException, () -> es.fullPathMatch(path), description);
    }
}