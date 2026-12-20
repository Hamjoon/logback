package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;
import java.util.concurrent.CopyOnWriteArrayList;

@ExtendWith(MockitoExtension.class)
class COWArrayList_clear_Test {

    private static final Integer[] MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        cowaList = new COWArrayList<>(MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        cowaList = null;
    }

    /**
     * Sets the {@code fresh} AtomicBoolean field via reflection.
     */
    private static void setFreshFlag(COWArrayList<?> list, boolean value) throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        fresh.set(value);
    }

    /**
     * Retrieves the current value of the {@code fresh} flag via reflection.
     */
    private static boolean getFreshFlag(COWArrayList<?> list) throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        return fresh.get();
    }

    /**
     * Replaces the internal {@code underlyingList} with a supplied instance.
     * Used for Mockito spying.
     */
    private static void setUnderlyingList(COWArrayList<?> list, CopyOnWriteArrayList<?> newUnderlying) throws Exception {
        Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
        underlyingField.setAccessible(true);
        underlyingField.set(list, newUnderlying);
    }

    @Test
    void clearRemovesAllElements() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        assertEquals(3, cowaList.size(), "pre‑condition: list should contain three elements");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list should be empty after clear()");
        assertEquals(0, cowaList.size(), "size should be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray should return an empty array");
        assertArrayEquals(new Integer[0], cowaList.asTypedArray(), "asTypedArray should return an empty array");
    }

    @Test
    void clearOnEmptyListIsIdempotent() {
        // given: an empty list
        assertTrue(cowaList.isEmpty());
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "list should remain empty after clear()");
        assertEquals(0, cowaList.size());
        assertArrayEquals(new Integer[0], cowaList.toArray());
    }

    @Test
    void clearThenAddWorksCorrectly() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        assertEquals(2, cowaList.size());
        // when
        cowaList.clear();
        // then list is empty
        assertTrue(cowaList.isEmpty());
        // when adding after clear
        cowaList.add(99);
        // then
        assertEquals(1, cowaList.size());
        assertEquals(99, cowaList.get(0));
        assertArrayEquals(new Integer[] { 99 }, cowaList.toArray());
    }

    @Test
    void iteratorReflectsClearOperation() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        assertTrue(cowaList.iterator().hasNext());
        // when
        cowaList.clear();
        // then
        assertFalse(cowaList.iterator().hasNext(), "iterator should have no elements after clear()");
    }

    /**
     * Verify that {@code clear()} always invokes {@code markAsStale()},
     * which forces the {@code fresh} flag to {@code false} even if it was
     * {@code true} before the call.
     */
    @Test
    void clearResetsFreshFlagWhenItWasTrue() throws Exception {
        // manually set fresh = true via reflection
        setFreshFlag(cowaList, true);
        assertTrue(getFreshFlag(cowaList), "pre‑condition: fresh flag should be true");
        // when
        cowaList.clear();
        // then
        assertFalse(getFreshFlag(cowaList), "fresh flag must be false after clear()");
    }

    /**
     * Ensure that calling {@code clear()} on an already empty list does not
     * change the {@code fresh} flag (it stays {@code false}).
     */
    @Test
    void clearDoesNotToggleFreshWhenAlreadyFalse() throws Exception {
        // pre‑condition: fresh is false
        setFreshFlag(cowaList, false);
        assertFalse(getFreshFlag(cowaList));
        // when
        cowaList.clear();
        // then
        assertFalse(getFreshFlag(cowaList), "fresh flag should remain false after clear on empty list");
    }

    /**
     * Verify that an iterator obtained **before** calling {@code clear()}
     * still sees the elements that were present at the time of its creation.
     * This demonstrates the copy‑on‑write snapshot semantics.
     */
    @Test
    void iteratorSnapshotBeforeClearKeepsOriginalElements() {
        // given
        cowaList.add(42);
        cowaList.add(84);
        // snapshot taken now
        Iterator<Integer> snapshot = cowaList.iterator();
        assertTrue(snapshot.hasNext());
        // when
        // mutates the list after iterator creation
        cowaList.clear();
        // then – iterator must still iterate over the original two elements
        assertTrue(snapshot.hasNext(), "snapshot iterator must still have elements");
        assertEquals(42, snapshot.next());
        assertTrue(snapshot.hasNext(), "snapshot iterator must have second element");
        assertEquals(84, snapshot.next());
        assertFalse(snapshot.hasNext(), "snapshot iterator should be exhausted after original elements");
    }

    /**
     * Verify that an iterator obtained **after** {@code clear()} sees an empty list.
     */
    @Test
    void iteratorAfterClearIsEmpty() {
        // given a non‑empty list
        cowaList.add(1);
        cowaList.add(2);
        // now the list is empty
        cowaList.clear();
        // when
        Iterator<Integer> it = cowaList.iterator();
        // then
        assertFalse(it.hasNext(), "iterator obtained after clear should have no elements");
    }

    /**
     * Using Mockito, confirm that {@code clear()} forwards the call to the
     * underlying {@link java.util.concurrent.CopyOnWriteArrayList}.
     */
    @Test
    void clearDelegatesToUnderlyingCopyOnWriteArrayList() throws Exception {
        // Replace the real underlying list with a Mockito spy
        @SuppressWarnings("unchecked")
        CopyOnWriteArrayList<Integer> spyUnderlying = spy(new CopyOnWriteArrayList<Integer>());
        setUnderlyingList(cowaList, spyUnderlying);
        // when
        cowaList.clear();
        // then
        verify(spyUnderlying, times(1)).clear();
    }
}