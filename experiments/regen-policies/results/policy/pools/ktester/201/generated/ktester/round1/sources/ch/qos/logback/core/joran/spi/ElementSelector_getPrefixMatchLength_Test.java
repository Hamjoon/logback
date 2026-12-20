package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementSelector_getPrefixMatchLength_Test {

    /**
     * Creates an {@link ElementSelector} and injects the supplied {@code partList}
     * via reflection.  This allows us to build selectors without relying on the
     * string‑parsing constructor.
     */
    private static ElementSelector selectorWithParts(List<String> parts) throws Exception {
        // default ctor creates empty partList
        ElementSelector selector = new ElementSelector();
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        if (parts == null) {
            f.set(selector, null);
        } else {
            // ElementPath expects an ArrayList internally
            f.set(selector, new ArrayList<>(parts));
        }
        return selector;
    }

    /**
     * Creates an {@link ElementPath} and injects the supplied {@code partList}
     * via reflection.
     */
    private static ElementPath pathWithParts(List<String> parts) throws Exception {
        // default ctor creates empty partList
        ElementPath path = new ElementPath();
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        if (parts == null) {
            f.set(path, null);
        } else {
            f.set(path, new ArrayList<>(parts));
        }
        return path;
    }

    /**
     * Supplies arguments for all groups defined in the JSON specification.
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>description – used as the test name</li>
     *   <li>selector part list (may be {@code null})</li>
     *   <li>path part list (may be {@code null})</li>
     *   <li>expected result – either an {@code int} or the {@code Class} of an
     *       expected exception</li>
     * </ul>
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// NullArgument
        Arguments.of("NullArgument – p is null", // selector parts
        List.of("a", "b", "c"), // p == null
        null, 0), // EmptyPartLists
        Arguments.of("Empty selector, non‑empty path", List.of(), List.of("x"), 0), Arguments.of("Non‑empty selector, empty path", List.of("x"), List.of(), 0), Arguments.of("Both empty", List.of(), List.of(), 0), // FullPrefixMatch_SameLength
        Arguments.of("Exact match, same length", List.of("a", "b", "c"), List.of("a", "b", "c"), 3), // FullPrefixMatch_LeftShorter
        Arguments.of("Selector shorter, full prefix match", List.of("a", "b"), List.of("a", "b", "c", "d"), 2), // FullPrefixMatch_RightShorter
        Arguments.of("Path shorter, full prefix match", List.of("a", "b", "c", "d"), List.of("a", "b", "c"), 3), // PartialPrefixMatch_BreakEarly
        Arguments.of("Partial match, break on second element", List.of("a", "x", "c"), List.of("a", "b", "c"), 1), // NoMatchAtFirstElement
        Arguments.of("No match at first element", List.of("z", "b", "c"), List.of("a", "b", "c"), 0), // NullSelectorPartList – expect NPE
        Arguments.of("Null selector partList – NPE expected", null, List.of("a", "b"), NullPointerException.class));
    }

    @Test
    void whenArgumentIsNull_thenReturnZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null), "Prefix match length with a null argument must be 0");
    }

    @Test
    void whenBothSelectorAndPathAreEmpty_thenReturnZero() {
        // no parts
        ElementSelector emptySelector = new ElementSelector();
        // no parts
        ElementPath emptyPath = new ElementPath();
        assertEquals(0, emptySelector.getPrefixMatchLength(emptyPath));
    }

    @Test
    void whenSelectorIsEmpty_andPathIsNot_thenReturnZero() {
        // no parts
        ElementSelector emptySelector = new ElementSelector();
        ElementPath path = new ElementPath("/a/b");
        assertEquals(0, emptySelector.getPrefixMatchLength(path));
    }

    @Test
    void whenPathIsEmpty_andSelectorIsNot_thenReturnZero() {
        ElementSelector selector = new ElementSelector("/a/b");
        // no parts
        ElementPath emptyPath = new ElementPath();
        assertEquals(0, selector.getPrefixMatchLength(emptyPath));
    }

    @Test
    void exactPrefixMatchWholePath() {
        ElementPath path = new ElementPath("/a/b");
        ElementSelector selector = new ElementSelector("/a/b");
        // Both have the same length → full match
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void exactPrefixMatchPartial() {
        ElementPath path = new ElementPath("/a/b/c/d");
        ElementSelector selector = new ElementSelector("/a/b");
        // selector is shorter; both first two parts match
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void caseInsensitiveMatch() {
        ElementPath path = new ElementPath("/A/B");
        ElementSelector selector = new ElementSelector("/a/b");
        // Matching should be case‑insensitive according to library semantics
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void mismatchAtFirstElement() {
        ElementPath path = new ElementPath("/x/y");
        ElementSelector selector = new ElementSelector("/a/b");
        // No leading part matches
        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @Test
    void wildcardDoesNotIncreaseMatchLength() {
        // This mirrors the behaviour asserted in the original test suite:
        // a selector ending with a wildcard does *not* count the wildcard
        // as a matching prefix element.
        ElementPath path = new ElementPath("/a/b");
        ElementSelector selector = new ElementSelector("/a/*");
        assertEquals(1, selector.getPrefixMatchLength(path));
    }

    @Test
    void wildcardAtFirstPositionDoesNotMatch() {
        ElementPath path = new ElementPath("/a/b");
        ElementSelector selector = new ElementSelector("/*");
        // The first element is a wildcard, which does not contribute to the
        // prefix match length according to the library's semantics.
        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @Test
    void selectorLongerThanPathStopsAtPathLength() {
        ElementPath path = new ElementPath("/a");
        ElementSelector selector = new ElementSelector("/a/b/c");
        // Only one element can be compared because the path is shorter
        assertEquals(1, selector.getPrefixMatchLength(path));
    }

    @Test
    void mixedWildcardAndLiteralParts() {
        ElementPath path = new ElementPath("/x/y/z");
        ElementSelector selector = new ElementSelector("/x/*/z");
        // First part matches, second part is a wildcard (does not count),
        // third part matches → total 2 matching literal parts.
        assertEquals(2, selector.getPrefixMatchLength(selector));
        // Actually we need to compare selector with the *path*:
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestCases")
    void parameterisedPrefixMatchTests(String description, List<String> selectorParts, List<String> pathParts, Object expected) throws Exception {
        // Build selector and path according to the supplied part lists.
        ElementSelector selector = selectorWithParts(selectorParts);
        ElementPath path = pathParts == null ? null : pathWithParts(pathParts);
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception (currently only NullPointerException)
            assertThrows((Class<? extends Throwable>) expected, () -> selector.getPrefixMatchLength(path), description);
        } else {
            int expectedInt = (int) expected;
            int actual = selector.getPrefixMatchLength(path);
            assertEquals(expectedInt, actual, description);
        }
    }
}
