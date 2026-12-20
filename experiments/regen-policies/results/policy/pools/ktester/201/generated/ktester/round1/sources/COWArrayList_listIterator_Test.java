package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class COWArrayList_listIterator_Test {

    /**
     * Model array required by the constructor – can be empty.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new list for every test to guarantee isolation.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        cowaList = null;
    }

    /**
     * Verify that the {@code ListIterator} returned by {@link COWArrayList#listIterator()}
     * iterates over the elements in insertion order.
     */
    @Test
    void listIteratorIteratesInOrder() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        ListIterator<Integer> it = cowaList.listIterator();
        List<Integer> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        // then
        assertEquals(List.of(10, 20, 30), observed);
    }

    /**
     * {@code CopyOnWriteArrayList} provides a snapshot iterator.  The iterator
     * obtained before a modification must not reflect that modification.
     */
    @Test
    void listIteratorProvidesSnapshot() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        ListIterator<Integer> snapshotIt = cowaList.listIterator();
        // modify the list after the iterator has been obtained
        cowaList.add(3);
        cowaList.add(4);
        // when
        List<Integer> snapshotElements = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            snapshotElements.add(snapshotIt.next());
        }
        // then – the iterator sees only the state at the time of creation
        assertEquals(List.of(1, 2), snapshotElements);
        // also verify that a fresh iterator sees the new elements
        List<Integer> freshElements = new ArrayList<>();
        ListIterator<Integer> freshIt = cowaList.listIterator();
        while (freshIt.hasNext()) {
            freshElements.add(freshIt.next());
        }
        assertEquals(List.of(1, 2, 3, 4), freshElements);
    }

    /**
     * The iterator returned by {@code CopyOnWriteArrayList} does not support
     * {@code remove}, {@code set} or {@code add}.  The same contract holds for
     * {@code COWArrayList#listIterator()}.
     */
    @Test
    void listIteratorUnsupportedOperations() {
        // given
        cowaList.add(100);
        ListIterator<Integer> it = cowaList.listIterator();
        // when / then
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() should not be supported by the snapshot iterator");
        // move to first element to test set/add
        assertTrue(it.hasNext());
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.set(200), "set() should not be supported by the snapshot iterator");
        assertThrows(UnsupportedOperationException.class, () -> it.add(300), "add() should not be supported by the snapshot iterator");
    }

    /**
     * Empty list iterator – cursor should be at start and report no elements.
     */
    @Test
    void emptyListIteratorInitialState() {
        // given: a freshly created list (already empty)
        ListIterator<Integer> it = cowaList.listIterator();
        // then
        assertFalse(it.hasNext(), "hasNext should be false for empty list");
        assertFalse(it.hasPrevious(), "hasPrevious should be false for empty list");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 for empty list");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 for empty list");
    }

    /**
     * Non‑empty list iterator – verify initial cursor state and snapshot content.
     */
    @Test
    void nonEmptyListIteratorInitialStateAndSnapshot() {
        // given
        // using Integer values; map chars to ints for simplicity
        cowaList.add(0, (int) 'a');
        cowaList.add(1, (int) 'b');
        cowaList.add(2, (int) 'c');
        // when
        ListIterator<Integer> it = cowaList.listIterator();
        // then – cursor state
        assertTrue(it.hasNext(), "hasNext should be true when elements exist");
        assertFalse(it.hasPrevious(), "hasPrevious should be false at start");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 at start");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 at start");
        // then – snapshot size & elements
        List<Integer> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertEquals(3, snapshot.size(), "snapshot size should match number of added elements");
        assertEquals(List.of((int) 'a', (int) 'b', (int) 'c'), snapshot, "snapshot elements must be in insertion order");
    }

    /**
     * Iterator must reflect snapshot taken before a modification.
     */
    @Test
    void iteratorSnapshotUnaffectedBySubsequentAdditions() {
        // given
        cowaList.add((int) 'x');
        ListIterator<Integer> it = cowaList.listIterator();
        // modify after iterator creation
        cowaList.add((int) 'y');
        // when
        assertTrue(it.hasNext(), "iterator should have the original element");
        Integer first = it.next();
        assertEquals((int) 'x', first, "first element should be 'x'");
        // then – no further elements in the snapshot
        assertFalse(it.hasNext(), "snapshot iterator should not see the newly added element");
        assertEquals(1, it.nextIndex(), "nextIndex after consuming snapshot should be 1");
        assertEquals(0, it.previousIndex(), "previousIndex after first next should be 0");
        // verify that calling next() again throws NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next, "next() beyond snapshot end must throw NoSuchElementException");
    }

    /**
     * After clear(), iterator behaves as if the list were empty.
     */
    @Test
    void iteratorAfterClearIsEmpty() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.clear();
        // when
        ListIterator<Integer> it = cowaList.listIterator();
        // then
        assertFalse(it.hasNext(), "hasNext should be false after clear");
        assertFalse(it.hasPrevious(), "hasPrevious should be false after clear");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 after clear");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 after clear");
    }

    /**
     * remove() on the iterator must always throw UnsupportedOperationException.
     */
    @Test
    void iteratorRemoveAlwaysUnsupported() {
        // given
        cowaList.add(42);
        ListIterator<Integer> it = cowaList.listIterator();
        // when / then
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported even before any next() call");
    }

    /**
     * next() beyond the last element must throw NoSuchElementException.
     */
    @Test
    void iteratorNextBeyondEndThrows() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        ListIterator<Integer> it = cowaList.listIterator();
        // consume all elements
        while (it.hasNext()) {
            it.next();
        }
        // then
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after the last element must throw NoSuchElementException");
    }

    /**
     * previous() on a freshly created iterator must throw NoSuchElementException.
     */
    @Test
    void iteratorPreviousAtStartThrows() {
        // given
        cowaList.add(5);
        ListIterator<Integer> it = cowaList.listIterator();
        // then
        assertThrows(NoSuchElementException.class, it::previous, "Calling previous() at start must throw NoSuchElementException");
    }

    /**
     * Forward then backward navigation should correctly update indices.
     */
    @Test
    void iteratorForwardAndBackwardNavigation() {
        // given
        // 'alpha' will be represented by its first char for brevity
        cowaList.add((int) 'a');
        // 'beta'
        cowaList.add((int) 'b');
        ListIterator<Integer> it = cowaList.listIterator();
        // when – move forward once
        assertTrue(it.hasNext());
        Integer first = it.next();
        assertEquals((int) 'a', first, "first next should return 'alpha'");
        // then – backward navigation should be possible
        assertTrue(it.hasPrevious(), "hasPrevious should be true after one next()");
        assertEquals(1, it.nextIndex(), "nextIndex after one next() should be 1");
        assertEquals(0, it.previousIndex(), "previousIndex after one next() should be 0");
        Integer prev = it.previous();
        assertEquals((int) 'a', prev, "previous() should return the same element");
        // indices after moving back
        assertEquals(0, it.nextIndex(), "nextIndex after previous() should be back to 0");
        assertEquals(-1, it.previousIndex(), "previousIndex after previous() should be -1");
    }

    /**
     * add(E) on the iterator must throw UnsupportedOperationException.
     */
    @Test
    void iteratorAddUnsupported() {
        // given
        cowaList.add(1);
        ListIterator<Integer> it = cowaList.listIterator();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> it.add(2), "add(E) must be unsupported on the snapshot iterator");
    }

    /**
     * set(E) on the iterator must throw UnsupportedOperationException.
     */
    @Test
    void iteratorSetUnsupported() {
        // given
        cowaList.add(1);
        ListIterator<Integer> it = cowaList.listIterator();
        // move to first element to allow set()
        assertTrue(it.hasNext());
        it.next();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> it.set(99), "set(E) must be unsupported on the snapshot iterator");
    }

    /**
     * remove() after a successful next() must still be unsupported.
     */
    @Test
    void iteratorRemoveAfterNextUnsupported() {
        // given
        cowaList.add(10);
        ListIterator<Integer> it = cowaList.listIterator();
        // move forward once
        assertTrue(it.hasNext());
        it.next();
        // when / then
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must remain unsupported after next()");
    }
}
