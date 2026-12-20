package ch.qos.logback.core.joran.spi;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link ElementSelector#isContainedIn(ElementPath)}.
 */
@ExtendWith(MockitoExtension.class)
class ElementSelector_isContainedIn_Test {

    /**
     * Creates an {@link ElementSelector} whose {@code toStableString()} returns the
     * supplied {@code stableString}. If {@code stableString} is {@code null},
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
     * Creates an {@link ElementPath} whose {@code toStableString()} returns the
     * supplied {@code stableString}. If {@code stableString} is {@code null},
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
     * Normal (non‑exceptional) test data for {@link ElementSelector#isContainedIn}.
     */
    private static Stream<Arguments> provideIsContainedInCases() {
        return Stream.of(
                arguments("any", null, false),
                arguments("", "", true),
                arguments("", "a/b/c", true),
                arguments("a/b/c", "", false),
                arguments("a/b/c", "a/b/c", true),
                arguments("a/b", "a/b/c", true),
                arguments("c", "a/b/c", true),
                arguments("b", "a/b/c", true),
                arguments("x", "a/b/c", false),
                arguments("a/b/c/d", "a/b/c", false),
                arguments("a.b.c", "x a.b.c y", true),
                arguments("A", "a", false),
                arguments("αβ", "γ αβ δ", true),
                arguments("ab", "ababab", true),
                arguments("aba", "ababa", true),
                arguments(" ", "a b c", true),
                arguments("a/b/c", "a/b/c", true)
        );
    }

    /**
     * Test data that should provoke a {@link NullPointerException}.
     */
    private static Stream<Arguments> provideIsContainedInExceptionCases() {
        return Stream.of(
                arguments(null, "a/b/c"),
                arguments("a/b", null),
                arguments(null, null)
        );
    }

    @Test
    @DisplayName("isContainedIn returns false when argument is null")
    void shouldReturnFalseWhenArgumentIsNull() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.isContainedIn(null));
    }

    @Test
    @DisplayName("selector is contained when its stable string is a substring of the path")
    void shouldReturnTrueWhenSelectorIsSubstringOfPath() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("/x/a/b/c");
        assertTrue(selector.isContainedIn(path));
    }

    @Test
    @DisplayName("selector is not contained when its stable string is not a substring of the path")
    void shouldReturnFalseWhenSelectorNotSubstringOfPath() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/c");
        assertFalse(selector.isContainedIn(path));
    }

    @Test
    @DisplayName("case sensitivity – different case yields false")
    void shouldRespectCaseSensitivity() {
        ElementSelector selector = new ElementSelector("A/B");
        ElementPath path = new ElementPath("a/b");
        assertFalse(selector.isContainedIn(path));
    }

    @Test
    @DisplayName("empty selector is considered contained in any non‑null path")
    void emptySelectorIsAlwaysContained() {
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath("some/random/path");
        assertTrue(emptySelector.isContainedIn(anyPath));
    }

    @ParameterizedTest(name = "[{index}] selector=''{0}'', path=''{1}'', expected={2}")
    @MethodSource("provideIsContainedInCases")
    void testIsContainedIn(String selectorStableString, String pStableString, boolean expected) {
        ElementSelector selector = createSelector(selectorStableString);
        ElementPath path = pStableString == null ? null : createPath(pStableString);
        assertEquals(expected, selector.isContainedIn(path));
    }

    @ParameterizedTest(name = "[{index}] selectorStableString={0}, pStableString={1}")
    @MethodSource("provideIsContainedInExceptionCases")
    void testIsContainedInExceptions(String selectorStableString, String pStableString) {
        ElementSelector selector = createSelector(selectorStableString);
        ElementPath path = createPath(pStableString);
        assertThrows(NullPointerException.class, () -> selector.isContainedIn(path));
    }
}