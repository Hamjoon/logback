package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementPath_pop_Test {

    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        elementPath = null;
    }

    @Test
    @DisplayName("pop() removes the last element when the path is non‑empty")
    void popRemovesLastElement() {
        // given
        List<String> initialParts = Arrays.asList("configuration", "appender", "console");
        // constructor copies the list
        elementPath = new ElementPath(initialParts);
        assertEquals(3, elementPath.size(), "Precondition: the path should contain three elements");
        // when
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "After pop() the size should be decreased by one");
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals("configuration", copy.get(0));
        assertEquals("appender", copy.get(1));
        // the original last element ("console") must no longer be present
        assertFalse(copy.contains("console"));
    }

    @Test
    @DisplayName("pop() on an empty path leaves it unchanged")
    void popOnEmptyDoesNothing() {
        // given
        assertEquals(0, elementPath.size(), "Precondition: the newly created path must be empty");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "Calling pop() on an empty path should keep the size at zero");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "The internal list should remain empty");
    }

    @Test
    @DisplayName("pop() after pushing a single element results in empty path")
    void popAfterSinglePush() {
        // given
        elementPath.push("only");
        assertEquals(1, elementPath.size(), "Precondition: size should be 1 after push");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "Size must be 0 after pop");
        assertNull(elementPath.peekLast(), "peekLast() should return null for empty path");
    }

    @Test
    @DisplayName("pop() after pushing three elements removes only the last one")
    void popAfterThreePushes() {
        // given
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        assertEquals(3, elementPath.size(), "Precondition: size should be 3 after pushes");
        assertEquals("c", elementPath.peekLast(), "peekLast() should be the last pushed element");
        // when
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "Size must decrease by one");
        assertEquals("b", elementPath.peekLast(), "peekLast() should now be the previous element");
    }

    @Test
    @DisplayName("pop() twice after three pushes leaves only the first element")
    void popTwiceAfterThreePushes() {
        // given
        elementPath.push("a");
        elementPath.push("b");
        elementPath.push("c");
        assertEquals(3, elementPath.size());
        // when
        // removes "c"
        elementPath.pop();
        // removes "b"
        elementPath.pop();
        // then
        assertEquals(1, elementPath.size(), "Size should be 1 after two pops");
        assertEquals("a", elementPath.peekLast(), "The remaining element must be the first one pushed");
    }

    @Test
    @DisplayName("duplicate() creates an independent copy; pop() on original does not affect duplicate")
    void duplicateIsIndependent() {
        // given
        elementPath.push("x");
        elementPath.push("y");
        elementPath.push("z");
        ElementPath duplicate = elementPath.duplicate();
        assertEquals(3, elementPath.size(), "Original size before pop");
        assertEquals(3, duplicate.size(), "Duplicate size before pop");
        // when
        // removes "z"
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "Original size after pop");
        assertEquals(3, duplicate.size(), "Duplicate size must stay unchanged");
        assertEquals("y", elementPath.peekLast(), "Original peekLast after pop");
        assertEquals("z", duplicate.peekLast(), "Duplicate peekLast should still be the original last element");
    }

    @Test
    @DisplayName("pop() after pushing a null element results in empty path")
    void popAfterNullPush() {
        // given
        elementPath.push(null);
        assertEquals(1, elementPath.size(), "Size should be 1 after pushing null");
        assertNull(elementPath.peekLast(), "peekLast() should return null when the stored element is null");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "Size must be 0 after popping the null element");
        assertNull(elementPath.peekLast(), "peekLast() should still be null for empty path");
    }

    @Test
    @DisplayName("pop() after pushing an empty string removes it")
    void popAfterEmptyStringPush() {
        // given
        elementPath.push("");
        assertEquals(1, elementPath.size(), "Size should be 1 after pushing empty string");
        assertEquals("", elementPath.peekLast(), "peekLast() should return the empty string");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "Size must be 0 after pop");
        assertNull(elementPath.peekLast(), "peekLast() should be null for empty path");
    }

    @Test
    @DisplayName("pop() after pushing the same element three times leaves two occurrences")
    void popAfterDuplicatePushes() {
        // given
        elementPath.push("x");
        elementPath.push("x");
        elementPath.push("x");
        assertEquals(3, elementPath.size(), "Precondition: three identical elements");
        // when
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "Size should be 2 after one pop");
        assertEquals("x", elementPath.peekLast(), "peekLast() should still be \"x\"");
        // Verify that both remaining elements are indeed "x"
        List<String> copy = elementPath.getCopyOfPartList();
        assertTrue(copy.stream().allMatch("x"::equals), "All remaining elements must be \"x\"");
    }

    @Test
    @DisplayName("two consecutive pops on an empty path do nothing and throw no exception")
    void doublePopOnEmptyPath() {
        // given
        assertEquals(0, elementPath.size(), "Precondition: path starts empty");
        // when / then
        assertDoesNotThrow(() -> {
            // first pop – no‑op
            elementPath.pop();
            // second pop – still no‑op
            elementPath.pop();
        }, "pop() should never throw, even when called repeatedly on an empty path");
        // final assertions
        assertEquals(0, elementPath.size(), "Size must remain 0 after two no‑op pops");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "Internal list must stay empty");
    }
}