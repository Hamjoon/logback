package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ListIterator;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class COWArrayList_listIterator_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh list instance.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the list is cleared so that a stray state does not affect
        // subsequent tests (even though a new instance is created each time).
        if (cowaList != null) {
            cowaList.clear();
        }
    }

    @Test
    void listIteratorIteratesInInsertionOrder() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        ListIterator<Integer> it = cowaList.listIterator();
        // then – forward iteration
        assertTrue(it.hasNext(), "Iterator should have a first element");
        assertEquals(10, it.next());
        assertTrue(it.hasNext(), "Iterator should have a second element");
        assertEquals(20, it.next());
        assertTrue(it.hasNext(), "Iterator should have a third element");
        assertEquals(30, it.next());
        assertFalse(it.hasNext(), "Iterator should be exhausted after last element");
        // then – backward iteration (CopyOnWriteArrayList's iterator supports previous())
        assertTrue(it.hasPrevious(), "Iterator should be able to move backwards");
        assertEquals(30, it.previous());
        assertTrue(it.hasPrevious(), "Iterator should still have a previous element");
        assertEquals(20, it.previous());
        assertTrue(it.hasPrevious(), "Iterator should still have a previous element");
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious(), "No more elements when moving backwards");
    }

    @Test
    void listIteratorRemoveIsUnsupported() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        ListIterator<Integer> it = cowaList.listIterator();
        // when / then – calling remove() must throw UnsupportedOperationException
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "CopyOnWriteArrayList's iterator does not support remove()");
    }

    @Test
    void listIteratorReflectsConcurrentModification() {
        // given
        cowaList.add(100);
        ListIterator<Integer> it = cowaList.listIterator();
        // when – modify the list after obtaining the iterator
        cowaList.add(200);
        // then – the iterator should reflect a snapshot taken at creation time
        // (CopyOnWriteArrayList's iterator works on a snapshot, so it will NOT see the new element)
        assertTrue(it.hasNext());
        assertEquals(100, it.next());
        assertFalse(it.hasNext(), "Iterator snapshot should not contain the element added later");
    }

    @Test
    void iterationOverPopulatedList_OrderAndIndices() {
        // Add three strings
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        ListIterator<String> it = list.listIterator();
        // Verify forward order and index reporting
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertTrue(it.hasNext());
        assertEquals("beta", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertTrue(it.hasNext());
        assertEquals("gamma", it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());
        // Backward traversal and index checks
        assertTrue(it.hasPrevious());
        assertEquals("gamma", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertTrue(it.hasPrevious());
        assertEquals("beta", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertTrue(it.hasPrevious());
        assertEquals("alpha", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
    }

    @Test
    void emptyListBehavior() {
        ListIterator<Integer> it = cowaList.listIterator();
        assertFalse(it.hasNext(), "Empty iterator should have no next element");
        assertFalse(it.hasPrevious(), "Empty iterator should have no previous element");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator must throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator must throw");
    }

    @Test
    void copyOnWriteSnapshotIgnoresLaterAddAndRemove() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("x");
        list.add("y");
        ListIterator<String> snapshot = list.listIterator();
        // modify underlying list after iterator creation
        list.add("z");
        list.remove("x");
        // snapshot must still see original ["x","y"]
        assertTrue(snapshot.hasNext());
        assertEquals("x", snapshot.next());
        assertTrue(snapshot.hasNext());
        assertEquals("y", snapshot.next());
        assertFalse(snapshot.hasNext());
    }

    @Test
    void copyOnWriteIteratorDoesNotThrowConcurrentModificationException() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(1);
        ListIterator<Integer> it = list.listIterator();
        // modify underlying list
        list.add(2);
        // iterator should still work on its snapshot
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorUnsupportedSetAndAddOperations() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        ListIterator<String> it = list.listIterator();
        // move to first element
        assertTrue(it.hasNext());
        it.next();
        // set should be unsupported
        assertThrows(UnsupportedOperationException.class, () -> it.set("new"), "set() must throw UnsupportedOperationException");
        // add should be unsupported
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"), "add() must throw UnsupportedOperationException");
    }

    @Test
    void iteratorHandlesNullElements() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null);
        list.add("notNull");
        ListIterator<String> it = list.listIterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "Iterator should return null for a null element");
        assertTrue(it.hasNext());
        assertEquals("notNull", it.next());
        assertFalse(it.hasNext());
        // backward check
        assertTrue(it.hasPrevious());
        assertEquals("notNull", it.previous());
        assertTrue(it.hasPrevious());
        assertNull(it.previous());
    }

    @Test
    void endOfListBehavior_NextThrowsException() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");
        ListIterator<String> it = list.listIterator();
        // exhaust iterator
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        // now at end
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "next() after end must throw");
        // index checks at end
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());
        assertTrue(it.hasPrevious(), "hasPrevious() should be true at end");
    }

    @Test
    void iteratorIndependenceBetweenTwoIterators() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("x");
        list.add("y");
        list.add("z");
        ListIterator<String> itA = list.listIterator();
        ListIterator<String> itB = list.listIterator();
        // advance only iterator A
        assertEquals("x", itA.next());
        // verify cursor positions are independent
        assertEquals(1, itA.nextIndex(), "Iterator A should be at index 1");
        assertEquals(0, itB.nextIndex(), "Iterator B should still be at index 0");
    }

    @Test
    void duplicateElementsAreReturnedInOrder() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("dup");
        list.add("dup");
        list.add("unique");
        ListIterator<String> it = list.listIterator();
        assertEquals("dup", it.next());
        assertEquals("dup", it.next());
        assertEquals("unique", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void snapshotAfterClearIsUnaffected() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("old1");
        list.add("old2");
        ListIterator<String> snapshot = list.listIterator();
        // clear underlying list
        list.clear();
        // snapshot must still iterate over the old elements
        assertTrue(snapshot.hasNext());
        assertEquals("old1", snapshot.next());
        assertTrue(snapshot.hasNext());
        assertEquals("old2", snapshot.next());
        assertFalse(snapshot.hasNext());
    }

    @Test
    void alternatingNextPreviousUpdatesIndicesCorrectly() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(10);
        list.add(20);
        list.add(30);
        list.add(40);
        ListIterator<Integer> it = list.listIterator();
        // next() -> 10
        assertEquals(10, it.next());
        // next() -> 20
        assertEquals(20, it.next());
        // now call previous() -> should return 20 again
        assertEquals(20, it.previous());
        // after this sequence nextIndex should be 1 (pointing to element 20)
        // previousIndex should be 0 (pointing to element 10)
        assertEquals(1, it.nextIndex(), "nextIndex after next,next,previous");
        assertEquals(0, it.previousIndex(), "previousIndex after next,next,previous");
    }
}
