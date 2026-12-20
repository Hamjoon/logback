package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ElementPath_push_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private ElementPath elementPath;

    /**
     * Executed before each test – creates a new {@link ElementPath} instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        // uses the no‑arg constructor
        elementPath = new ElementPath();
    }

    /**
     * Executed after each test – clears the reference for GC friendliness.
     */
    @AfterEach
    void teardownAfterEach() {
        elementPath = null;
    }

    /**
     * Supplies a variety of single‑element inputs for the {@code push} method.
     *
     * @return a stream of arguments: the value to push (may be {@code null})
     *         and a description used only for readability in test reports.
     */
    static Stream<Arguments> singleElementProvider() {
        // 1 KB of 'a's
        String longString = "a".repeat(1024);
        return Stream.of(Arguments.of("element1", "normal non‑empty string"), Arguments.of("", "empty string"), Arguments.of(null, "null reference"), Arguments.of("   ", "whitespace‑only string"), Arguments.of("!@#$%^&*()", "string with special characters"), Arguments.of(longString, "very long string"));
    }

    /**
     * Verifies that pushing a single non‑null string adds it as the last element,
     * increments the size and makes it visible via {@code get}, {@code peekLast}
     * and {@code getCopyOfPartList}.
     */
    @Test
    void pushAddsElementToEnd() {
        // given
        String first = "root";
        String second = "child";
        // when
        elementPath.push(first);
        elementPath.push(second);
        // then
        assertEquals(2, elementPath.size(), "size should reflect two pushes");
        assertEquals(first, elementPath.get(0), "first element should be at index 0");
        assertEquals(second, elementPath.get(1), "second element should be at index 1");
        assertEquals(second, elementPath.peekLast(), "peekLast should return the most recent element");
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals(2, copy.size(), "copy should contain two elements");
        assertEquals(first, copy.get(0));
        assertEquals(second, copy.get(1));
    }

    /**
     * Verifies that pushing {@code null} does not throw and results in a {@code null}
     * entry in the internal list. This mirrors the actual implementation which simply
     * delegates to {@code ArrayList.add}.
     */
    @Test
    void pushNullIsAccepted() {
        // given
        String nullValue = null;
        // when
        elementPath.push(nullValue);
        // then
        assertEquals(1, elementPath.size(), "size should be 1 after pushing null");
        assertNull(elementPath.get(0), "the stored element should be null");
        assertNull(elementPath.peekLast(), "peekLast should return null when the only element is null");
    }

    /**
     * Verifies that multiple consecutive pushes correctly maintain order.
     */
    @Test
    void pushMultipleElementsMaintainOrder() {
        // given
        String[] elements = { "a", "b", "c", "d", "e" };
        // when
        for (String e : elements) {
            elementPath.push(e);
        }
        // then
        assertEquals(elements.length, elementPath.size(), "size should match number of pushes");
        for (int i = 0; i < elements.length; i++) {
            assertEquals(elements[i], elementPath.get(i), "element at index " + i + " should match");
        }
        assertEquals(elements[elements.length - 1], elementPath.peekLast(), "peekLast should return the last pushed element");
    }

    /**
     * Verifies that pushing a single element stores it correctly, regardless of its content.
     *
     * <p>For each supplied value we assert:</p>
     * <ul>
     *   <li>size() == 1</li>
     *   <li>peekLast() returns the same reference/value</li>
     *   <li>get(0) returns the same reference/value</li>
     *   <li>the copy returned by {@code getCopyOfPartList()} contains exactly that element</li>
     * </ul>
     *
     * @param value the string to push (may be {@code null})
     * @param description a textual description of the case (used only for readability)
     */
    @ParameterizedTest(name = "push single element: {1}")
    @MethodSource("singleElementProvider")
    void pushSingleElement(String value, String description) {
        // when
        elementPath.push(value);
        // then
        assertEquals(1, elementPath.size(), () -> "Size should be 1 after pushing a single element (" + description + ")");
        assertEquals(value, elementPath.peekLast(), () -> "peekLast should return the pushed value (" + description + ")");
        assertEquals(value, elementPath.get(0), () -> "get(0) should return the pushed value (" + description + ")");
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals(1, copy.size(), () -> "Copy list should contain exactly one element (" + description + ")");
        assertEquals(value, copy.get(0), () -> "Copy list's element should match the pushed value (" + description + ")");
    }

    /**
     * Verifies that the list returned by {@code getCopyOfPartList()} is a *copy*.
     *
     * <p>Modifying the returned list must not affect the internal state of {@link ElementPath}.</p>
     */
    @Test
    void copyIsIndependent() {
        // given
        elementPath.push("first");
        elementPath.push("second");
        // when
        List<String> copy = elementPath.getCopyOfPartList();
        // mutate the copy
        copy.clear();
        // then
        assertEquals(2, elementPath.size(), "Original ElementPath size must stay unchanged after mutating the copy");
        assertEquals("second", elementPath.peekLast(), "peekLast must still return the last element of the original list");
        assertEquals("first", elementPath.get(0));
        assertEquals("second", elementPath.get(1));
    }

    /**
     * Verifies that pushing two elements preserves order and updates size correctly.
     *
     * <p>This corresponds to the scenario described in the original JSON test case
     * “After first push … After a second push …”.</p>
     */
    @Test
    void pushTwoElementsPreservesOrder() {
        // when
        elementPath.push("first");
        elementPath.push("second");
        // then
        assertEquals(2, elementPath.size(), "size should be 2 after two pushes");
        assertEquals("second", elementPath.peekLast(), "peekLast should return the most recent element");
        assertEquals("first", elementPath.get(0), "first element should be at index 0");
        assertEquals("second", elementPath.get(1), "second element should be at index 1");
    }
}
