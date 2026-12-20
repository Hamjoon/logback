package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.util.List;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class ElementPath_pop_Test {

    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        elementPath = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        elementPath = null;
    }

    @Test
    @DisplayName("pop() on an empty ElementPath should leave it unchanged")
    void popOnEmptyDoesNothing() {
        // given: a freshly created ElementPath (empty)
        assertEquals(0, elementPath.size(), "pre‑condition: size must be 0");
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "size should remain 0 after pop on empty");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "part list should stay empty");
    }

    @Test
    @DisplayName("pop() should remove the last element when list is non‑empty")
    void popRemovesLastElement() {
        // given
        elementPath.push("first");
        elementPath.push("second");
        elementPath.push("third");
        assertEquals(3, elementPath.size(), "pre‑condition: three elements pushed");
        // when
        elementPath.pop();
        // then
        assertEquals(2, elementPath.size(), "size should decrease by one");
        assertEquals("second", elementPath.peekLast(), "last element should now be 'second'");
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals(List.of("first", "second"), copy, "internal list should contain the remaining elements");
    }

    @Test
    @DisplayName("pop() called repeatedly should correctly shrink the list to empty")
    void popMultipleTimes() {
        // given
        elementPath.push("one");
        elementPath.push("two");
        elementPath.push("three");
        assertEquals(3, elementPath.size());
        // when
        // removes "three"
        elementPath.pop();
        // removes "two"
        elementPath.pop();
        // removes "one"
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "all elements should be removed");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "part list should be empty after all pops");
    }

    @Test
    @DisplayName("pop() on a single‑element path should result in an empty path")
    void popSingleElementResultsInEmpty() {
        // given
        elementPath.push("solo");
        assertEquals(1, elementPath.size());
        // when
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size());
        assertTrue(elementPath.getCopyOfPartList().isEmpty());
    }

    @Test
    @DisplayName("pop() on a duplicate should not affect the original ElementPath")
    void popOnDuplicateDoesNotAffectOriginal() {
        // given: original path with three elements
        elementPath.push("x");
        elementPath.push("y");
        elementPath.push("z");
        assertEquals(3, elementPath.size(), "original pre‑condition");
        // when: duplicate and pop on the duplicate
        ElementPath duplicate = elementPath.duplicate();
        // should remove "z" only from the duplicate
        duplicate.pop();
        // then: duplicate reflects the removal
        assertEquals(2, duplicate.size(), "duplicate size after pop");
        assertEquals(List.of("x", "y"), duplicate.getCopyOfPartList(), "duplicate list should contain ['x', 'y']");
        // and: original remains unchanged
        assertEquals(3, elementPath.size(), "original size must stay unchanged");
        assertEquals(List.of("x", "y", "z"), elementPath.getCopyOfPartList(), "original list should still contain ['x', 'y', 'z']");
    }

    @Test
    @DisplayName("pop() twice on a two‑element path should empty the path step‑by‑step")
    void popTwiceOnTwoElements() {
        // given
        elementPath.push("first");
        elementPath.push("second");
        assertEquals(2, elementPath.size());
        // when: first pop
        elementPath.pop();
        // then
        assertEquals(1, elementPath.size(), "size after first pop");
        assertEquals("first", elementPath.peekLast(), "remaining element after first pop");
        assertEquals(List.of("first"), elementPath.getCopyOfPartList(), "list after first pop");
        // when: second pop
        elementPath.pop();
        // then
        assertEquals(0, elementPath.size(), "size after second pop");
        assertTrue(elementPath.getCopyOfPartList().isEmpty(), "list should be empty after second pop");
    }
}
