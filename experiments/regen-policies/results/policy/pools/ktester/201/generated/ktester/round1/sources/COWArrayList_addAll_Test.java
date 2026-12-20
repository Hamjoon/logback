package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class COWArrayList_addAll_Test {

    private static final Integer[] MODEL = new Integer[0];

    private COWArrayList<Integer> cowArrayList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test interference
        cowArrayList = new COWArrayList<>(MODEL);
    }

    /**
     * Sets the internal fresh flag to the supplied value.
     */
    private void setFreshFlag(boolean value) {
        // The field is package‑private, so we can access it directly.
        cowArrayList.fresh.set(value);
    }

    /**
     * Returns the current value of the internal fresh flag.
     */
    private boolean isFresh() {
        return cowArrayList.fresh.get();
    }

    @Test
    void addAllAddsElementsAndReturnsTrue() {
        // given
        Collection<Integer> toAdd = List.of(2, 3, 5);
        // when
        boolean result = cowArrayList.addAll(toAdd);
        // then
        assertTrue(result, "addAll should return true when collection is non‑empty");
        assertEquals(3, cowArrayList.size(), "Size should reflect added elements");
        assertArrayEquals(new Integer[] { 2, 3, 5 }, cowArrayList.toArray(), "toArray should contain the added elements in order");
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        // given
        Collection<Integer> empty = new ArrayList<>();
        // when
        boolean result = cowArrayList.addAll(empty);
        // then
        assertFalse(result, "addAll should return false when collection is empty");
        assertEquals(0, cowArrayList.size(), "Size should remain zero after adding an empty collection");
        assertArrayEquals(new Integer[0], cowArrayList.toArray(), "toArray should return an empty array");
    }

    @Test
    void addAllCanBeCalledMultipleTimesAndAccumulatesElements() {
        // given
        Collection<Integer> firstBatch = List.of(1, 2);
        Collection<Integer> secondBatch = List.of(3, 4, 5);
        // when
        boolean firstResult = cowArrayList.addAll(firstBatch);
        boolean secondResult = cowArrayList.addAll(secondBatch);
        // then
        assertTrue(firstResult);
        assertTrue(secondResult);
        assertEquals(5, cowArrayList.size(), "Total size should be the sum of both batches");
        assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5 }, cowArrayList.toArray(), "Elements should appear in the order they were added");
        // also verify that the typed array view reflects the same state
        assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5 }, cowArrayList.asTypedArray(), "asTypedArray should return the same elements");
    }

    @Test
    void addAllNullCollectionThrowsNPEAndMarksStale() {
        // given
        Collection<Integer> nullCollection = null;
        // ensure the list starts in a fresh state (true) to see the transition
        setFreshFlag(true);
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> cowArrayList.addAll(nullCollection), "addAll(null) must propagate NullPointerException");
        assertNotNull(npe);
        // after exception the list must be marked stale (fresh == false)
        assertFalse(isFresh(), "fresh flag must be false (stale) after exception");
    }

    @Test
    void addAllCollectionContainingNullElementThrowsNPEAndMarksStale() {
        // given
        Collection<Integer> collectionWithNull = List.of(null, 42);
        // start fresh to verify transition
        setFreshFlag(true);
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> cowArrayList.addAll(collectionWithNull), "addAll(collectionWithNull) must propagate NullPointerException");
        assertNotNull(npe);
        // the list should still be stale even though the operation failed
        assertFalse(isFresh(), "fresh flag must be false (stale) after exception");
        // underlying list must remain unchanged (size 0)
        assertEquals(0, cowArrayList.size(), "List size must stay zero after failed addAll");
    }

    @Test
    void addAllSelfAdditionDuplicatesElements() {
        // given: populate the list with three elements
        cowArrayList.addAll(List.of(7, 8, 9));
        assertEquals(3, cowArrayList.size());
        // when: add the list to itself
        boolean result = cowArrayList.addAll(cowArrayList);
        // then
        assertTrue(result, "addAll(self) should return true");
        assertEquals(6, cowArrayList.size(), "Size should double after self‑addition");
        assertArrayEquals(new Integer[] { 7, 8, 9, 7, 8, 9 }, cowArrayList.toArray(), "Elements must appear duplicated in insertion order");
        // underlying CopyOnWriteArrayList should reflect the same state
        assertEquals(6, cowArrayList.underlyingList.size());
        assertArrayEquals(new Integer[] { 7, 8, 9, 7, 8, 9 }, cowArrayList.underlyingList.toArray(), "Underlying list must contain duplicated elements");
        // fresh flag must be false (stale) after the operation
        assertFalse(isFresh(), "fresh flag must be false (stale) after self‑addition");
    }

    @Test
    void addAllWhenFreshFlagInitiallyTrueTurnsStale() {
        // given: set the fresh flag to true manually
        setFreshFlag(true);
        assertTrue(isFresh(), "Pre‑condition: fresh flag should be true");
        // when
        boolean result = cowArrayList.addAll(List.of(1, 2));
        // then
        assertTrue(result, "addAll should return true for non‑empty collection");
        assertFalse(isFresh(), "fresh flag must transition to false (stale) after addAll");
        assertEquals(2, cowArrayList.size(), "List should contain the added elements");
    }

    @Test
    void addAllLargeCollectionHandlesAllElementsAndMarksStale() {
        // given: a collection of 20 distinct strings
        List<String> large = List.of("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19");
        // we need a COWArrayList<String> for this test
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // when
        boolean result = stringList.addAll(large);
        // then
        assertTrue(result, "addAll should return true for a non‑empty large collection");
        assertEquals(20, stringList.size(), "Size must equal the number of added elements");
        assertArrayEquals(large.toArray(new String[0]), stringList.toArray(), "All elements must be present in insertion order");
        assertFalse(stringList.fresh.get(), "fresh flag must be false (stale) after addition");
    }
}
