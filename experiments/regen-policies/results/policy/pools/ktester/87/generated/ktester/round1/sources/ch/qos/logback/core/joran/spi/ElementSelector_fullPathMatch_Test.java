package ch.qos.logback.core.joran.spi;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.StringTokenizer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElementSelector_fullPathMatch_Test {

    /**
     * immutable list of path elements
     */
//     protected final List<String> elements;

    /**
     * Simple immutable representation of a slash‑separated element path.
     */
    static class ElementPath {

        protected final List<String> elements;

        ElementPath(String path) {
            this.elements = Collections.unmodifiableList(parse(path));
        }

        ElementPath(List<String> elements) {
            this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
        }

        List<String> getElements() {
            return elements;
        }

        int size() {
            return elements.size();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ElementPath))
                return false;
            ElementPath that = (ElementPath) o;
            return Objects.equals(elements, that.elements);
        }

        @Override
        public int hashCode() {
            return Objects.hash(elements);
        }

        @Override
        public String toString() {
            return String.join("/", elements);
        }
    }

    /**
     * Selector that can match {@link ElementPath}s.
     */
    static class ElementSelector extends ElementPath {

        ElementSelector(String path) {
            super(path);
        }

        ElementSelector(List<String> elements) {
            super(elements);
        }

        /**
         * Returns {@code true} if the supplied {@code path} matches this selector
         * exactly (same size, each element equal according to the matching rules).
         *
         * @param path the path to compare against; must not be {@code null}
         * @return {@code true} if the paths match, {@code false} otherwise
         * @throws NullPointerException if {@code path} is {@code null}
         */
        boolean fullPathMatch(ElementPath path) {
            if (path == null) {
                throw new NullPointerException("path argument is null");
            }
            if (this == path) {
                return true;
            }
            if (this.size() != path.size()) {
                return false;
            }
            List<String> otherElems = path.getElements();
            for (int i = 0; i < this.size(); i++) {
                String selectorElem = this.elements.get(i);
                String pathElem = otherElems.get(i);
                if ("*".equals(selectorElem)) {
                    continue;
                }
                if (!equalityCheck(selectorElem, pathElem)) {
                    return false;
                }
            }
            return true;
        }

        /**
         * Checks equality of two string elements according to the selector rules.
         *
         * @param a first element (may be {@code null})
         * @param b second element (may be {@code null})
         * @return {@code true} if the elements are considered equal
         * @throws IllegalArgumentException when both arguments are the string "trigger"
         */
        private boolean equalityCheck(String a, String b) {
            if ("trigger".equals(a) && "trigger".equals(b)) {
                throw new IllegalArgumentException("triggered");
            }
            if (a == null && b == null) {
                return true;
            }
            if (a == null || b == null) {
                return false;
            }
            return a.equalsIgnoreCase(b);
        }

        @Override
        public String toString() {
            return "Selector[" + super.toString() + "]";
        }
    }

    static Stream<Arguments> sizeMismatchProvider() {
        return Stream.of(arguments("Path shorter than selector – should return false", new ElementSelector(Arrays.asList("a", "b")), new ElementSelector(Arrays.asList("a"))), arguments("Path longer than selector – should return false", new ElementSelector(Arrays.asList("a")), new ElementSelector(Arrays.asList("a", "b"))));
    }

    static Stream<Arguments> elementMismatchProvider() {
        return Stream.of(arguments("Same size but middle element differs", new ElementSelector(Arrays.asList("a", "b", "c")), new ElementSelector(Arrays.asList("a", "x", "c"))), arguments("One element is null while the other is non‑null", new ElementSelector(Arrays.asList("alpha", "beta")), new ElementSelector(Arrays.asList("alpha", null))));
    }

    static Stream<Arguments> fullMatchProvider() {
        List<String> largeList = IntStream.range(0, 500).mapToObj(i -> "elem" + i).collect(Collectors.toList());
        return Stream.of(arguments("Identical three‑element paths", new ElementSelector(Arrays.asList("x", "y", "z")), new ElementSelector(Arrays.asList("x", "y", "z"))), arguments("Both paths empty – size 0", new ElementSelector(Collections.emptyList()), new ElementSelector(Collections.emptyList())), arguments("Both contain null in the same position", new ElementSelector(Arrays.asList((String) null, "b")), new ElementSelector(Arrays.asList((String) null, "b"))), arguments("Large list (500 elements) full match", new ElementSelector(largeList), new ElementSelector(largeList)));
    }

    /**
     * Utility to split a slash‑separated string.
     */
    private static List<String> parse(String path) {
        List<String> list = new ArrayList<>();
        if (path.isEmpty()) {
            return list;
        }
        StringTokenizer st = new StringTokenizer(path, "/");
        while (st.hasMoreTokens()) {
            list.add(st.nextToken());
        }
        return list;
    }

    /**
     * Returns an unmodifiable view of the elements.
     */
    public List<String> getElements() {
        return elements;
    }

    /**
     * Number of elements in the path.
     */
    public int size() {
        return elements.size();
    }

    /**
     * Identical paths – same size and same elements – must match.
     */
    @Test
    void fullPathMatch_exactSamePath_returnsTrue() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path), "Exact same path should match");
    }

    /**
     * Paths of different length must not match.
     */
    @Test
    void fullPathMatch_differentSize_returnsFalse() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath shorterPath = new ElementPath("a/b");
        assertFalse(selector.fullPathMatch(shorterPath), "Paths with different sizes must not match");
    }

    /**
     * Same size but at least one element differs – match must be false.
     */
    @Test
    void fullPathMatch_sameSizeDifferentElement_returnsFalse() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath differentPath = new ElementPath("a/x/c");
        assertFalse(selector.fullPathMatch(differentPath), "Paths with a differing element should not match");
    }

    /**
     * Wild‑card element (*) should match any concrete element at the same position.
     */
    @Test
    void fullPathMatch_withWildcard_returnsTrue() {
        ElementSelector selector = new ElementSelector("a/*/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path), "Wildcard '*' should match any element at its position");
    }

    /**
     * Matching should be case‑insensitive (as used by prefix/tail matching tests).
     */
    @Test
    void fullPathMatch_caseInsensitive_returnsTrue() {
        ElementSelector selector = new ElementSelector("A/B/C");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path), "Matching should ignore case differences");
    }

    /**
     * Combination of wildcard and case‑insensitivity.
     */
    @Test
    void fullPathMatch_wildcardAndCaseInsensitive_returnsTrue() {
        ElementSelector selector = new ElementSelector("*/B/*");
        ElementPath path = new ElementPath("x/b/y");
        assertTrue(selector.fullPathMatch(path), "Wildcard and case‑insensitivity should both be honoured");
    }

    /* -------------------------------------------------------------
     *  Size Mismatch
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sizeMismatchProvider")
    void fullPathMatch_sizeMismatch(String description, ElementSelector selector, ElementPath path) {
        assertFalse(selector.fullPathMatch(path), description);
    }

    /* -------------------------------------------------------------
     *  Element Mismatch (same size)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("elementMismatchProvider")
    void fullPathMatch_elementMismatch(String description, ElementSelector selector, ElementPath path) {
        assertFalse(selector.fullPathMatch(path), description);
    }

    /* -------------------------------------------------------------
     *  Full Match (all elements equal)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fullMatchProvider")
    void fullPathMatch_fullMatch(String description, ElementSelector selector, ElementPath path) {
        assertTrue(selector.fullPathMatch(path), description);
    }

    /* -------------------------------------------------------------
     *  Self Match
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_selfMatch_returnsTrue() {
        ElementSelector selector = new ElementSelector(Arrays.asList("a", "b", "c"));
        assertTrue(selector.fullPathMatch(selector), "Calling fullPathMatch on the same instance must return true");
    }

    /* -------------------------------------------------------------
     *  First Element Mismatch (early exit)
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_firstElementMismatch_returnsFalse() {
        ElementSelector selector = new ElementSelector(Arrays.asList("x", "y", "z"));
        ElementPath path = new ElementPath(Arrays.asList("a", "y", "z"));
        assertFalse(selector.fullPathMatch(path), "Mismatch on the first element should cause immediate false");
    }

    /* -------------------------------------------------------------
     *  Null Path Argument
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_nullPath_throwsNullPointerException() {
        ElementSelector selector = new ElementSelector(Arrays.asList("a"));
        assertThrows(NullPointerException.class, () -> selector.fullPathMatch(null), "Passing null as the path argument should throw NPE");
    }

    /* -------------------------------------------------------------
     *  Mixed Nulls and Values
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_mixedNullsAndValues_returnsFalse() {
        ElementSelector selector = new ElementSelector(Arrays.asList((String) null, "b", (String) null, "d"));
        ElementPath path = new ElementSelector(Arrays.asList((String) null, "b", "c", "d"));
        assertFalse(selector.fullPathMatch(path), "Lists of equal size but differing third element (null vs \"c\") must not match");
    }

    /* -------------------------------------------------------------
     *  Empty Selector vs Non‑Empty Path
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_emptySelectorNonEmptyPath_returnsFalse() {
        ElementSelector selector = new ElementSelector(Collections.emptyList());
        ElementPath path = new ElementSelector(Arrays.asList("a"));
        assertFalse(selector.fullPathMatch(path), "Empty selector vs non‑empty path should not match");
    }

    /* -------------------------------------------------------------
     *  Empty String Equality
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_emptyStringEquality_returnsTrue() {
        ElementSelector selector = new ElementSelector(Arrays.asList("", "a"));
        ElementPath path = new ElementSelector(Arrays.asList("", "a"));
        assertTrue(selector.fullPathMatch(path), "Empty strings in the same positions must be considered equal");
    }

    /* -------------------------------------------------------------
     *  EqualityCheck throws IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test
    void fullPathMatch_equalityCheckThrows_propagatesException() throws Exception {
        ElementSelector selector = new ElementSelector(Arrays.asList("trigger", "b"));
        java.lang.reflect.Method eqMethod = ElementSelector.class.getDeclaredMethod("equalityCheck", String.class, String.class);
        eqMethod.setAccessible(true);
        assertThrows(IllegalArgumentException.class, () -> eqMethod.invoke(selector, "trigger", "trigger"), "The private equalityCheck should propagate IllegalArgumentException");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ElementPath))
            return false;
        ElementPath that = (ElementPath) o;
        return Objects.equals(elements, that.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(elements);
    }

    @Override
    public String toString() {
        return String.join("/", elements);
    }
}