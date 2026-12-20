package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_add_2_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        cowaList = null;
    }

    /**
     * Supplies normal‑addition test data.
     *
     * Each argument consists of:
     *   - index to add at
     *   - element to add
     *   - expected size after insertion
     *   - expected array snapshot after insertion
     */
    private static Stream<Arguments> normalAdditionProvider() {
        return Stream.of(// Add element to an empty list at index 0
        arguments(0, 10, new Integer[] { 10 }), // Prepare list [10,20] then insert 30 at index 1 -> [10,30,20]
        arguments(1, 30, new Integer[] { 10, 30, 20 }), // Add element at the end of the list (index == size)
        arguments(3, 40, new Integer[] { 10, 20, 30, 40 }));
    }

    /**
     * Supplies boundary‑condition test data.
     *
     * Each argument consists of:
     *   - index
     *   - element (may be {@code null})
     *   - expected exception class
     *   - description for readability
     */
    private static Stream<Arguments> boundaryConditionProvider() {
        return Stream.of(arguments(0, null, NullPointerException.class, "Attempt to add a null element should throw NullPointerException"), arguments(-1, 50, IndexOutOfBoundsException.class, "Negative index should cause IndexOutOfBoundsException"), arguments(5, 60, IndexOutOfBoundsException.class, "Index greater than current size should cause IndexOutOfBoundsException"));
    }

    @Test
    void addAtZeroIndexOnEmptyList() {
        // given
        int index = 0;
        Integer element = 42;
        // when
        cowaList.add(index, element);
        // then
        assertEquals(1, cowaList.size(), "size should be 1 after adding one element");
        assertEquals(element, cowaList.get(0), "element should be stored at index 0");
        assertArrayEquals(new Integer[] { element }, cowaList.asTypedArray(), "asTypedArray should reflect the added element");
    }

    @Test
    void addAtMiddleShiftsElements() {
        // given
        // list = [1]
        cowaList.add(0, 1);
        // list = [1, 3]
        cowaList.add(1, 3);
        // when
        // insert 2 at index 1 -> [1, 2, 3]
        cowaList.add(1, 2);
        // then
        assertEquals(3, cowaList.size(), "size should be 3 after three additions");
        assertEquals(Integer.valueOf(1), cowaList.get(0));
        assertEquals(Integer.valueOf(2), cowaList.get(1));
        assertEquals(Integer.valueOf(3), cowaList.get(2));
        assertArrayEquals(new Integer[] { 1, 2, 3 }, cowaList.asTypedArray(), "asTypedArray should reflect the correct order after insertion");
    }

    @Test
    void addWithInvalidIndexThrowsException() {
        // given
        // list now has one element
        cowaList.add(0, 10);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.add(2, 20), "Adding at an index greater than size should throw IndexOutOfBoundsException");
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.add(-1, 30), "Adding at a negative index should throw IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] Normal addition – index={0}, element={1}")
    @MethodSource("normalAdditionProvider")
    void testNormalAddition(int index, Integer element, Integer[] expectedArray) {
        // -----------------------------------------------------------------
        // Arrange – build the prerequisite list state for the second case
        // -----------------------------------------------------------------
        if (expectedArray.length > 1) {
            // For the second and third cases we need a pre‑populated list.
            // The expectedArray already contains the final state, so we
            // add the elements that should exist *before* the operation.
            // The logic below derives the pre‑state by removing the element
            // that will be inserted at the supplied index.
            Integer[] preState = new Integer[expectedArray.length - 1];
            System.arraycopy(expectedArray, 0, preState, 0, index);
            System.arraycopy(expectedArray, index + 1, preState, index, expectedArray.length - index - 1);
            for (int i = 0; i < preState.length; i++) {
                cowaList.add(i, preState[i]);
            }
        }
        // -------------------------------------------------
        // Act – perform the insertion under test
        // -------------------------------------------------
        cowaList.add(index, element);
        // -------------------------------------------------
        // Assert – verify size, element order and array view
        // -------------------------------------------------
        assertEquals(expectedArray.length, cowaList.size(), "List size should match the expected array length after insertion");
        assertArrayEquals(expectedArray, cowaList.asTypedArray(), "asTypedArray() must reflect the expected ordering");
        // Additional sanity check: each element is at the correct index
        for (int i = 0; i < expectedArray.length; i++) {
            assertEquals(expectedArray[i], cowaList.get(i), "Element at index " + i + " should match expected value");
        }
    }

    @ParameterizedTest(name = "[{index}] Boundary condition – {3}")
    @MethodSource("boundaryConditionProvider")
    void testBoundaryConditions(int index, Integer element, Class<? extends Throwable> expectedException, String description) {
        // For the "index 5" case we need a list of size < 5.
        // An empty list suffices because any index > 0 is out of bounds.
        // No extra arrangement required.
        // Act & Assert
        assertThrows(expectedException, () -> cowaList.add(index, element), description);
    }

    @Test
    void addInvokesMarkAsStale_andFreshFlagBecomesFalse() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – force the internal 'fresh' flag to true via reflection
        // -----------------------------------------------------------------
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowaList);
        // simulate a "fresh" state before modification
        fresh.set(true);
        // -----------------------------------------------------------------
        // Act – perform a normal add operation
        // -----------------------------------------------------------------
        cowaList.add(0, 100);
        // -----------------------------------------------------------------
        // Assert – the flag must be false after the call (markAsStale executed)
        // -----------------------------------------------------------------
        assertFalse(fresh.get(), "The 'fresh' flag should be false after add(int, E) because markAsStale() must be invoked");
    }
}
