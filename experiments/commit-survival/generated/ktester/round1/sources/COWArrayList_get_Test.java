package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_get_Test {

    /**
     * Model array required by the constructor – can be empty because the
     *  class copies its contents on demand.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for each test to guarantee isolation.
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but mirrors the
        // original template and makes the intent clear.
        cowaList.clear();
    }

    /**
     * Helper to read the private {@code fresh} flag via reflection.
     */
    private static boolean isFresh(COWArrayList<?> list) {
        try {
            Field freshField = COWArrayList.class.getDeclaredField("fresh");
            freshField.setAccessible(true);
            // The field is an AtomicBoolean
            java.util.concurrent.atomic.AtomicBoolean ab = (java.util.concurrent.atomic.AtomicBoolean) freshField.get(list);
            return ab.get();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(0, 100, "firstElement"), Arguments.of(1, 200, "secondElement"));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of(-1, "negative index"), Arguments.of(2, "index equal to size"), Arguments.of(100, "far beyond size"));
    }

    /**
     * Simple case – retrieve the only element that has been added.
     */
    @Test
    void getSingleElement() {
        cowaList.add(42);
        assertEquals(42, cowaList.get(0));
    }

    /**
     * Verify that {@code get} works after several modifications.
     */
    @Test
    void getAfterMultipleAdds() {
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        assertAll(() -> assertEquals(10, cowaList.get(0)), () -> assertEquals(20, cowaList.get(1)), () -> assertEquals(30, cowaList.get(2)));
    }

    /**
     * Ensure that removing an element updates the internal copy and that
     *  {@code get} reflects the new ordering.
     */
    @Test
    void getAfterRemoval() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // list now [1,3]
        cowaList.remove(Integer.valueOf(2));
        assertAll(() -> assertEquals(1, cowaList.get(0)), () -> assertEquals(3, cowaList.get(1)));
    }

    /**
     * {@code get} must throw {@link IndexOutOfBoundsException} when the
     *  requested index is negative or greater than or equal to {@code size()}.
     */
    @Test
    void getWithInvalidIndexThrows() {
        cowaList.add(5);
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(-1));
        // index equal to size
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(1));
        // index far beyond size
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(100));
    }

    /**
     * When the list is empty, any call to {@code get} should fail with
     *  {@link IndexOutOfBoundsException}.
     */
    @Test
    void getFromEmptyListThrows() {
        assertTrue(cowaList.isEmpty(), "List should be empty before the test");
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(0));
    }

    /**
     * Normal behavior – successful retrieval and verification of the
     *  internal {@code fresh} flag.
     */
    @ParameterizedTest(name = "{index}: get({0}) returns {1}")
    @MethodSource("normalBehaviorProvider")
    void normalBehaviorSuccessfulRetrieval(int index, Integer expected, String description) {
        // Arrange
        // firstElement
        cowaList.add(100);
        // secondElement
        cowaList.add(200);
        // Act & Assert
        // Before any get call the copy is not fresh
        assertFalse(isFresh(cowaList), "fresh should be false before first get");
        Integer result = cowaList.get(index);
        assertEquals(expected, result, description);
        // After the first get the copy becomes fresh and stays fresh for subsequent gets
        assertTrue(isFresh(cowaList), "fresh should be true after get");
    }

    /**
     * Boundary conditions – index out of range.
     */
    @ParameterizedTest(name = "{index}: get({0}) throws IndexOutOfBoundsException")
    @MethodSource("outOfRangeProvider")
    void boundaryIndexOutOfRange(int index, String description) {
        // Arrange
        cowaList.add(10);
        // list size = 2
        cowaList.add(20);
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(index), description);
    }

    /**
     * Empty list – any get should fail.
     */
    @Test
    void emptyListGetThrows() {
        assertTrue(cowaList.isEmpty(), "List must be empty");
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(0), "Calling get(0) on an empty list must throw");
    }

    /**
     * Refresh after mutation – stale copy handling (add after a fresh get).
     */
    @Test
    void refreshAfterAddInvalidatesCopy() {
        // Add three elements
        // firstElement
        cowaList.add(1);
        // secondElement
        cowaList.add(2);
        // thirdElement
        cowaList.add(3);
        // First get makes the internal copy fresh
        assertEquals(1, cowaList.get(0));
        assertTrue(isFresh(cowaList), "fresh should be true after first get");
        // Adding a fourth element should reset the fresh flag
        // fourthElement
        cowaList.add(4);
        assertFalse(isFresh(cowaList), "fresh must be false after mutation");
        // get(2) should trigger a refresh and return the original third element (value 3)
        assertEquals(3, cowaList.get(2));
        assertTrue(isFresh(cowaList), "fresh should be true after refresh");
    }

    /**
     * Refresh after mutation – stale copy handling (remove after a fresh get).
     */
    @Test
    void refreshAfterRemovalInvalidatesCopy() {
        // Add two elements
        // firstElement
        cowaList.add(10);
        // secondElement
        cowaList.add(20);
        // First get makes copy fresh
        assertEquals(10, cowaList.get(0));
        assertTrue(isFresh(cowaList), "fresh should be true after first get");
        // Remove the element at index 0; this should reset the fresh flag
        cowaList.remove(0);
        assertFalse(isFresh(cowaList), "fresh must be false after removal");
        // Now get(0) should refresh and return the element that was originally at index 1
        assertEquals(20, cowaList.get(0));
        assertTrue(isFresh(cowaList), "fresh should be true after refresh");
    }

    /**
     * Clear operation – subsequent get must fail.
     */
    @Test
    void clearThenGetThrows() {
        // Add a single element and make the copy fresh
        cowaList.add(999);
        assertEquals(999, cowaList.get(0));
        assertTrue(isFresh(cowaList), "fresh should be true after get");
        // Clear the list – this also resets the fresh flag
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list should be empty after clear");
        assertFalse(isFresh(cowaList), "fresh must be false after clear");
        // Any get should now throw
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.get(0), "get after clear must throw");
    }
}