package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ElementSelector_isContainedIn_Test {

    /**
     * Creates an {@link ElementSelector} whose {@code toStableString()} returns
     * the supplied {@code stableString}.  If {@code stableString} is {@code null},
     * reflection is used to set the internal field to {@code null}.
     */
    private static ElementSelector createSelector(String stableString) {
        // The public constructor expects a non‑null argument; we pass an empty
        // string when we intend to replace the value later via reflection.
        ElementSelector selector = new ElementSelector(stableString == null ? "" : stableString);
        if (stableString == null) {
            setStableString(selector, null);
        }
        return selector;
    }

    /**
     * Creates an {@link ElementPath} whose {@code toStableString()} returns
     * the supplied {@code stableString}.  If {@code stableString} is {@code null},
     * reflection is used to set the internal field to {@code null}.
     */
    private static ElementPath createPath(String stableString) {
        ElementPath path = new ElementPath(stableString == null ? "" : stableString);
        if (stableString == null) {
            setStableString(path, null);
        }
        return path;
    }

    /**
     * Uses reflection to set the private {@code stableString} field (the name used
     * in the actual Logback source) to the desired value.
     */
    private static void setStableString(Object target, String value) {
        try {
            // The field is declared in the superclass {@code ElementPath}.
            Field f = ElementPath.class.getDeclaredField("stableString");
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to inject stableString via reflection", e);
        }
    }

    /**
     * Test data for the normal (non‑exceptional) behaviour of
     * {@link ElementSelector#isContainedIn(ElementPath)}.
     *
     * Each row corresponds to one entry from the supplied JSON under the
     * {@code testIsContainedIn} group.
     */
    private static Stream<Arguments> provideIsContainedInCases() {
        return // selector, path, expected
        Stream.// selector, path, expected
        of(// null argument
        // both empty
        arguments("any", null, false), // empty selector, non‑empty path
        arguments("", "", true), // non‑empty selector, empty path
        arguments("", "a/b/c", true), // exact match
        arguments("a/b/c", "", false), // prefix
        arguments("a/b/c", "a/b/c", true), // suffix
        arguments("a/b", "a/b/c", true), // middle occurrence
        arguments("c", "a/b/c", true), // not present
        arguments("b", "a/b/c", true), // selector longer than path
        arguments("x", "a/b/c", false), // dots with surrounding chars
        arguments("a/b/c/d", "a/b/c", false), // case‑sensitivity
        arguments("a.b.c", "x a.b.c y", true), // Unicode handling
        arguments("A", "a", false), // repeated pattern
        arguments("αβ", "γ αβ δ", true), // overlapping occurrence
        arguments("ab", "ababab", true), // single space
        arguments("aba", "ababa", true), // same object (reference equality)
        arguments(" ", "a b c", true), arguments("a/b/c", "a/b/c", true));
    }

    /**
     * Test data that should provoke a {@link NullPointerException}.
     *
     * The JSON under {@code testIsContainedInExceptions} defines three cases:
     * <ul>
     *   <li>selector stable string is {@code null}</li>
     *   <li>path stable string is {@code null}</li>
     *   <li>both are {@code null}</li>
     * </ul>
     */
    private static Stream<Arguments> provideIsContainedInExceptionCases() {
        return // selector's stable string null
        Stream.// selector's stable string null
        of(// path's stable string null (path itself non‑null)
        arguments(null, "a/b/c"), // both stable strings null (both objects non‑null)
        arguments("a/b", null), arguments(null, null));
    }

    @Test
    @DisplayName("isContainedIn returns false when argument is null")
    void shouldReturnFalseWhenArgumentIsNull() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.isContainedIn(null), "isContainedIn should return false for a null argument");
    }

    @Test
    @DisplayName("selector is contained when its stable string is a substring of the path")
    void shouldReturnTrueWhenSelectorIsSubstringOfPath() {
        // selector: "a/b"
        ElementSelector selector = new ElementSelector("a/b");
        // path: "/x/a/b/c"
        ElementPath path = new ElementPath("/x/a/b/c");
        assertTrue(selector.isContainedIn(path), "Selector \"a/b\" should be reported as contained in \"/x/a/b/c\"");
    }

    @Test
    @DisplayName("selector is not contained when its stable string is not a substring of the path")
    void shouldReturnFalseWhenSelectorNotSubstringOfPath() {
        ElementSelector selector = new ElementSelector("a/b");
        // does not contain "a/b"
        ElementPath path = new ElementPath("a/c");
        assertFalse(selector.isContainedIn(path), "Selector \"a/b\" should not be reported as contained in \"a/c\"");
    }

    @Test
    @DisplayName("case sensitivity – different case yields false")
    void shouldRespectCaseSensitivity() {
        ElementSelector selector = new ElementSelector("A/B");
        // lower‑case version
        ElementPath path = new ElementPath("a/b");
        assertFalse(selector.isContainedIn(path), "Selector \"A/B\" should not match lower‑case path \"a/b\" if case‑sensitive");
    }

    @Test
    @DisplayName("empty selector is considered contained in any non‑null path")
    void emptySelectorIsAlwaysContained() {
        // An empty selector is created by passing an empty string.
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath("some/random/path");
        assertTrue(emptySelector.isContainedIn(anyPath), "An empty selector should be considered contained in any non‑null path");
    }

    @ParameterizedTest(name = "[{index}] selector=''{0}'', path=''{1}'', expected={2}")
    @MethodSource("provideIsContainedInCases")
    void testIsContainedIn(String selectorStableString, String pStableString, boolean expected) {
        ElementSelector selector = createSelector(selectorStableString);
        ElementPath path = pStableString == null ? null : createPath(pStableString);
        assertEquals(expected, selector.isContainedIn(path), () -> String.format("Selector \"%s\" vs Path \"%s\" – expected %s", selectorStableString, pStableString, expected));
    }

    @ParameterizedTest(name = "[{index}] selectorStableString={0}, pStableString={1}")
    @MethodSource("provideIsContainedInExceptionCases")
    void testIsContainedInExceptions(String selectorStableString, String pStableString) {
        ElementSelector selector = createSelector(selectorStableString);
        // path is never null here – we need a non‑null instance
        ElementPath path = createPath(pStableString);
        assertThrows(NullPointerException.class, () -> selector.isContainedIn(path), () -> String.format("Expected NPE for selectorStableString=%s, pStableString=%s", selectorStableString, pStableString));
    }
}
