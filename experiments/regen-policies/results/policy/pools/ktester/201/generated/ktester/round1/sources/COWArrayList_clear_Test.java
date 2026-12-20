package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class COWArrayList_clear_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test interference
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list in case a test forgets to do so;
        // this also exercises the clear method itself.
        list.clear();
    }

    @Test
    void clearShouldEmptyListWhenItContainsElements() {
        // given
        list.add(10);
        list.add(20);
        assertEquals(2, list.size(), "Pre‑condition: list should contain two elements");
        // when
        list.clear();
        // then
        assertTrue(list.isEmpty(), "List should be empty after clear()");
        assertEquals(0, list.size(), "Size should be zero after clear()");
        assertArrayEquals(new Integer[0], list.toArray(), "toArray() should return an empty array");
    }

    @Test
    void clearOnAlreadyEmptyListShouldRemainEmpty() {
        // given
        assertTrue(list.isEmpty(), "Pre‑condition: list starts empty");
        // when
        list.clear();
        // then
        assertTrue(list.isEmpty(), "List should still be empty after clear()");
        assertEquals(0, list.size(), "Size should remain zero after clear()");
        assertArrayEquals(new Integer[0], list.toArray(), "toArray() should still return an empty array");
    }

    /**
     * Verifies that after adding elements (which marks the internal copy as
     * "fresh") the {@code clear()} operation resets the {@code fresh} flag.
     */
    @Test
    void clearResetsFreshFlag() throws Exception {
        // given: add elements and force the list to compute a fresh copy
        list.add(1);
        list.add(2);
        // The first call to asTypedArray() should set the fresh flag to true
        list.asTypedArray();
        // sanity‑check that the flag is indeed true before clear()
        assertTrue(list.fresh.get(), "fresh flag should be true after asTypedArray()");
        // when
        list.clear();
        // then: fresh must be false (stale) after clear()
        assertFalse(list.fresh.get(), "fresh flag should be false after clear()");
    }

    /**
     * Ensures that the list remains fully functional after a {@code clear()}
     * call – a new element can be added and retrieved correctly.
     */
    @Test
    void clearAllowsSubsequentAdd() {
        // given: populate the list and then clear it
        list.add(100);
        list.add(200);
        list.clear();
        // when: add a new element after clear
        list.add(42);
        // then: the list should contain exactly one element and it should be retrievable
        assertEquals(1, list.size(), "Size should be 1 after adding one element post‑clear");
        assertEquals(42, list.get(0), "The element added after clear should be retrievable via get(0)");
        assertFalse(list.isEmpty(), "List should not be empty after adding an element");
    }

    /**
     * Confirms that an iterator obtained after {@code clear()} reports no elements.
     * This mirrors the expectation in the JSON test case for both empty and
     * non‑empty scenarios.
     */
    @Test
    void iteratorHasNoElementsAfterClear() {
        // given: fill the list, then clear it
        list.add(5);
        list.add(10);
        list.clear();
        // when: obtain a fresh iterator
        Iterator<Integer> it = list.iterator();
        // then: iterator should have no next element
        assertFalse(it.hasNext(), "Iterator should be empty after clear()");
    }

    /**
     * Demonstrates that calling {@code clear()} on a freshly created list (which
     * has never been modified) does not throw any exception and leaves the list
     * in a consistent empty state.
     */
    @Test
    void clearOnNewlyCreatedListDoesNotThrow() {
        // given: a brand‑new list (already created in @BeforeEach)
        // when / then: clear should not throw and the list stays empty
        assertDoesNotThrow(() -> list.clear(), "clear() on a new list should not throw");
        assertTrue(list.isEmpty(), "List should remain empty after clear()");
        assertEquals(0, list.size(), "Size should be zero after clear()");
        assertArrayEquals(new Integer[0], list.toArray(), "toArray() should return an empty array");
    }
}
