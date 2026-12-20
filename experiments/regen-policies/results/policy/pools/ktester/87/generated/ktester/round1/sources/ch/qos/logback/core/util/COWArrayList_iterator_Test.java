package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_iterator_Test {

    // Model array required by the constructor – can be empty.
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    // Instance under test – created fresh for each test method.
    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a clean list instance.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    private static Stream<Arguments> snapshotScenarioProvider() {
        return Stream.of(Arguments.of(// initial
        List.of(1, 2), // added later
        List.of(3, 4), // expected from snapshot
        List.of(1, 2)), Arguments.of(List.of("alpha", "beta"), List.of("gamma"), List.of("alpha", "beta")), Arguments.of(List.of(), List.of("only"), List.of()));
    }

    /**
     * Verify that the iterator returned by {@link COWArrayList#iterator()}
     * yields the elements that were added to the list, in insertion order.
     */
    @Test
    void iteratorShouldIterateOverAllElementsInOrder() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        Iterator<Integer> it = cowaList.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // then
        assertEquals(List.of(10, 20, 30), collected, "Iterator should return elements in the order they were added");
    }

    /**
     * {@link CopyOnWriteArrayList} (the underlying implementation) provides a
     * snapshot iterator – modifications after the iterator is obtained must not
     * be reflected in that iterator.
     */
    @Test
    void iteratorShouldBeSnapshotBased() {
        // given
        cowaList.add(1);
        // snapshot after first element
        Iterator<Integer> snapshot = cowaList.iterator();
        // when: modify the list after snapshot creation
        cowaList.add(2);
        cowaList.add(3);
        // then: the snapshot iterator must still see only the element that existed
        assertTrue(snapshot.hasNext(), "Snapshot iterator should have at least one element");
        assertEquals(1, snapshot.next());
        assertFalse(snapshot.hasNext(), "Snapshot iterator must not see elements added later");
    }

    /**
     * The iterator returned by {@link CopyOnWriteArrayList} does not support
     * the {@code remove()} operation. The same contract should hold for
     * {@code COWArrayList#iterator()}.
     */
    @Test
    void iteratorRemoveShouldThrowUnsupportedOperationException() {
        // given
        cowaList.add(42);
        Iterator<Integer> it = cowaList.iterator();
        // when / then
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() should throw UnsupportedOperationException");
    }

    /**
     * When the list is empty, the iterator must report no elements and
     * {@code next()} should throw {@link NoSuchElementException}.
     */
    @Test
    void emptyListIteratorHasNoElements() {
        // given – list is already empty
        // when
        Iterator<Integer> it = cowaList.iterator();
        // then
        assertFalse(it.hasNext(), "Empty list iterator must report hasNext() == false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    /**
     * Populate the list with three strings and verify that the iterator
     * traverses them in insertion order and then reports {@code hasNext()==false}.
     */
    @Test
    void iteratorTraversesThreeElementsInOrder() {
        // given
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        stringList.add("a");
        stringList.add("b");
        stringList.add("c");
        // when
        Iterator<String> it = stringList.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // then
        assertEquals(List.of("a", "b", "c"), collected, "Iterator should return the three inserted strings in order");
        assertFalse(it.hasNext(), "After consuming all elements, hasNext() must be false");
    }

    /**
     * An iterator obtained before a modification must not see the new element
     * (snapshot semantics).
     */
    @Test
    void iteratorCreatedBeforeAdditionDoesNotSeeNewElement() {
        // given
        cowaList.add(100);
        // sees only 100
        Iterator<Integer> snapshot = cowaList.iterator();
        // when
        // modify after snapshot creation
        cowaList.add(200);
        // then
        assertTrue(snapshot.hasNext(), "Snapshot should still have the original element");
        assertEquals(100, snapshot.next());
        assertFalse(snapshot.hasNext(), "Snapshot must not see the element added later");
    }

    /**
     * After an iterator has been exhausted, further calls to {@code next()}
     * must throw {@link NoSuchElementException}.
     */
    @Test
    void nextAfterExhaustionThrowsNoSuchElementException() {
        // given
        cowaList.add(7);
        cowaList.add(8);
        Iterator<Integer> it = cowaList.iterator();
        // consume all elements
        while (it.hasNext()) {
            it.next();
        }
        // then
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted should throw NoSuchElementException");
    }

    /**
     * Two iterators obtained sequentially must each provide a full snapshot of
     * the list at the moment of their creation and must operate independently.
     */
    @Test
    void multipleIteratorsAreIndependentSnapshots() {
        // given
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("x");
        list.add("y");
        // snapshot A
        Iterator<String> it1 = list.iterator();
        // snapshot B (identical to A)
        Iterator<String> it2 = list.iterator();
        // advance first iterator by one element
        assertTrue(it1.hasNext());
        assertEquals("x", it1.next());
        // second iterator should still start at the beginning
        assertTrue(it2.hasNext());
        assertEquals("x", it2.next());
        assertTrue(it2.hasNext());
        assertEquals("y", it2.next());
        assertFalse(it2.hasNext());
        // finish first iterator
        assertTrue(it1.hasNext());
        assertEquals("y", it1.next());
        assertFalse(it1.hasNext());
    }

    /**
     * An iterator obtained after a series of additions must reflect all those
     * elements in order.
     */
    @Test
    void iteratorReflectsPreExistingModifications() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // when
        Iterator<Integer> it = cowaList.iterator();
        // then
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertTrue(it.hasNext());
        assertEquals(2, it.next());
        assertTrue(it.hasNext());
        assertEquals(3, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Repeated calls to {@code hasNext()} must be idempotent – they should not
     * advance the iterator.
     */
    @Test
    void hasNextIsIdempotent() {
        // given
        cowaList.add(5);
        Iterator<Integer> it = cowaList.iterator();
        // when / then
        assertTrue(it.hasNext(), "First hasNext() should be true");
        assertTrue(it.hasNext(), "Second hasNext() should still be true");
        assertEquals(5, it.next(), "next() should return the sole element");
        assertFalse(it.hasNext(), "After consuming the element, hasNext() must be false");
        assertFalse(it.hasNext(), "Subsequent hasNext() calls must remain false");
    }

    /**
     * An iterator created before a {@code clear()} operation must retain the
     * elements that existed at creation time.
     */
    @Test
    void iteratorSnapshotUnaffectedByClear() {
        // given
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        // snapshot of ["a","b"]
        Iterator<String> snapshot = list.iterator();
        // when
        // remove all elements from the underlying list
        list.clear();
        // then
        assertTrue(snapshot.hasNext());
        assertEquals("a", snapshot.next());
        assertTrue(snapshot.hasNext());
        assertEquals("b", snapshot.next());
        assertFalse(snapshot.hasNext(), "Snapshot must not be affected by clear()");
    }

    /**
     * The iterator's {@code remove()} operation must remain unsupported even
     * after several {@code next()} calls.
     */
    @Test
    void iteratorRemoveAlwaysUnsupportedAfterNextCalls() {
        // given
        cowaList.add(11);
        cowaList.add(22);
        Iterator<Integer> it = cowaList.iterator();
        // advance iterator
        assertEquals(11, it.next());
        assertEquals(22, it.next());
        // then
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must always throw UnsupportedOperationException");
    }

    /**
     * Parameterized test that verifies snapshot semantics for several
     * element types and modification scenarios.
     */
    @ParameterizedTest
    @MethodSource("snapshotScenarioProvider")
    <T> void iteratorSnapshotBehaviourParameterized(List<T> initialElements, List<T> addedAfterSnapshot, List<T> expectedFromSnapshot) {
        // given
        @SuppressWarnings("unchecked")
        COWArrayList<T> list = new COWArrayList<>((T[]) new Object[0]);
        initialElements.forEach(list::add);
        // snapshot now
        Iterator<T> snapshot = list.iterator();
        // when: modify after snapshot creation
        addedAfterSnapshot.forEach(list::add);
        // then: snapshot must contain only the original elements
        List<T> collected = new ArrayList<>();
        while (snapshot.hasNext()) {
            collected.add(snapshot.next());
        }
        assertEquals(expectedFromSnapshot, collected, "Snapshot iterator should not reflect modifications performed after its creation");
    }
}