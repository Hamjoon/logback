package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class COWArrayList_listIterator_Test {

    private Integer[] model;

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for every test to avoid cross‑test contamination
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure references are cleared between tests
        cowaList = null;
        model = null;
    }

    private static Stream<List<Integer>> emptyListProvider() {
        return Stream.of(Collections.emptyList());
    }

    private static Stream<List<Integer>> singleElementProvider() {
        return Stream.of(Collections.singletonList(42));
    }

    @Test
    void listIteratorEmptyList() {
        ListIterator<Integer> it = cowaList.listIterator();
        assertFalse(it.hasNext(), "Empty list iterator should not have next");
        assertFalse(it.hasPrevious(), "Empty list iterator should not have previous");
        assertThrows(IndexOutOfBoundsException.class, it::nextIndex);
        assertThrows(IndexOutOfBoundsException.class, it::previousIndex);
        assertThrows(java.util.NoSuchElementException.class, it::next);
        assertThrows(java.util.NoSuchElementException.class, it::previous);
    }

    @Test
    void listIteratorIteratesInOrder() {
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        ListIterator<Integer> it = cowaList.listIterator();
        // forward iteration
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(10, it.next());
        assertTrue(it.hasNext());
        assertEquals(1, it.nextIndex());
        assertEquals(20, it.next());
        assertTrue(it.hasNext());
        assertEquals(2, it.nextIndex());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());
        // backward iteration
        assertTrue(it.hasPrevious());
        assertEquals(2, it.previousIndex());
        assertEquals(30, it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.previousIndex());
        assertEquals(20, it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(0, it.previousIndex());
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious());
        assertEquals(-1, it.previousIndex());
    }

    @Test
    void listIteratorIsSnapshotOfStateAtCreation() {
        // Populate list and obtain iterator
        cowaList.add(1);
        cowaList.add(2);
        ListIterator<Integer> it = cowaList.listIterator();
        // Modify the underlying list after iterator creation
        cowaList.add(3);
        cowaList.remove(Integer.valueOf(1));
        // Iterator should reflect the state *before* modifications
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertTrue(it.hasNext());
        assertEquals(2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void listIteratorRemoveUnsupported() {
        cowaList.add(42);
        ListIterator<Integer> it = cowaList.listIterator();
        // move to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorDoesNotSeeElementsAddedAfterCreation() {
        // initial snapshot contains one element
        cowaList.add(99);
        ListIterator<Integer> it = cowaList.listIterator();
        // Add a new element after iterator creation
        cowaList.add(100);
        // The iterator must still think the list has only the original element
        assertTrue(it.hasNext());
        assertEquals(99, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorHandlesNullElement() {
        cowaList.add(null);
        ListIterator<Integer> it = cowaList.listIterator();
        assertTrue(it.hasNext(), "Iterator should report a null element as present");
        assertEquals(0, it.nextIndex());
        assertNull(it.next(), "next() must return null for a stored null element");
        assertFalse(it.hasNext(), "After consuming the null element, iterator should be exhausted");
    }

    @Test
    void iteratorSetUnsupported() {
        cowaList.add(1);
        ListIterator<Integer> it = cowaList.listIterator();
        // move cursor onto the element
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.set(2));
    }

    @Test
    void iteratorAddUnsupported() {
        cowaList.add(1);
        ListIterator<Integer> it = cowaList.listIterator();
        assertThrows(UnsupportedOperationException.class, () -> it.add(2));
    }

    @Test
    void previousOnFreshIteratorThrows() {
        cowaList.add(5);
        ListIterator<Integer> it = cowaList.listIterator();
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void twoIteratorsShareSameSnapshotBeforeModification() {
        cowaList.add(7);
        cowaList.add(8);
        ListIterator<Integer> itA = cowaList.listIterator();
        ListIterator<Integer> itB = cowaList.listIterator();
        // Modify underlying list after both iterators have been created
        cowaList.add(9);
        // Both iterators must still see only the original two elements
        assertEquals(7, itA.next());
        assertEquals(8, itA.next());
        assertFalse(itA.hasNext());
        assertEquals(7, itB.next());
        assertEquals(8, itB.next());
        assertFalse(itB.hasNext());
    }

    @Test
    void iteratorBeforeClearKeepsOriginalElements() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        ListIterator<Integer> it = cowaList.listIterator();
        // Clear the underlying list after iterator creation
        cowaList.clear();
        // The iterator must still return the original elements
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertEquals(3, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void nextIndexAndHasNextAfterFullIteration() {
        cowaList.add(11);
        cowaList.add(22);
        cowaList.add(33);
        ListIterator<Integer> it = cowaList.listIterator();
        // Walk to the end
        while (it.hasNext()) {
            it.next();
        }
        assertEquals(3, it.nextIndex(), "After iterating to the end, nextIndex should equal list size");
        assertFalse(it.hasNext(), "After iterating to the end, hasNext must be false");
    }

    @Test
    void previousIndexAndHasPreviousAfterFullIteration() {
        cowaList.add(11);
        cowaList.add(22);
        cowaList.add(33);
        ListIterator<Integer> it = cowaList.listIterator();
        // Walk to the end
        while (it.hasNext()) {
            it.next();
        }
        assertTrue(it.hasPrevious(), "After reaching the end, hasPrevious must be true");
        assertEquals(2, it.previousIndex(), "previousIndex should be size-1 after full forward traversal");
    }

    @Test
    void removeBeforeAnyTraversalThrows() {
        cowaList.add(123);
        ListIterator<Integer> it = cowaList.listIterator();
        // remove without calling next() or previous()
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void removeAfterExhaustionThrows() {
        cowaList.add(1);
        cowaList.add(2);
        ListIterator<Integer> it = cowaList.listIterator();
        // Exhaust iterator
        while (it.hasNext()) {
            it.next();
        }
        // Now call remove()
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void setBeforeAnyTraversalThrows() {
        cowaList.add(10);
        ListIterator<Integer> it = cowaList.listIterator();
        assertThrows(UnsupportedOperationException.class, () -> it.set(20));
    }

    @Test
    void addAfterMovingForwardThrows() {
        cowaList.add(1);
        cowaList.add(2);
        ListIterator<Integer> it = cowaList.listIterator();
        // move cursor forward
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.add(3));
    }

    @ParameterizedTest
    @MethodSource("emptyListProvider")
    void nextOnEmptyListThrowsNoSuchElementException(List<Integer> ignored) {
        // List is already empty due to @BeforeEach setup
        ListIterator<Integer> it = cowaList.listIterator();
        assertThrows(NoSuchElementException.class, it::next);
        // second call should also throw
        assertThrows(NoSuchElementException.class, it::next);
    }

    @ParameterizedTest
    @MethodSource("singleElementProvider")
    void nextBeyondSingleElementThrowsNoSuchElementException(List<Integer> ignored) {
        cowaList.add(99);
        ListIterator<Integer> it = cowaList.listIterator();
        // first (and only) element
        assertEquals(99, it.next());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @ParameterizedTest
    @MethodSource("emptyListProvider")
    void previousOnEmptyListThrowsNoSuchElementException(List<Integer> ignored) {
        ListIterator<Integer> it = cowaList.listIterator();
        assertThrows(NoSuchElementException.class, it::previous);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @ParameterizedTest
    @MethodSource("singleElementProvider")
    void previousBeyondStartThrowsNoSuchElementException(List<Integer> ignored) {
        cowaList.add(55);
        ListIterator<Integer> it = cowaList.listIterator();
        // Move forward once so that previous() is legal once
        it.next();
        // back to start
        assertEquals(55, it.previous());
        // Second call should be out of bounds
        assertThrows(NoSuchElementException.class, it::previous);
    }
}