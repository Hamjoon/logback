package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class COWArrayList_listIterator_2_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test and populate it with a known sequence.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing special to clean up per‑test.
        cowaList = null;
    }

    @Test
    void listIteratorStartsAtZero() {
        ListIterator<Integer> it = cowaList.listIterator(0);
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        // verify previous traversal works as well
        assertTrue(it.hasPrevious());
        assertEquals(30, it.previous());
        assertEquals(20, it.previous());
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious());
        // calling previous() when no element should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIteratorStartsAtMiddleIndex() {
        // start at index 1 (element 20)
        ListIterator<Integer> it = cowaList.listIterator(1);
        // previous should give element at index 0
        assertTrue(it.hasPrevious());
        assertEquals(10, it.previous());
        // after moving back, next should again point to 20
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        // continue forward
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void listIteratorThrowsForInvalidIndex() {
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.listIterator(-1));
        // index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.listIterator(4));
    }

    @Test
    void listIteratorIsSnapshotOfUnderlyingCopyOnWriteArrayList() {
        // Obtain an iterator, then modify the list.
        ListIterator<Integer> it = cowaList.listIterator(0);
        // modification after iterator creation
        cowaList.add(40);
        // The iterator must not see the newly added element (CopyOnWrite semantics).
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        assertEquals(20, it.next());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        // A fresh iterator sees the new element.
        ListIterator<Integer> freshIt = cowaList.listIterator(0);
        assertTrue(freshIt.hasNext());
        assertEquals(10, freshIt.next());
        assertEquals(20, freshIt.next());
        assertEquals(30, freshIt.next());
        assertEquals(40, freshIt.next());
        assertFalse(freshIt.hasNext());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIteratorOnEmptyListReturnsEmptyIterator() {
        COWArrayList<Integer> empty = new COWArrayList<>(EMPTY_MODEL);
        ListIterator<Integer> it = empty.listIterator(0);
        assertFalse(it.hasNext(), "Empty iterator must report hasNext() == false");
        assertFalse(it.hasPrevious(), "Empty iterator must report hasPrevious() == false");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator should throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator should throw");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIteratorAtEndHasNoNextAndCanTraverseBackwards() {
        // size == 3
        ListIterator<Integer> it = cowaList.listIterator(3);
        assertFalse(it.hasNext(), "Iterator at end must report hasNext() == false");
        assertTrue(it.hasPrevious(), "Iterator at end must have a previous element");
        // Walk backwards
        assertEquals(30, it.previous());
        assertEquals(20, it.previous());
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious(), "After walking to the first element, hasPrevious() must be false");
        assertThrows(NoSuchElementException.class, it::previous, "previous() beyond start should throw");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void iteratorRemoveIsUnsupported() {
        ListIterator<Integer> it = cowaList.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() on CopyOnWriteArrayList iterator must throw UnsupportedOperationException");
    }

    @Test
    void iteratorSetIsUnsupported() {
        ListIterator<Integer> it = cowaList.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.set(99), "set() on CopyOnWriteArrayList iterator must throw UnsupportedOperationException");
    }

    @Test
    void iteratorAddIsUnsupported() {
        ListIterator<Integer> it = cowaList.listIterator(1);
        assertThrows(UnsupportedOperationException.class, () -> it.add(99), "add() on CopyOnWriteArrayList iterator must throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nextOnIteratorAtEndThrowsNoSuchElementException() {
        // positioned after last element
        ListIterator<Integer> it = cowaList.listIterator(3);
        assertThrows(NoSuchElementException.class, it::next, "next() when iterator is positioned after the last element must throw NoSuchElementException");
    }
}
