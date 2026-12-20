package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ElementPath_peekLast_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private ElementPath elementPath;

    // -------------------------------------------------------------------------
    static class TestHelper {

        private static ElementPath currentInstance;

        /**
         * Called from a parameterised test's setup {@code Runnable} to replace the
         * {@code elementPath} field with a freshly prepared instance.
         */
        static void replaceInstance(ElementPath newInstance) {
            // Simply store the prepared instance; the test method will retrieve it.
            currentInstance = newInstance;
        }

        static ElementPath getInstance() {
            return currentInstance;
        }

        /**
         * Reset the stored instance between tests.
         */
        static void clear() {
            currentInstance = null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so the internal list starts empty.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the static helper so it does not leak state between tests.
        TestHelper.clear();
        elementPath = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> nonEmptyListProvider() {
        return Stream.of(arguments("Three pushes, expect last element 'leaf'", (Runnable) () -> {
            ElementPath ep = new ElementPath();
            ep.push("root");
            ep.push("child");
            ep.push("leaf");
            // replace the test instance with the prepared one
            TestHelper.replaceInstance(ep);
        }, "leaf"), arguments("Push 'first','second', peek, pop, peek again → expect 'first'", (Runnable) () -> {
            ElementPath ep = new ElementPath();
            ep.push("first");
            ep.push("second");
            // first peek (ignored, just to mimic the described flow)
            ep.peekLast();
            // remove "second"
            ep.pop();
            // replace the test instance with the prepared one
            TestHelper.replaceInstance(ep);
        }, "first"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> emptyListProvider() {
        return Stream.of(arguments("Freshly created ElementPath should return null", (Runnable) () -> {
            // No action needed – elementPath is already empty
        }), arguments("Push then pop leaving list empty again should return null", (Runnable) () -> {
            ElementPath ep = new ElementPath();
            ep.push("temp");
            ep.pop();
            TestHelper.replaceInstance(ep);
        }));
    }

    @Test
    void peekLast_returnsLastElement_whenListIsNotEmpty() {
        // given
        elementPath.push("alpha");
        elementPath.push("beta");
        elementPath.push("gamma");
        // when
        String last = elementPath.peekLast();
        // then
        assertEquals("gamma", last, "peekLast should return the most recently pushed element");
    }

    @Test
    void peekLast_returnsNull_whenListIsEmpty() {
        // given – elementPath is freshly created and therefore empty
        // when
        String last = elementPath.peekLast();
        // then
        assertNull(last, "peekLast should return null when the path is empty");
    }

    @Test
    void peekLast_behavesCorrectly_withStringConstructor() {
        // given a path string containing several parts
        ElementPath fromString = new ElementPath("one/two/three");
        // when
        String last = fromString.peekLast();
        // then
        assertEquals("three", last);
    }

    @Test
    void peekLast_returnsNull_forNullOrEmptyStringConstructor() {
        // given a null string
        ElementPath fromNull = new ElementPath((String) null);
        // and an empty string (which yields no parts)
        ElementPath fromEmpty = new ElementPath("");
        // when / then
        assertNull(fromNull.peekLast(), "peekLast should be null for a null constructor argument");
        assertNull(fromEmpty.peekLast(), "peekLast should be null for an empty constructor argument");
    }

    /**
     * Group: peekLast - non‑empty list
     *
     * Two scenarios:
     * 1. three pushes → last element is "leaf"
     * 2. push "first", "second", peek, pop, peek again → "first"
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonEmptyListProvider")
    void peekLast_nonEmptyList(String description, Runnable setup, String expected) {
        // given – the setup runnable prepares the ElementPath state
        setup.run();
        // Use the possibly‑replaced instance
        ElementPath ep = TestHelper.getInstance() != null ? TestHelper.getInstance() : elementPath;
        // when
        String actual = ep.peekLast();
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Group: peekLast - empty list
     *
     * Two scenarios:
     * 1. freshly created (no pushes)
     * 2. push then pop leaving the list empty again
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyListProvider")
    void peekLast_emptyList(String description, Runnable setup) {
        // given – the setup runnable prepares the ElementPath state
        setup.run();
        ElementPath ep = TestHelper.getInstance() != null ? TestHelper.getInstance() : elementPath;
        // when
        String actual = ep.peekLast();
        // then
        assertNull(actual, description);
    }

    /**
     * Group: peekLast - single element
     */
    @Test
    void peekLast_singleElement() {
        // given
        elementPath.push("only");
        // when
        String actual = elementPath.peekLast();
        // then
        assertEquals("only", actual, "peekLast should return the sole element");
    }

    /**
     * Group: peekLast - after multiple pops
     */
    @Test
    void peekLast_afterMultiplePops() {
        // given
        elementPath.push("root");
        elementPath.push("mid");
        elementPath.push("leaf");
        // removes "leaf"
        elementPath.pop();
        // removes "mid"
        elementPath.pop();
        // when
        String actual = elementPath.peekLast();
        // then
        assertEquals("root", actual, "After popping twice, only 'root' should remain");
    }

    /**
     * Group: peekLast - null element
     *
     * The list is non‑empty but the last stored value is {@code null}.
     */
    @Test
    void peekLast_nullElement() {
        // given
        elementPath.push("valid");
        // intentionally store a null reference
        elementPath.push(null);
        // when
        String actual = elementPath.peekLast();
        // then
        assertNull(actual, "peekLast should return null when the last stored element is null");
    }

    /**
     * Group: peekLast - after duplicate path
     *
     * Verify that {@code duplicate()} creates an independent copy that preserves the
     * original elements.
     */
    @Test
    void peekLast_afterDuplicatePath() {
        // given
        elementPath.push("a");
        elementPath.push("b");
        ElementPath duplicate = elementPath.duplicate();
        // when
        String originalLast = elementPath.peekLast();
        String duplicateLast = duplicate.peekLast();
        // then
        assertEquals("b", originalLast, "Original path should still end with 'b'");
        assertEquals("b", duplicateLast, "Duplicate path should also end with 'b'");
        // Ensure independence: modify original and verify duplicate unchanged
        elementPath.pop();
        assertEquals("a", elementPath.peekLast(), "Original after pop should be 'a'");
        assertEquals("b", duplicate.peekLast(), "Duplicate should remain unchanged after original is modified");
    }

    /**
     * Group: peekLast - empty string element
     *
     * An empty string is a valid element and must be returned as‑is.
     */
    @Test
    void peekLast_emptyStringElement() {
        // given
        elementPath.push("");
        // when
        String actual = elementPath.peekLast();
        // then
        assertEquals("", actual, "peekLast should return the stored empty string");
    }

    // This indirection keeps the original @BeforeEach semantics intact for non‑parameterised tests.
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonEmptyListProvider")
    void peekLast_nonEmptyListAdjusted(String description, Runnable setup, String expected) {
        // given – execute the custom setup which may replace the instance
        setup.run();
        ElementPath ep = TestHelper.getInstance() != null ? TestHelper.getInstance() : elementPath;
        // when
        String actual = ep.peekLast();
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyListProvider")
    void peekLast_emptyListAdjusted(String description, Runnable setup) {
        // given – execute the custom setup which may replace the instance
        setup.run();
        ElementPath ep = TestHelper.getInstance() != null ? TestHelper.getInstance() : elementPath;
        // when
        String actual = ep.peekLast();
        // then
        assertNull(actual, description);
    }
}
