package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_listIterator_2_Test {

    /**
     * Model array required by the COWArrayList constructor.
     */
    private Integer[] model = new Integer[0];

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowaList;

    /**
     * Model array required by the COWArrayList constructor – an empty array of the proper type.
     */
    private static final String[] STRING_MODEL = new String[0];

    private static final Integer[] INTEGER_MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<String> stringList;

    private COWArrayList<Integer> intList;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        cowaList = new COWArrayList<>(model);
        // Separate instances for String and Integer tests.
        stringList = new COWArrayList<>(STRING_MODEL);
        intList = new COWArrayList<>(INTEGER_MODEL);
    }

    /**
     * Populate the given {@code COWArrayList} with the supplied elements.
     */
    private void populate(COWArrayList<String> list, String... elements) {
        for (String e : elements) {
            list.add(e);
        }
    }

    /**
     * Populate the given {@code COWArrayList} with the supplied Integer elements.
     */
    private void populate(COWArrayList<Integer> list, Integer... elements) {
        for (Integer e : elements) {
            list.add(e);
        }
    }

    /**
     * Verify that a list iterator starting at index 0 traverses all elements
     * in insertion order.
     */
    @Test
    void listIteratorStartsAtZero() {
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        ListIterator<Integer> it = cowaList.listIterator(0);
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(List.of(10, 20, 30), collected);
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * Verify that a list iterator starting at a middle index begins iteration
     * from that element.
     */
    @Test
    void listIteratorStartsAtMiddleIndex() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        cowaList.add(4);
        // should start at element '3'
        ListIterator<Integer> it = cowaList.listIterator(2);
        assertTrue(it.hasNext());
        assertEquals(3, it.next());
        // Verify previous works as expected
        assertTrue(it.hasPrevious());
        assertEquals(3, it.previous());
        // Move forward again and continue iteration
        assertEquals(3, it.next());
        assertEquals(4, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * The underlying {@link CopyOnWriteArrayList} throws {@link IndexOutOfBoundsException}
     * for negative indexes or indexes greater than the list size.
     */
    @Test
    void listIteratorInvalidIndexThrows() {
        cowaList.add(100);
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.listIterator(-1));
        // index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.listIterator(2));
    }

    /**
     * Ensure that the iterator reflects a snapshot taken at the time of its creation.
     * Modifications after obtaining the iterator must not be visible through it.
     */
    @Test
    void listIteratorSnapshotIsImmutable() {
        cowaList.add(5);
        cowaList.add(6);
        ListIterator<Integer> snapshotIt = cowaList.listIterator(0);
        // Modify the list after the iterator has been created.
        cowaList.add(7);
        cowaList.remove(Integer.valueOf(5));
        // The snapshot iterator should still see the original two elements only.
        List<Integer> snapshotElements = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            snapshotElements.add(snapshotIt.next());
        }
        assertEquals(List.of(5, 6), snapshotElements);
    }

    /* --------------------------------------------------------------
     * 1. Valid index – empty list (index = 0)
     * -------------------------------------------------------------- */
    @Test
    void listIterator_validIndex_emptyList() {
        // list is empty
        ListIterator<String> it = stringList.listIterator(0);
        assertFalse(it.hasNext(), "Iterator on empty list must report no next element");
        assertFalse(it.hasPrevious(), "Iterator on empty list must report no previous element");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator should throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator should throw");
    }

    /* --------------------------------------------------------------
     * 2. Valid index – full forward iteration from start (index = 0)
     * -------------------------------------------------------------- */
    @Test
    void listIterator_validIndex_forwardFromZero() {
        populate(stringList, "a", "b", "c");
        ListIterator<String> it = stringList.listIterator(0);
        // forward iteration
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertEquals("a", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertEquals("b", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertEquals("c", it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
        // backward iteration
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertEquals("b", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertEquals("a", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::previous);
        // mutating operations must be unsupported
        assertThrows(UnsupportedOperationException.class, it::remove);
        assertThrows(UnsupportedOperationException.class, () -> it.set("x"));
        assertThrows(UnsupportedOperationException.class, () -> it.add("x"));
    }

    /* --------------------------------------------------------------
     * 3. Valid index – start at middle (index = 2) on ["a","b","c"]
     * -------------------------------------------------------------- */
    @Test
    void listIterator_validIndex_startAtMiddle() {
        populate(stringList, "a", "b", "c");
        // points to "c"
        ListIterator<String> it = stringList.listIterator(2);
        // first next() should return "c"
        assertTrue(it.hasNext());
        assertEquals(2, it.nextIndex());
        assertEquals("c", it.next());
        assertEquals(3, it.nextIndex());
        // no further elements forward
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
        // backward iteration
        assertTrue(it.hasPrevious());
        // back to "c"
        assertEquals("c", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals("b", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals("a", it.previous());
        assertEquals(0, it.nextIndex());
        // mutation attempts
        assertThrows(UnsupportedOperationException.class, it::remove);
        assertThrows(UnsupportedOperationException.class, () -> it.set("x"));
        assertThrows(UnsupportedOperationException.class, () -> it.add("x"));
    }

    /* --------------------------------------------------------------
     * 4. Valid index – middle iterator.add() unsupported
     * -------------------------------------------------------------- */
    @Test
    void listIterator_validIndex_middleAddUnsupported() {
        populate(stringList, "a", "b", "c");
        ListIterator<String> it = stringList.listIterator(1);
        assertThrows(UnsupportedOperationException.class, () -> it.add("x"));
    }

    /* --------------------------------------------------------------
     * 5. Negative index – should throw IndexOutOfBoundsException
     * -------------------------------------------------------------- */
    @Test
    void listIterator_negativeIndex_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> stringList.listIterator(-1));
    }

    /* --------------------------------------------------------------
     * 6. Index equal to size – iterator positioned at end
     * -------------------------------------------------------------- */
    @Test
    void listIterator_indexEqualSize_behaviourAtEnd() {
        populate(stringList, "a", "b");
        // size == 2
        ListIterator<String> it = stringList.listIterator(2);
        assertFalse(it.hasNext(), "At end, hasNext must be false");
        assertTrue(it.hasPrevious(), "At end, hasPrevious must be true");
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        // previous() should return last element ("b")
        assertEquals("b", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
    }

    /* --------------------------------------------------------------
     * 7. Snapshot semantics – modifications after iterator creation are invisible
     * -------------------------------------------------------------- */
    @Test
    void listIterator_snapshotAfterModification() {
        populate(stringList, "a", "b");
        ListIterator<String> snapshotIt = stringList.listIterator(0);
        // modify the underlying list after iterator creation
        stringList.add("c");
        stringList.remove("a");
        // iterator should still see original snapshot ["a","b"]
        List<String> observed = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            observed.add(snapshotIt.next());
        }
        assertEquals(List.of("a", "b"), observed);
    }

    /* --------------------------------------------------------------
     * 8. Null elements – iterator must correctly return null
     * -------------------------------------------------------------- */
    @Test
    void listIterator_nullElements_handling() {
        // list contains a single null element
        intList.add(null);
        ListIterator<Integer> it = intList.listIterator(0);
        assertTrue(it.hasNext());
        assertNull(it.next(), "Iterator should return null for a null element");
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /* --------------------------------------------------------------
     * 9. Large index out of bounds – should throw IndexOutOfBoundsException
     * -------------------------------------------------------------- */
    @Test
    void listIterator_largeIndexOutOfBounds_throws() {
        populate(stringList, "a", "b", "c");
        assertThrows(IndexOutOfBoundsException.class, () -> stringList.listIterator(5));
    }

    /* --------------------------------------------------------------
     * 10. previous() at start – should throw NoSuchElementException
     * -------------------------------------------------------------- */
    @Test
    void listIterator_previousAtStart_behaviour() {
        populate(stringList, "x", "y");
        ListIterator<String> it = stringList.listIterator(0);
        assertFalse(it.hasPrevious());
        assertEquals(-1, it.previousIndex());
        assertEquals(0, it.nextIndex());
        assertThrows(NoSuchElementException.class, it::previous);
    }

    /* --------------------------------------------------------------
     * 11. All mutating operations on iterator must be unsupported
     * -------------------------------------------------------------- */
    @Test
    void listIterator_unsupportedMutations_all() {
        populate(stringList, "a", "b");
        ListIterator<String> it = stringList.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove);
        assertThrows(UnsupportedOperationException.class, () -> it.set("x"));
        assertThrows(UnsupportedOperationException.class, () -> it.add("x"));
    }

    /* --------------------------------------------------------------
     * 12. Out‑of‑bounds on empty list (index = 1) – should throw
     * -------------------------------------------------------------- */
    @Test
    void listIterator_outOfBoundsOnEmpty_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> stringList.listIterator(1));
    }
}
