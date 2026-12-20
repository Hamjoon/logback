package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_set_Test {

    /**
     * Model array required by the constructor – can be empty.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for each test to avoid cross‑test interference.
        model = new Integer[0];
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain.
        model = null;
        list = null;
    }

    /**
     * Reads the private {@code fresh} flag via reflection.
     *
     * @return the current value of the {@code fresh} AtomicBoolean
     */
    private boolean getFreshFlag(COWArrayList<?> cowList) {
        try {
            Field f = COWArrayList.class.getDeclaredField("fresh");
            f.setAccessible(true);
            AtomicBoolean ab = (AtomicBoolean) f.get(cowList);
            return ab.get();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access fresh flag", e);
        }
    }

    /**
     * Sets the private {@code fresh} flag via reflection.
     *
     * @param value value to set
     */
    private void setFreshFlag(COWArrayList<?> cowList, boolean value) {
        try {
            Field f = COWArrayList.class.getDeclaredField("fresh");
            f.setAccessible(true);
            AtomicBoolean ab = (AtomicBoolean) f.get(cowList);
            ab.set(value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set fresh flag", e);
        }
    }

    private static Stream<Arguments> validSetProvider() {
        return Stream.of(// Replace element at a valid middle index.
        arguments("Replace element at a valid middle index", 1, 42, 2, new Integer[] { 1, 42, 3 }, false), // Replace the first element.
        arguments("Replace the first element", 0, 99, 1, new Integer[] { 99, 2, 3 }, false), // Replace the last element with null.
        arguments("Replace the last element with null", 2, null, 3, new Integer[] { 1, 2, null }, false), // Replacing with the same value (no visible change).
        arguments("Replace element with the same value", 1, 2, 2, new Integer[] { 1, 2, 3 }, false), // List contains null – replace it with a non‑null value.
        arguments("Replace a null element with a non‑null value", 0, 5, null, new Integer[] { 5, 2, 3 }, false));
    }

    private static Stream<Arguments> indexOutOfBoundsProvider() {
        return Stream.of(arguments("Negative index", -1, 10, false), arguments("Index equal to size", 3, 10, false), arguments("Index far beyond size", 100, 10, false), arguments("Set after clear (empty list)", 0, 10, true));
    }

    @Test
    void setReturnsPreviousElement() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        Integer previous = list.set(1, 99);
        // then
        assertEquals(20, previous, "set should return the element previously at the index");
        assertEquals(99, list.get(1), "element at index 1 should be replaced with the new value");
        assertEquals(3, list.size(), "size must remain unchanged after set");
    }

    @Test
    void setUpdatesTypedArrayView() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // when
        list.set(0, 100);
        Integer[] array = list.asTypedArray();
        // then
        assertArrayEquals(new Integer[] { 100, 2, 3 }, array, "asTypedArray should reflect the modification performed by set");
    }

    @Test
    void setThrowsIndexOutOfBoundsWhenNegativeIndex() {
        // given
        list.add(5);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, 0), "set with a negative index must throw IndexOutOfBoundsException");
    }

    @Test
    void setThrowsIndexOutOfBoundsWhenIndexEqualsSize() {
        // given
        list.add(5);
        // size == 2
        list.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, 0), "set with an index equal to size must throw IndexOutOfBoundsException");
    }

    @Test
    void setOnEmptyListThrowsException() {
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(0, 42), "set on an empty list must throw IndexOutOfBoundsException");
    }

    /**
     * Valid set operations – covers normal replacement, first‑element replacement,
     * replacement with {@code null}, and replacement with the same value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validSetProvider")
    void validSetOperations(String description, int index, Integer element, Integer expectedReturn, Integer[] expectedList, Boolean expectedFreshAfter) {
        // initialise list with [1,2,3] (or with a null as required by the case)
        list.add(1);
        list.add(2);
        list.add(3);
        // adjust initial state for the "list contains null" case
        if (description.contains("null")) {
            // now list is [null,2,3]
            list.set(0, null);
        }
        // capture fresh flag before operation (only needed for fresh‑flag tests)
        boolean freshBefore = getFreshFlag(list);
        // when
        Integer returned = list.set(index, element);
        // then
        assertEquals(expectedReturn, returned, "set should return the element previously at the given index");
        assertArrayEquals(expectedList, list.toArray(), "list contents after set must match expected state");
        assertEquals(3, list.size(), "size must stay unchanged after a successful set");
        // verify fresh flag behaviour if the expectation is provided
        if (expectedFreshAfter != null) {
            assertEquals(expectedFreshAfter, getFreshFlag(list), "fresh flag should be " + expectedFreshAfter + " after set");
        } else {
            // otherwise just ensure it is false (the default behaviour after modification)
            assertFalse(getFreshFlag(list), "fresh flag should be false after modification");
        }
        // sanity check that the flag was indeed changed when it started as true
        if (freshBefore && expectedFreshAfter != null) {
            assertTrue(freshBefore && !expectedFreshAfter, "fresh flag should transition from true to false");
        }
    }

    /**
     * Index‑out‑of‑bounds scenarios – negative index, index equal to size,
     * far beyond size, and after {@code clear()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("indexOutOfBoundsProvider")
    void indexOutOfBoundsScenarios(String description, int index, Integer element, boolean clearBefore) {
        // initialise list with [1,2,3] unless we need an empty list
        if (!clearBefore) {
            list.add(1);
            list.add(2);
            list.add(3);
        } else {
            // clear to produce an empty list
            list.add(1);
            list.clear();
        }
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(index, element), description);
    }

    /**
     * Fresh flag behaviour – verifies that a freshly created list starts with
     * {@code fresh == true} and that {@code set} marks it stale.
     */
    @Test
    void freshFlagBehaviour() throws Exception {
        // Populate the list so that it is considered "fresh"
        list.add(1);
        list.add(2);
        list.add(3);
        // Force the fresh flag to true (simulating a freshly created list)
        setFreshFlag(list, true);
        assertTrue(getFreshFlag(list), "fresh flag should be true before set");
        // Perform a set operation
        Integer previous = list.set(1, 55);
        assertEquals(2, previous, "previous element should be returned");
        // Verify that the flag has been turned to false
        assertFalse(getFreshFlag(list), "fresh flag must be false after set");
    }

    /**
     * Verify that {@link COWArrayList#asTypedArray()} reflects a change made via {@code set}.
     */
    @Test
    void asTypedArrayReflectsSetChange() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // when
        Integer returned = list.set(2, 99);
        Integer[] typedArray = list.asTypedArray();
        // then
        assertEquals(3, returned, "set should return the previous element");
        assertArrayEquals(new Integer[] { 1, 2, 99 }, typedArray, "asTypedArray must contain the updated element");
    }
}
