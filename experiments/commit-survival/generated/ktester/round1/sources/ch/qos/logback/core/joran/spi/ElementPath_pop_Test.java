package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementPath_pop_Test {

    /**
     * Instance under test
     */
    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ElementPath for each test case
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        elementPath = null;
    }

    static Stream<Arguments> nonEmptyPopProvider() {
        return Stream.of(Arguments.of("single element becomes empty", Collections.singletonList("node"), null), Arguments.of("three elements, last removed", Arrays.asList("root", "parent", "child"), "parent"), Arguments.of("four elements, after two pops last is 'b'", Arrays.asList("a", "b", "c", "d"), // after one pop we expect 'c' – the test will pop only once
        "c"));
    }

    @Test
    @DisplayName("pop() removes the last part when the list is non‑empty")
    void popRemovesLastElement() {
        // given
        elementPath.push("first");
        elementPath.push("second");
        elementPath.push("third");
        assertEquals(3, elementPath.size(), "precondition: three elements should be present");
        // when
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "size should decrease by one after pop");
        assertEquals("second", elementPath.peekLast(), "the new last element should be the previous one");
        // also verify that the removed element is no longer accessible
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(2));
    }

    @Test
    @DisplayName("pop() on an empty ElementPath leaves it unchanged")
    void popOnEmptyDoesNothing() {
        // given
        assertEquals(0, elementPath.size(), "precondition: element path should be empty");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "size should remain zero after pop on empty path");
        // getCopyOfPartList should return an empty list
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "internal list should still be empty");
    }

    @Test
    @DisplayName("pop() on a single-element path results in an empty path")
    void popSingleElementResultsInEmptyPath() {
        // given: a path with one element
        elementPath.push("node");
        assertEquals(1, elementPath.size(), "precondition: one element should be present");
        assertEquals("node", elementPath.peekLast(), "precondition: peekLast should return the only element");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "size should become 0 after popping the only element");
        assertNull(elementPath.peekLast(), "peekLast should return null when the path is empty");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "internal list should be empty");
    }

    @Test
    @DisplayName("pop() removes the last element from a three‑element path")
    void popThreeElementsRemovesLast() {
        // given
        elementPath.push("root");
        elementPath.push("parent");
        elementPath.push("child");
        assertEquals(3, elementPath.size());
        // when
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "size should decrease by 1");
        assertEquals("parent", elementPath.peekLast(), "peekLast should now be the previous element");
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals(Arrays.asList("root", "parent"), copy, "internal list should contain the remaining elements");
    }

    @Test
    @DisplayName("pop() after a previous pop on a four‑element list")
    void popAfterPreviousPopOnFourElements() {
        // given: four elements
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        elementPath.push("d");
        assertEquals(4, elementPath.size());
        // first pop removes "d"
        elementPath.pop();
        assertEquals(3, elementPath.size());
        assertEquals("c", elementPath.peekLast());
        // when: second pop should remove "c"
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "size should be 2 after two pops");
        assertEquals("b", elementPath.peekLast(), "peekLast should now be 'b'");
        assertEquals(Arrays.asList("a", "b"), elementPath.getCopyOfPartList(), "remaining elements should be ['a', 'b']");
    }

    @Test
    @DisplayName("pop() repeatedly on an empty path is idempotent")
    void repeatedPopOnEmptyPath() {
        // given: fresh empty ElementPath
        assertEquals(0, elementPath.size());
        assertNull(elementPath.peekLast());
        // when: invoke pop three times
        elementPath.pop();
        elementPath.pop();
        elementPath.pop();
        // then: still empty and no exception
        assertEquals(0, elementPath.size(), "size must stay 0 after repeated pops");
        assertNull(elementPath.peekLast(), "peekLast must stay null");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "internal list must remain empty");
    }

    @Test
    @DisplayName("consecutive pops on a three‑element path until empty")
    void consecutivePopsUntilEmpty() {
        // given
        elementPath.push("root");
        elementPath.push("parent");
        elementPath.push("child");
        assertEquals(3, elementPath.size());
        // first pop
        elementPath.pop();
        assertEquals(2, elementPath.size());
        assertEquals("parent", elementPath.peekLast());
        // second pop
        elementPath.pop();
        assertEquals(1, elementPath.size());
        assertEquals("root", elementPath.peekLast());
        // third pop – now empty
        elementPath.pop();
        assertEquals(0, elementPath.size());
        assertNull(elementPath.peekLast());
        assertTrue(elementPath.getCopyOfPartList().isEmpty());
        // an additional pop must remain a no‑op
        elementPath.pop();
        assertEquals(0, elementPath.size(), "size should still be 0 after extra pop");
        assertNull(elementPath.peekLast());
    }

    @Test
    @DisplayName("push after a pop works on the resulting list")
    void pushAfterPopWorksCorrectly() {
        // given: push two elements, then pop the last
        elementPath.push("root");
        elementPath.push("old");
        // removes "old"
        elementPath.pop();
        assertEquals(1, elementPath.size());
        assertEquals("root", elementPath.peekLast());
        // when: push a new element
        elementPath.push("newNode");
        // then
        assertEquals(2, elementPath.size(), "size should be 2 after pushing newNode");
        assertEquals("newNode", elementPath.peekLast(), "peekLast should return the newly pushed element");
        assertEquals(Arrays.asList("root", "newNode"), elementPath.getCopyOfPartList(), "list should contain ['root', 'newNode']");
    }

    @Test
    @DisplayName("pop from a single‑element path then push a new element")
    void popSingleThenPushNewElement() {
        // given: single element
        elementPath.push("only");
        assertEquals(1, elementPath.size());
        assertEquals("only", elementPath.peekLast());
        // when: pop to empty, then push another element
        elementPath.pop();
        assertEquals(0, elementPath.size());
        assertNull(elementPath.peekLast());
        elementPath.push("second");
        // then
        assertEquals(1, elementPath.size(), "size should be 1 after pushing 'second'");
        assertEquals("second", elementPath.peekLast(), "peekLast should return 'second'");
        assertEquals(Collections.singletonList("second"), elementPath.getCopyOfPartList(), "list should contain only the newly pushed element");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonEmptyPopProvider")
    @DisplayName("parameterized pop scenarios on non‑empty lists")
    void parameterizedNonEmptyPop(String description, List<String> initial, String expectedLastAfterPop) {
        // given
        initial.forEach(elementPath::push);
        int initialSize = initial.size();
        // when
        elementPath.pop();
        // then
        assertEquals(initialSize - 1, elementPath.size(), "size should decrease by one after pop");
        if (expectedLastAfterPop == null) {
            assertNull(elementPath.peekLast(), "peekLast should be null when list becomes empty");
        } else {
            assertEquals(expectedLastAfterPop, elementPath.peekLast(), "peekLast should return the new last element");
        }
    }
}