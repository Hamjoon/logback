package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class COWArrayList_get_Test {

    private COWArrayList<Integer> list;

    private Integer[] model;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for each test
        model = new Integer[0];
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        list = null;
        model = null;
    }

    @Test
    void getSingleElement() {
        list.add(42);
        Integer value = list.get(0);
        assertEquals(42, value, "get(0) should return the element that was added");
    }

    @Test
    void getMultipleElements() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertAll(() -> assertEquals(10, list.get(0), "First element should be 10"), () -> assertEquals(20, list.get(1), "Second element should be 20"), () -> assertEquals(30, list.get(2), "Third element should be 30"));
    }

    @Test
    void getAfterModification() {
        // Add initial elements
        list.add(1);
        list.add(2);
        // Verify initial state
        assertEquals(1, list.get(0));
        assertEquals(2, list.get(1));
        // Modify the list further
        list.add(3);
        list.add(4);
        // The get method should reflect the new state without throwing
        assertAll(() -> assertEquals(1, list.get(0)), () -> assertEquals(2, list.get(1)), () -> assertEquals(3, list.get(2)), () -> assertEquals(4, list.get(3)));
    }

    @Test
    void getWithInvalidNegativeIndex() {
        list.add(5);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1), "Negative index should throw IndexOutOfBoundsException");
    }

    @Test
    void getWithIndexEqualToSize() {
        list.add(7);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1), "Index equal to size should throw IndexOutOfBoundsException");
    }

    @Test
    void getOnEmptyListThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "Getting from an empty list should throw IndexOutOfBoundsException");
    }

    /**
     * Normal operation – first refresh.
     * After adding three elements, the first call to {@code get(1)} must
     * trigger a refresh (fresh flag is false) and return the element at
     * index 1, i.e. "B".
     */
    @Test
    void getFirstRefreshReturnsCorrectElement() {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("A");
        strList.add("B");
        strList.add("C");
        // fresh flag is initially false, so this call refreshes the copy
        String result = strList.get(1);
        assertEquals("B", result, "First refresh should return element 'B' at index 1");
        // Verify that the fresh flag is now true
        assertTrue(strList.fresh.get(), "Fresh flag should be true after first refresh");
    }

    /**
     * Refresh behaviour – copy is not refreshed while fresh flag is true.
     * After the previous get, the internal copy holds a snapshot of ["A","B","C"].
     * Adding a new element "D" must NOT affect that snapshot; a subsequent
     * {@code get(0)} should still return "A".
     */
    @Test
    void getDoesNotRefreshWhenFreshFlagIsTrue() {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("A");
        strList.add("B");
        strList.add("C");
        // First access – forces a refresh
        assertEquals("B", strList.get(1));
        // fresh flag is now true; add a new element without resetting the flag
        strList.add("D");
        // The snapshot should still be the old one; get(0) must return "A"
        assertEquals("A", strList.get(0), "Snapshot should remain unchanged while fresh flag is true");
    }

    /**
     * Refresh behaviour – copy refreshed after flag reset.
     * By resetting the internal {@code fresh} flag to {@code false},
     * the next {@code get} call must rebuild the snapshot and include the
     * previously added "D".
     */
    @Test
    void getRefreshesAfterFlagReset() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("A");
        strList.add("B");
        strList.add("C");
        // First get to set fresh = true
        assertEquals("B", strList.get(1));
        // Add a new element while fresh is true
        strList.add("D");
        // Reset the flag – we can access the package‑private field directly
        strList.fresh.set(false);
        // Now a get that refers to the new element should succeed
        assertEquals("D", strList.get(3), "After resetting fresh flag, get(3) should return the newly added element 'D'");
    }

    /**
     * Normal operation – handling of {@code null} elements.
     * Insert a {@code null} at index 2 and verify that {@code get(2)} returns
     * {@code null} after a refresh.
     */
    @Test
    void getReturnsNullElement() {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("A");
        strList.add("B");
        // index 2
        strList.add(null);
        strList.add("D");
        // Force a refresh by calling get on any existing index
        assertEquals("B", strList.get(1));
        // Now retrieve the null element
        assertNull(strList.get(2), "get(2) should return null without throwing");
    }

    /**
     * Exception handling – index beyond snapshot when fresh flag is true.
     * After taking a snapshot of a two‑element list, a third element is added
     * without resetting the fresh flag. Accessing index 2 should fail because
     * the snapshot size is still 2.
     */
    @Test
    void getBeyondSnapshotThrowsWhenFreshTrue() {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("X");
        strList.add("Y");
        // Take a snapshot (fresh becomes true)
        assertEquals("Y", strList.get(1));
        // Add a third element while fresh flag stays true
        strList.add("Z");
        // Attempt to access the newly added element – should throw
        assertThrows(IndexOutOfBoundsException.class, () -> strList.get(2), "Accessing index beyond snapshot while fresh flag is true must throw IndexOutOfBoundsException");
    }

    /**
     * Parameterised test for the three simple exception scenarios
     * (empty list, negative index, index == size). Demonstrates reuse of
     * test logic while keeping the original explicit tests for readability.
     */
    @ParameterizedTest(name = "{index}: get({0}) throws {1}")
    @CsvSource({ "0, IndexOutOfBoundsException, empty list", "-1, IndexOutOfBoundsException, negative index", "1, IndexOutOfBoundsException, index equal to size" })
    void getExceptionScenarios(int index, String expectedException, String _description) {
        // Prepare list according to the scenario
        if (index == 1) {
            // case: index equal to size (size == 1)
            list.add(99);
        }
        // empty list case already satisfied when index == 0 and list is empty
        Class<? extends Throwable> ex = IndexOutOfBoundsException.class;
        assertThrows(ex, () -> list.get(index));
    }
}