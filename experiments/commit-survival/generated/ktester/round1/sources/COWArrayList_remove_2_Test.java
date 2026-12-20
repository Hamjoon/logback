package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class COWArrayList_remove_2_Test {

    private COWArrayList<Integer> cowaList;

    private Integer[] model;

    @BeforeEach
    void setupBeforeEach() {
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup references
        cowaList = null;
        model = null;
    }

    /**
     * Provides valid removal scenarios.
     *
     * Each argument consists of:
     * <ul>
     *   <li>initial list contents (String[])</li>
     *   <li>index to remove (int)</li>
     *   <li>expected element that should be returned (String)</li>
     *   <li>expected list contents after removal (String[])</li>
     * </ul>
     */
    private static Stream<Arguments> validRemovalProvider() {
        return Stream.of(// Remove element at middle index (1) from ['a','b','c']
        arguments(new String[] { "a", "b", "c" }, 1, "b", new String[] { "a", "c" }), // Remove first element (0) from ['x','y','z']
        arguments(new String[] { "x", "y", "z" }, 0, "x", new String[] { "y", "z" }), // Remove last element (size-1) from ['a','b','c']
        arguments(new String[] { "a", "b", "c" }, 2, "c", new String[] { "a", "b" }));
    }

    /**
     * Provides invalid removal scenarios that must result in
     * {@link IndexOutOfBoundsException}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>initial list contents (String[])</li>
     *   <li>index to remove (int)</li>
     * </ul>
     */
    private static Stream<Arguments> invalidRemovalProvider() {
        return Stream.of(// Negative index on a non‑empty list
        arguments(new String[] { "a", "b", "c" }, -1), // Index equal to size (out of bounds)
        arguments(new String[] { "a", "b", "c" }, 3), // Index greater than size
        arguments(new String[] { "a", "b", "c" }, 5), // Removal from an empty list
        arguments(new String[] {}, 0));
    }

    @Test
    void removeReturnsElementAndShiftsElements() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // when
        // should remove element '2'
        Integer removed = cowaList.remove(1);
        // then
        assertEquals(2, removed);
        assertEquals(2, cowaList.size());
        assertArrayEquals(new Integer[] { 1, 3 }, cowaList.toArray());
    }

    @Test
    void removeFromSingleElementListLeavesListEmpty() {
        // given
        cowaList.add(42);
        // when
        Integer removed = cowaList.remove(0);
        // then
        assertEquals(42, removed);
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        assertArrayEquals(new Integer[] {}, cowaList.toArray());
    }

    @Test
    void removeWithInvalidIndexThrowsException() {
        // given: empty list
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.remove(0));
        // given: list with two elements
        cowaList.add(10);
        cowaList.add(20);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.remove(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.remove(2));
    }

    @ParameterizedTest(name = "removeValidIndex [{index}] – remove ''{1}'' from {0}")
    @MethodSource("validRemovalProvider")
    void remove_validIndex(String[] initial, int index, String expectedRemoved, String[] expectedRemaining) throws Exception {
        // -----------------------------------------------------------------
        // Setup a fresh COWArrayList<String> with the supplied initial data
        // -----------------------------------------------------------------
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (String s : initial) {
            list.add(s);
        }
        // ---------------------------------------------------------------
        // Act: invoke the method under test
        // ---------------------------------------------------------------
        String removed = list.remove(index);
        // ---------------------------------------------------------------
        // Assert: return value and resulting list state
        // ---------------------------------------------------------------
        assertEquals(expectedRemoved, removed, "Returned element does not match expectation");
        assertArrayEquals(expectedRemaining, list.toArray(), "List contents after removal are not as expected");
        // ---------------------------------------------------------------
        // Additional behavioural check: the internal 'fresh' flag must be
        // set to true (i.e. the list is now stale) after a successful
        // modification.
        // ---------------------------------------------------------------
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        assertTrue(fresh.get(), "The 'fresh' flag should be true after a successful removal");
    }

    @ParameterizedTest(name = "removeInvalidIndex [{index}] – attempt to remove from {0}")
    @MethodSource("invalidRemovalProvider")
    void remove_invalidIndex(String[] initial, int index) {
        // -----------------------------------------------------------------
        // Setup list with the supplied initial data
        // -----------------------------------------------------------------
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (String s : initial) {
            list.add(s);
        }
        // ---------------------------------------------------------------
        // Act & Assert: removal must throw IndexOutOfBoundsException
        // ---------------------------------------------------------------
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(index), "Expected IndexOutOfBoundsException for index " + index);
    }
}
