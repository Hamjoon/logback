package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_add_2_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    /**
     * Helper that converts the {@link COWArrayList} to a plain {@link Object[]}
     * using its {@code toArray()} method. This avoids casting warnings in the
     * test code.
     */
    private static Object[] toArray(COWArrayList<Integer> cowList) {
        return cowList.toArray();
    }

    /* --------------------------------------------------------------
     *  Helper to read the private AtomicBoolean 'fresh' field.
     * -------------------------------------------------------------- */
    private static boolean isFresh(COWArrayList<?> cowList) throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowList);
        return fresh.get();
    }

    /* --------------------------------------------------------------
     *  Successful insertion scenarios (size, order, fresh flag).
     * -------------------------------------------------------------- */
    private static Stream<Arguments> successfulAddProvider() {
        return Stream.of(// 1. Add to empty list at index 0
        Arguments.of("Add to empty list", new Integer[] {}, 0, 42, new Integer[] { 42 }, 1), // 2. Add at beginning of a non‑empty list
        Arguments.of("Add at beginning", new Integer[] { 1, 2, 3 }, 0, 0, new Integer[] { 0, 1, 2, 3 }, 4), // 3. Add at the end (index == size)
        Arguments.of("Add at end", new Integer[] { 1, 2, 3 }, 3, 4, new Integer[] { 1, 2, 3, 4 }, 4), // 4. Add in the middle
        Arguments.of("Add in middle", new Integer[] { 1, 3, 4 }, 1, 2, new Integer[] { 1, 2, 3, 4 }, 4), // 5. Verify fresh flag after a generic successful add
        Arguments.of("Fresh flag after successful add", new Integer[] { 1, 2, 3, 4 }, 2, 77, new Integer[] { 1, 2, 77, 3, 4 }, 5));
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – ensure the flag is still set to false.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> exceptionAddProvider() {
        return Stream.of(// Null element – CopyOnWriteArrayList throws NPE
        Arguments.of("Add null element", new Integer[] {}, 0, null, NullPointerException.class), // Negative index
        Arguments.of("Negative index", new Integer[] {}, -1, 99, IndexOutOfBoundsException.class), // Index greater than size
        Arguments.of("Index greater than size", new Integer[] { 1, 2, 3, 4 }, 5, 99, IndexOutOfBoundsException.class));
    }

    @Test
    void addAtZeroOnEmptyList() {
        list.add(0, 5);
        assertEquals(1, list.size(), "Size should be 1 after adding one element");
        assertEquals(5, list.get(0), "Element at index 0 should be the inserted value");
    }

    @Test
    void addAtEndOfList() {
        // list: [1]
        list.add(0, 1);
        // list: [1, 2]
        list.add(1, 2);
        assertEquals(2, list.size(), "Size should be 2 after two insertions");
        assertArrayEquals(new Integer[] { 1, 2 }, toArray(list), "Elements should be in insertion order");
    }

    @Test
    void addInMiddleOfList() {
        // [1]
        list.add(0, 1);
        // [1, 3]
        list.add(1, 3);
        // insert 2 at index 1 -> [1, 2, 3]
        list.add(1, 2);
        assertEquals(3, list.size(), "Size should be 3 after three insertions");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, toArray(list), "Elements should reflect the middle insertion");
    }

    @Test
    void addNegativeIndexThrowsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(-1, 10), "Adding with a negative index should throw IndexOutOfBoundsException");
    }

    @Test
    void addIndexGreaterThanSizeThrowsException() {
        // List is empty, valid indices are only 0.
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(1, 10), "Adding with an index greater than size should throw IndexOutOfBoundsException");
    }

    @Test
    void asTypedArrayReflectsAddedElements() {
        list.add(0, 7);
        list.add(1, 8);
        Integer[] typedArray = list.asTypedArray();
        assertArrayEquals(new Integer[] { 7, 8 }, typedArray, "asTypedArray should return the current snapshot of the list");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("successfulAddProvider")
    void addSuccessfulScenarios(String description, Integer[] initial, int index, Integer element, Integer[] expectedArray, int expectedSize) throws Exception {
        // pre‑populate the list according to the test case
        for (int i = 0; i < initial.length; i++) {
            list.add(i, initial[i]);
        }
        // perform the operation under test
        list.add(index, element);
        // verify size and ordering
        assertEquals(expectedSize, list.size(), "Size mismatch after add operation");
        assertArrayEquals(expectedArray, toArray(list), "List contents mismatch after add operation");
        // verify that the list is marked as stale (fresh == false)
        assertFalse(isFresh(list), "The 'fresh' flag must be false after a successful add");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionAddProvider")
    void addExceptionScenarios(String description, Integer[] initial, int index, Integer element, Class<? extends Throwable> expectedException) throws Exception {
        // pre‑populate the list
        for (int i = 0; i < initial.length; i++) {
            list.add(i, initial[i]);
        }
        // attempt the add and capture the exception
        Throwable thrown = assertThrows(expectedException, () -> list.add(index, element), "Expected exception was not thrown");
        // sanity‑check that the thrown exception is of the expected type
        assertTrue(expectedException.isInstance(thrown), "Thrown exception type mismatch");
        // after the exception, the list must be marked stale (fresh == false)
        assertFalse(isFresh(list), "The 'fresh' flag must be false after a failed add");
    }
}
