package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class COWArrayList_get_Test {

    private Integer[] model;

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // start each test with a fresh, empty list
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to help GC; not strictly required
        cowaList.clear();
    }

    /**
     * Helper to build a list from a var‑args array of values.
     */
    private void populateList(Integer... values) {
        for (Integer v : values) {
            cowaList.add(v);
        }
    }

    private static Stream<Arguments> normalRetrievalProvider() {
        return Stream.of(Arguments.of(new Integer[] { 0 }, 0, "alpha"), Arguments.of(new Integer[] { 0, 1, 2 }, 2, "gamma"));
    }

    private static Stream<Arguments> freshAfterAddProvider() {
        return Stream.of(// List ["a","b"], then add "c", get index 2 -> "c"
        Arguments.of(new String[] { "a", "b" }, "c", 2, "c"));
    }

    // overload to handle the insert‑at‑front case
    private void testFreshAfterAdd(String[] initial, String added, int getIdx, String expected, boolean insertAtFront) {
        // Populate with initial values (store hash codes)
        for (String s : initial) {
            cowaList.add(s.hashCode());
        }
        // Perform a normal add (adds at the end)
        cowaList.add(added.hashCode());
        // At this point the implementation should have set fresh = false.
        // Verify that get triggers a refresh and returns the newly added element.
        Integer result = cowaList.get(getIdx);
        assertEquals(expected.hashCode(), result.intValue(), "After add, expected element '" + expected + "' at index " + getIdx);
    }

    private static Stream<Arguments> freshAfterRemoveProvider() {
        return Stream.of(// Start ["a","b","c"], remove(0) -> ["b","c"], get(1) -> "c"
        Arguments.of(new String[] { "a", "b", "c" }, 0, 1, "c"));
    }

    private static Stream<Arguments> outOfBoundsProvider() {
        return Stream.of(// List ["a","b","c"], request index 3
        Arguments.of(new String[] { "a", "b", "c" }, 3), // Same list, request index -1
        Arguments.of(new String[] { "a", "b", "c" }, -1));
    }

    @Test
    @DisplayName("get(0) returns the element that was added")
    void getSingleElement() {
        cowaList.add(42);
        assertEquals(42, cowaList.get(0));
    }

    @Test
    @DisplayName("get(i) returns correct element for multiple additions")
    void getMultipleElements() {
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        assertEquals(10, cowaList.get(0));
        assertEquals(20, cowaList.get(1));
        assertEquals(30, cowaList.get(2));
    }

    @Test
    @DisplayName("list reflects modifications after a previous get call")
    void getAfterModification() {
        cowaList.add(1);
        // first read – forces a copy to be created internally
        assertEquals(1, cowaList.get(0));
        // modify the underlying list
        cowaList.add(2);
        cowaList.add(3);
        // subsequent reads must see the new elements
        assertEquals(2, cowaList.get(1));
        assertEquals(3, cowaList.get(2));
    }

    @Test
    @DisplayName("clear then add works and get returns new element")
    void getAfterClearAndAdd() {
        cowaList.add(5);
        assertEquals(5, cowaList.get(0));
        cowaList.clear();
        // after clear, the list is empty – any get should fail
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(0));
        cowaList.add(99);
        assertEquals(99, cowaList.get(0));
    }

    @Test
    @DisplayName("get with negative or out‑of‑range index throws IndexOutOfBoundsException")
    void getInvalidIndex() {
        cowaList.add(7);
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(1));
    }

    @ParameterizedTest(name = "[{index}] Normal retrieval, fresh=false, index={1}")
    @MethodSource("normalRetrievalProvider")
    @DisplayName("Normal Retrieval – fresh flag already false")
    void testNormalRetrieval(Integer[] initialValues, int index, String expected) {
        // Populate the list with the supplied values (as strings via a map)
        // For simplicity we use Integer values that map to the expected strings.
        // 0 -> "alpha", 1 -> "beta", 2 -> "gamma"
        cowaList.clear();
        for (Integer v : initialValues) {
            switch(v) {
                case 0 ->
                    cowaList.add("alpha".hashCode());
                case 1 ->
                    cowaList.add("beta".hashCode());
                case 2 ->
                    cowaList.add("gamma".hashCode());
                default ->
                    cowaList.add(v);
            }
        }
        // Ensure the fresh flag is false (the default state after modifications)
        cowaList.fresh.set(false);
        // Retrieve and verify – we compare the hashed string back to the expected
        Integer result = cowaList.get(index);
        assertEquals(expected.hashCode(), result.intValue(), "Expected element '" + expected + "' at index " + index);
    }

    @ParameterizedTest(name = "[{index}] Fresh after add, get({2}) = {3}")
    @MethodSource("freshAfterAddProvider")
    @DisplayName("Fresh flag triggers refresh after add")
    void testFreshAfterAdd(String[] initial, String added, int getIdx, String expected) {
        testFreshAfterAdd(initial, added, getIdx, expected, false);
    }

    @ParameterizedTest(name = "[{index}] Fresh after remove, get({2}) = {3}")
    @MethodSource("freshAfterRemoveProvider")
    @DisplayName("Fresh flag triggers refresh after remove")
    void testFreshAfterRemove(String[] initial, int removeIdx, int getIdx, String expected) {
        // Populate the list
        for (String s : initial) {
            cowaList.add(s.hashCode());
        }
        // Remove element – this should set fresh = false inside the implementation
        cowaList.remove(removeIdx);
        // Verify that get sees the refreshed state
        Integer result = cowaList.get(getIdx);
        assertEquals(expected.hashCode(), result.intValue(), "After remove, expected element '" + expected + "' at index " + getIdx);
    }

    @ParameterizedTest(name = "[{index}] Out‑of‑bounds get({1}) throws")
    @MethodSource("outOfBoundsProvider")
    @DisplayName("Index out of bounds")
    void testIndexOutOfBounds(String[] initial, int index) {
        for (String s : initial) {
            cowaList.add(s.hashCode());
        }
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(index), "Expected IndexOutOfBoundsException for index " + index);
    }

    @Test
    @DisplayName("Empty list retrieval throws IndexOutOfBoundsException")
    void testEmptyListRetrieval() {
        assertTrue(cowaList.isEmpty(), "List should be empty at start of test");
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(0), "Getting any element from an empty list must throw");
    }

    @Test
    @DisplayName("Fresh flag already true without prior modification")
    void testFreshAlreadyTrue() {
        // Populate with ["alpha","beta","gamma"]
        cowaList.add("alpha".hashCode());
        cowaList.add("beta".hashCode());
        cowaList.add("gamma".hashCode());
        // Manually set fresh = true to simulate an external change
        cowaList.fresh.set(true);
        // get(1) should trigger a refresh and return "beta"
        Integer result = cowaList.get(1);
        assertEquals("beta".hashCode(), result.intValue(), "When fresh flag is true, get(1) must return 'beta'");
    }
}
