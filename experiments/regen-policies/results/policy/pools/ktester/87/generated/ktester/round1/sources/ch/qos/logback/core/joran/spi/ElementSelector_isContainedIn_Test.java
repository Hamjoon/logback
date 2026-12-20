package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementSelector_isContainedIn_Test {

    /**
     * {@link ElementSelector} whose {@code toStableString()} returns {@code null}.
     */
    private static final class NullStableSelector extends ElementSelector {

        NullStableSelector() {
            // empty selector
            super();
        }

        @Override
        public String toStableString() {
            return null;
        }
    }

    /**
     * {@link ElementPath} whose {@code toStableString()} returns {@code null}.
     */
    private static final class NullStablePath extends ElementPath {

        NullStablePath() {
            super();
        }

        @Override
        public String toStableString() {
            return null;
        }
    }

    /**
     * {@link ElementPath} whose {@code toStableString()} throws a {@link RuntimeException}.
     */
    private static final class ExceptionThrowingPath extends ElementPath {

        ExceptionThrowingPath() {
            super();
        }

        @Override
        public String toStableString() {
            throw new IllegalStateException("forced exception from path");
        }
    }

    /**
     * {@link ElementSelector} whose {@code toStableString()} throws a {@link RuntimeException}.
     */
    private static final class ExceptionThrowingSelector extends ElementSelector {

        ExceptionThrowingSelector() {
            super();
        }

        @Override
        public String toStableString() {
            throw new IllegalArgumentException("forced exception from selector");
        }
    }

    private static Stream<Arguments> positivePrefixProvider() {
        return Stream.of(Arguments.of("a/b", "a/b/c"), Arguments.of("root/child", "root/child/grandchild"));
    }

    private static Stream<Arguments> negativeContainmentProvider() {
        return Stream.of(// suffix / mixed order
        Arguments.of("a/b", "c/b/a"), // argument shorter
        Arguments.of("root/child", "root"), // completely unrelated
        Arguments.of("a/b", "xyz"));
    }

    /**
     * When the argument is {@code null} the method must return {@code false}
     * irrespective of the selector's own state.
     */
    @Test
    void whenArgumentIsNull_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.isContainedIn(null), "isContainedIn(null) should return false");
    }

    /**
     * A selector whose stable string appears somewhere inside the path's stable
     * string must be reported as contained.
     */
    @Test
    void whenSelectorIsContainedInPath_thenReturnsTrue() {
        // selector = "a/b"
        ElementSelector selector = new ElementSelector("a/b");
        // path = "x/a/b/c"  → stable string "x/a/b/c"
        ElementPath path = new ElementPath("x/a/b/c");
        assertTrue(selector.isContainedIn(path), "Selector \"a/b\" should be contained in path \"x/a/b/c\"");
    }

    /**
     * When the selector's stable string is not a substring of the path's stable
     * string the method must return {@code false}.
     */
    @Test
    void whenSelectorIsNotContainedInPath_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/c/d");
        assertFalse(selector.isContainedIn(path), "Selector \"a/b\" should NOT be contained in path \"a/c/d\"");
    }

    /**
     * Verify that the containment check is case‑sensitive (the implementation
     * delegates to {@link String#contains} which is case‑sensitive).
     */
    @Test
    void whenCaseDiffers_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("A/B");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.isContainedIn(path), "Containment should be case‑sensitive; \"A/B\" is not in \"a/b/c\"");
    }

    /**
     * An empty selector (created with the no‑arg constructor) yields an empty
     * stable string. An empty string is considered to be contained in any
     * non‑null path, therefore the method should return {@code true}.
     */
    @Test
    void whenSelectorIsEmpty_thenReturnsTrueForNonNullPath() {
        // no parts
        ElementSelector emptySelector = new ElementSelector();
        ElementPath anyPath = new ElementPath("anything");
        assertTrue(emptySelector.isContainedIn(anyPath), "An empty selector should be considered contained in any non‑null path");
    }

    /**
     * Positive containment where the selector appears as a prefix of the path.
     */
    @ParameterizedTest(name = "[{index}] selector=\"{0}\" path=\"{1}\" → true")
    @MethodSource("positivePrefixProvider")
    void whenSelectorIsPrefixOfPath_thenReturnsTrue(String selectorStr, String pathStr) {
        ElementSelector selector = new ElementSelector(selectorStr);
        ElementPath path = new ElementPath(pathStr);
        assertTrue(selector.isContainedIn(path), () -> String.format("Selector \"%s\" should be contained in path \"%s\"", selectorStr, pathStr));
    }

    /**
     * Positive containment when selector and argument have identical stable strings.
     */
    @Test
    void whenSelectorEqualsPath_thenReturnsTrue() {
        ElementSelector selector = new ElementSelector("singleNode");
        ElementPath path = new ElementPath("singleNode");
        assertTrue(selector.isContainedIn(path), "Identical selector and path should result in true");
    }

    /**
     * Negative containment – selector is not a substring of the argument.
     */
    @ParameterizedTest(name = "[{index}] selector=\"{0}\" path=\"{1}\" → false")
    @MethodSource("negativeContainmentProvider")
    void whenSelectorNotContainedInPath_thenReturnsFalse(String selectorStr, String pathStr) {
        ElementSelector selector = new ElementSelector(selectorStr);
        ElementPath path = new ElementPath(pathStr);
        assertFalse(selector.isContainedIn(path), () -> String.format("Selector \"%s\" must NOT be contained in \"%s\"", selectorStr, pathStr));
    }

    /**
     * Sub‑string containment that does not respect path segment boundaries.
     * The implementation uses {@link String#contains}, therefore any substring
     * match yields {@code true}.
     */
    @Test
    void whenSubstringMatchesButNotWholeSegment_thenReturnsTrue() {
        // selector's stable string will be "bcd" (constructed via "bcd")
        ElementSelector selector = new ElementSelector("bcd");
        ElementPath path = new ElementPath("abcde");
        assertTrue(selector.isContainedIn(path), "\"bcd\" is a substring of \"abcde\" → should return true");
    }

    /**
     * Sub‑string does not match at all.
     */
    @Test
    void whenNoSubstringMatch_thenReturnsFalse() {
        ElementSelector selector = new ElementSelector("bcd");
        ElementPath path = new ElementPath("xyz");
        assertFalse(selector.isContainedIn(path), "\"bcd\" is not a substring of \"xyz\" → should return false");
    }

    /**
     * The selector's {@code toStableString()} returns {@code null}.
     * The subsequent call to {@code String.contains} triggers a {@link NullPointerException}.
     */
    @Test
    void whenSelectorStableStringIsNull_thenThrowsNPE() {
        ElementSelector selector = new NullStableSelector();
        ElementPath anyPath = new ElementPath("any");
        assertThrows(NullPointerException.class, () -> selector.isContainedIn(anyPath), "Null stable string from selector must cause NPE");
    }

    /**
     * The argument's {@code toStableString()} returns {@code null}.
     * The method attempts to invoke {@code contains} on a {@code null} reference,
     * resulting in a {@link NullPointerException}.
     */
    @Test
    void whenArgumentStableStringIsNull_thenThrowsNPE() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath nullPath = new NullStablePath();
        assertThrows(NullPointerException.class, () -> selector.isContainedIn(nullPath), "Null stable string from argument must cause NPE");
    }

    /**
     * The argument's {@code toStableString()} throws a {@link RuntimeException}.
     * The exception should propagate unchanged.
     */
    @Test
    void whenArgumentThrowsRuntimeException_thenPropagates() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath badPath = new ExceptionThrowingPath();
        assertThrows(IllegalStateException.class, () -> selector.isContainedIn(badPath), "RuntimeException from argument should propagate");
    }

    /**
     * The selector's {@code toStableString()} throws a {@link RuntimeException}.
     * The exception should propagate unchanged.
     */
    @Test
    void whenSelectorThrowsRuntimeException_thenPropagates() {
        ElementSelector selector = new ExceptionThrowingSelector();
        ElementPath path = new ElementPath("valid");
        assertThrows(IllegalArgumentException.class, () -> selector.isContainedIn(path), "RuntimeException from selector should propagate");
    }
}
