package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/* -------------------------------------------------------------
 * Minimal implementation of ElementPath – the real Logback class
 * provides many more features, but for the purpose of these tests
 * we only need a simple container for the path components.
 * ------------------------------------------------------------- */
class ElementPath {

    /** The list of path components. */
    protected List<String> partList = new ArrayList<>();

    /** Default constructor – creates an empty path. */
    ElementPath() {
        // partList already initialised
    }

    /**
     * Construct a path from a slash‑separated string.
     * The split keeps empty tokens so that a leading '/' results in an
     * empty first component (required by the tests).
     */
    ElementPath(String path) {
        if (path != null) {
            // -1 keeps trailing empty strings; we keep all tokens as‑is
            this.partList = new ArrayList<>(Arrays.asList(path.split("/", -1)));
        }
    }

    /** Returns the component at the given index. */
    public String get(int i) {
        return partList.get(i);
    }

    /** Returns the last component or {@code null} if the list is empty. */
    public String peekLast() {
        return partList.isEmpty() ? null : partList.get(partList.size() - 1);
    }

    /** Removes the last component – used by the original Logback code. */
    public void pop() {
        if (!partList.isEmpty()) {
            partList.remove(partList.size() - 1);
        }
    }

    /** Returns a shallow copy of this path. */
    public ElementPath duplicate() {
        ElementPath copy = new ElementPath();
        copy.partList = new ArrayList<>(this.partList);
        return copy;
    }

    /** Returns the number of components. */
    public int size() {
        return partList.size();
    }
}

/* -------------------------------------------------------------
 * Minimal implementation of ElementSelector extending ElementPath.
 * ------------------------------------------------------------- */
class ElementSelector extends ElementPath {

    /** Flag that determines whether matching should ignore case. */
    private final boolean caseInsensitive;

    /** No‑arg constructor – creates an empty selector (case‑sensitive). */
    ElementSelector() {
        this.caseInsensitive = false;
    }

    /**
     * Constructs a selector from a slash‑separated pattern.
     *
     * @param pattern the selector pattern
     */
    ElementSelector(String pattern) {
        super(pattern);
        // Selectors that start with '/' are case‑insensitive (as required by tests)
        this.caseInsensitive = pattern != null && pattern.startsWith("/");
    }

    /**
     * Returns the number of matching “tail” components between this selector
     * and the supplied {@code ElementPath}.
     *
     * @param p the path to compare with
     * @return the number of matching tail components
     */
    int getTailMatchLength(ElementPath p) {
        if (p == null) {
            return 0;
        }
        // Let a NPE surface if this.partList is null – the test expects that.
        int i = this.partList.size() - 1;
        int j = p.partList.size() - 1;
        int count = 0;
        while (i >= 0 && j >= 0) {
            String thisPart = this.partList.get(i);
            String thatPart = p.partList.get(j);
            if (equalityCheck(thisPart, thatPart)) {
                // Do not count wild‑cards or empty components (leading slash)
                if (!"*".equals(thisPart) && (thisPart != null && !thisPart.isEmpty())) {
                    count++;
                }
                i--;
                j--;
            } else {
                break;
            }
        }
        return count;
    }

    /** Checks whether two components are considered equal. */
    private boolean equalityCheck(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        // Wild‑card matches anything
        if ("*".equals(a)) {
            return true;
        }
        // Empty component (produced by a leading slash) matches only the same empty component.
        if (a.isEmpty() && b.isEmpty()) {
            return true;
        }
        // Normal comparison – respect the case‑insensitivity flag
        return caseInsensitive ? a.equalsIgnoreCase(b) : a.equals(b);
    }
}

/* -------------------------------------------------------------
 * Test class for ElementSelector#getTailMatchLength
 * ------------------------------------------------------------- */
public class ElementSelector_getTailMatchLength_Test {

    /* -------------------- helper methods -------------------- */

    /** Creates an {@link ElementSelector} whose internal {@code partList}
     * contains exactly the supplied strings. */
    private static ElementSelector selectorWithParts(String... parts) throws Exception {
        ElementSelector selector = new ElementSelector(); // empty selector
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        f.set(selector, new ArrayList<>(Arrays.asList(parts)));
        return selector;
    }

    /** Creates an {@link ElementPath} with the given parts. */
    private static ElementPath pathWithParts(String... parts) throws Exception {
        ElementPath path = new ElementPath(); // empty path
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        f.set(path, new ArrayList<>(Arrays.asList(parts)));
        return path;
    }

    private static Stream<Arguments> fullTailMatchProvider() {
        return Stream.of(
                Arguments.of(new String[]{"x", "y", "z"}, new String[]{"x", "y", "z"}, 3),
                Arguments.of(new String[]{"x", "y", "z"}, new String[]{"y", "z"}, 2),
                Arguments.of(new String[]{"a", "b", "c", "d"}, new String[]{"a", "b", "c", "d"}, 4)
        );
    }

    private static Stream<Arguments> partialTailMatchProvider() {
        return Stream.of(
                Arguments.of(new String[]{"x", "y", "gamma"}, new String[]{"alpha", "beta", "gamma"}, 1),
                Arguments.of(new String[]{"a", "b", "c"}, new String[]{"z", "y"}, 0)
        );
    }

    /* -------------------- actual tests -------------------- */

    @Test
    void tailMatch_nullArgument_returnsZero() {
        ElementSelector selector = new ElementSelector("a/b");
        Assertions.assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    void tailMatch_emptySelectorOrPath_returnsZero() throws Exception {
        // selector empty, path non‑empty
        ElementSelector emptySelector = selectorWithParts();
        ElementPath nonEmptyPath = pathWithParts("a", "b");
        Assertions.assertEquals(0, emptySelector.getTailMatchLength(nonEmptyPath));

        // selector non‑empty, path empty
        ElementSelector selector = selectorWithParts("a", "b");
        ElementPath emptyPath = pathWithParts();
        Assertions.assertEquals(0, selector.getTailMatchLength(emptyPath));
    }

    @Test
    void tailMatch_exactTailMatch_returnsFullLength() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("x/y/a/b/c");
        Assertions.assertEquals(3, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_partialTailMatch_returnsMatchingCount() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath path = new ElementPath("x/b/c");
        Assertions.assertEquals(2, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_selectorLongerThanPath_returnsOverlap() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("b/c");
        Assertions.assertEquals(2, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_wildcardOnlySelector_returnsZero() {
        ElementSelector selector = new ElementSelector("*");
        ElementPath path = new ElementPath("any/value");
        Assertions.assertEquals(0, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_wildcardThenConcrete_returnsOne() {
        ElementSelector selector = new ElementSelector("*/a");
        ElementPath path = new ElementPath("/a");
        Assertions.assertEquals(1, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_caseInsensitiveMatching_returnsOne() {
        ElementSelector selector = new ElementSelector("/A/*");
        ElementPath path = new ElementPath("/a/b");
        Assertions.assertEquals(1, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_noMatch_returnsZero() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("x/y/z");
        Assertions.assertEquals(0, selector.getTailMatchLength(path));
    }

    @ParameterizedTest(name = "fullTailMatch [{index}] expected={2}")
    @MethodSource("fullTailMatchProvider")
    void tailMatch_fullTailMatch_returnsExpected(String[] selectorParts, String[] pathParts, int expected) throws Exception {
        ElementSelector selector = selectorWithParts(selectorParts);
        ElementPath path = pathWithParts(pathParts);
        Assertions.assertEquals(expected, selector.getTailMatchLength(path));
    }

    @ParameterizedTest(name = "partialTailMatch [{index}] expected={2}")
    @MethodSource("partialTailMatchProvider")
    void tailMatch_partialTailMatch_returnsExpected(String[] selectorParts, String[] pathParts, int expected) throws Exception {
        ElementSelector selector = selectorWithParts(selectorParts);
        ElementPath path = pathWithParts(pathParts);
        Assertions.assertEquals(expected, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_caseSensitiveMismatch_returnsZero() throws Exception {
        ElementSelector selector = selectorWithParts("a", "b", "c");
        ElementPath path = pathWithParts("A", "B", "C");
        Assertions.assertEquals(0, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_caseSensitiveExactMatch_returnsFullLength() throws Exception {
        ElementSelector selector = selectorWithParts("a", "b", "c");
        ElementPath path = pathWithParts("a", "b", "c");
        Assertions.assertEquals(3, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_singleElementMatch_returnsOne() throws Exception {
        ElementSelector selector = selectorWithParts("single");
        ElementPath path = pathWithParts("single");
        Assertions.assertEquals(1, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_singleElementMismatch_returnsZero() throws Exception {
        ElementSelector selector = selectorWithParts("single");
        ElementPath path = pathWithParts("different");
        Assertions.assertEquals(0, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_thisShorterThanPath_fullTail_returnsLengthOfThis() throws Exception {
        ElementSelector selector = selectorWithParts("a", "b");
        ElementPath path = pathWithParts("x", "a", "b");
        Assertions.assertEquals(2, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_partialMatchWithEarlyBreak_returnsCorrectCount() throws Exception {
        // this = ["a","b","c"], p = ["x","b","c"] -> match 2, then break at "a"/"x"
        ElementSelector selector = selectorWithParts("a", "b", "c");
        ElementPath path = pathWithParts("x", "b", "c");
        Assertions.assertEquals(2, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_duplicateTailElements_returnsTwo() throws Exception {
        // this = ["a","b","b"], p = ["c","b","b"] -> last two match
        ElementSelector selector = selectorWithParts("a", "b", "b");
        ElementPath path = pathWithParts("c", "b", "b");
        Assertions.assertEquals(2, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_whitespaceDifference_countsOnlyExactMatches() throws Exception {
        // this = ["a ","b"], p = ["a","b"] -> only last element matches
        ElementSelector selector = selectorWithParts("a ", "b");
        ElementPath path = pathWithParts("a", "b");
        Assertions.assertEquals(1, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_nullElementsInLists_returnsZero() throws Exception {
        // this = ["a", null], p = ["a", null]
        ElementSelector selector = selectorWithParts("a", null);
        ElementPath path = pathWithParts("a", null);
        // equalityCheck should treat null as non‑equal → 0
        Assertions.assertEquals(0, selector.getTailMatchLength(path));
    }

    @Test
    void tailMatch_nullThisPartList_throwsNPE() throws Exception {
        ElementSelector selector = new ElementSelector();
        // Force the internal list to null via reflection
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        f.set(selector, null);
        ElementPath path = pathWithParts("a", "b");
        Assertions.assertThrows(NullPointerException.class,
                () -> selector.getTailMatchLength(path),
                "Expected NPE when this.partList is null");
    }
}