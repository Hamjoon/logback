package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

class COWArrayList_clear_Test {

    private Integer[] model;

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC – not strictly required but keeps the pattern consistent
        cowaList = null;
        model = null;
    }

    /* --------------------------------------------------------------------- */
    private static AtomicBoolean getFreshFlag(COWArrayList<?> list) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("fresh");
        f.setAccessible(true);
        return (AtomicBoolean) f.get(list);
    }

    private static CopyOnWriteArrayList<?> getUnderlyingList(COWArrayList<?> list) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("underlyingList");
        f.setAccessible(true);
        return (CopyOnWriteArrayList<?>) f.get(list);
    }

    @Test
    void clearEmptiesList() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        assertEquals(2, cowaList.size(), "pre‑condition: list should contain two elements");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list should be empty after clear()");
        assertEquals(0, cowaList.size(), "size should be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray should return an empty array");
        assertArrayEquals(new Integer[0], cowaList.asTypedArray(), "asTypedArray should return an empty array");
    }

    @Test
    void clearOnAlreadyEmptyListDoesNotThrow() {
        // given: an empty list (no modifications)
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list should remain empty after clear()");
        assertEquals(0, cowaList.size(), "size should stay zero");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray should still be empty");
    }

    @Test
    void clearThenAddWorksAsExpected() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list should be empty after clear()");
        // when
        cowaList.add(3);
        cowaList.add(4);
        // then
        assertEquals(2, cowaList.size(), "size should reflect newly added elements");
        assertArrayEquals(new Integer[] { 3, 4 }, cowaList.toArray(), "toArray should contain the new elements");
        assertArrayEquals(new Integer[] { 3, 4 }, cowaList.asTypedArray(), "asTypedArray should contain the new elements");
    }

    @Test
    @DisplayName("clear() on a newly created empty list")
    void clearOnNewEmptyList() throws Exception {
        // pre‑condition: freshly created list is empty and fresh == false
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list should stay empty after clear()");
        assertEquals(0, cowaList.size(), "size must be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray must be empty");
        assertArrayEquals(new Integer[0], cowaList.asTypedArray(), "asTypedArray must be empty");
        // internal state checks
        assertFalse(getFreshFlag(cowaList).get(), "fresh flag must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying CopyOnWriteArrayList must be empty");
    }

    @Test
    @DisplayName("clear() on a populated list removes all elements")
    void clearOnPopulatedList() throws Exception {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        assertEquals(3, cowaList.size());
        assertTrue(getFreshFlag(cowaList).get(), "fresh should be true after modifications");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertEquals(0, cowaList.size(), "size must be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray());
        assertArrayEquals(new Integer[0], cowaList.asTypedArray());
        // internal state
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty");
    }

    @Test
    @DisplayName("clear() invoked twice in a row behaves as a no‑op the second time")
    void clearTwiceInRow() throws Exception {
        // first clear after adding elements
        cowaList.add(10);
        cowaList.add(20);
        cowaList.clear();
        // capture state after first clear
        boolean freshAfterFirst = getFreshFlag(cowaList).get();
        boolean underlyingEmptyAfterFirst = getUnderlyingList(cowaList).isEmpty();
        // second clear
        cowaList.clear();
        // verify state unchanged
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        assertFalse(getFreshFlag(cowaList).get(), "fresh must stay false after second clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must stay empty");
        // sanity check that the flags after first clear were already the expected ones
        assertFalse(freshAfterFirst, "fresh should already be false after first clear");
        assertTrue(underlyingEmptyAfterFirst, "underlying list should already be empty after first clear");
    }

    @Test
    @DisplayName("clear() after adding null elements")
    void clearAfterAddingNulls() throws Exception {
        // given a mixture of values including null
        cowaList.add(5);
        cowaList.add(null);
        cowaList.add(7);
        assertEquals(3, cowaList.size());
        assertTrue(cowaList.contains(null), "list must contain null before clear()");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        assertFalse(cowaList.contains(null), "null must not be present after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty");
    }

    @Test
    @DisplayName("clear() then add restores freshness")
    void clearThenAddRestoresFreshness() throws Exception {
        // populate and clear
        cowaList.add(42);
        cowaList.clear();
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertEquals(0, cowaList.size());
        // add a new element
        cowaList.add(99);
        // verify freshness restored
        assertTrue(getFreshFlag(cowaList).get(), "fresh must become true after a subsequent add()");
        assertEquals(1, cowaList.size());
        assertFalse(getUnderlyingList(cowaList).isEmpty(), "underlying list must contain the newly added element");
    }

    @Test
    @DisplayName("clear() on a large list (10 000 elements)")
    void clearLargeList() throws Exception {
        final int COUNT = 10_000;
        for (int i = 0; i < COUNT; i++) {
            cowaList.add(i);
        }
        assertEquals(COUNT, cowaList.size(), "pre‑condition: list should contain 10 000 elements");
        assertTrue(getFreshFlag(cowaList).get(), "fresh should be true after bulk add");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertEquals(0, cowaList.size(), "size must be zero after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty after clear()");
    }

    @Test
    @DisplayName("clear() does not throw when another thread iterates concurrently")
    void clearDuringConcurrentIteration() throws Exception {
        // populate list
        for (int i = 0; i < 5; i++) {
            cowaList.add(i);
        }
        assertEquals(5, cowaList.size());
        // Obtain iterator in a separate thread *before* clear()
        CountDownLatch iteratorReady = new CountDownLatch(1);
        CountDownLatch clearDone = new CountDownLatch(1);
        List<Integer> iterated = Collections.synchronizedList(new ArrayList<>());
        Thread iteratorThread = new Thread(() -> {
            // snapshot of current state
            Iterator<Integer> it = cowaList.iterator();
            // signal that iterator is ready
            iteratorReady.countDown();
            while (it.hasNext()) {
                iterated.add(it.next());
                // small pause to increase chance of interleaving
                try {
                    Thread.sleep(10);
                } catch (InterruptedException ignored) {
                }
            }
            // signal that iteration finished
            clearDone.countDown();
        });
        iteratorThread.start();
        // wait until iterator is obtained
        assertTrue(iteratorReady.await(1, TimeUnit.SECONDS), "iterator thread should start quickly");
        // clear the list while the other thread may still be iterating
        assertDoesNotThrow(() -> cowaList.clear(), "clear() must not throw even when another thread holds an iterator");
        // wait for iterator thread to finish
        assertTrue(clearDone.await(2, TimeUnit.SECONDS), "iterator thread should finish after clear");
        // iterator must have seen the original 5 elements (snapshot semantics)
        assertEquals(List.of(0, 1, 2, 3, 4), iterated, "iterator obtained before clear() must return original elements");
        // final list state
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
    }

    @Test
    @DisplayName("iterator obtained before clear() retains snapshot after clear()")
    void iteratorSnapshotAfterClear() throws Exception {
        // populate list
        cowaList.add(100);
        cowaList.add(200);
        cowaList.add(300);
        // obtain snapshot iterator
        Iterator<Integer> snapshotIt = cowaList.iterator();
        // clear the list
        cowaList.clear();
        // iterator should still return the three elements it captured
        List<Integer> collected = new ArrayList<>();
        snapshotIt.forEachRemaining(collected::add);
        assertEquals(List.of(100, 200, 300), collected, "snapshot iterator must retain elements after clear()");
        // list state after clear
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty after clear()");
    }
}
