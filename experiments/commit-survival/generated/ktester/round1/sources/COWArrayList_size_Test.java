package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_size_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference is cleared between tests.
        list = null;
    }

    /**
     * Supplies the mutation scenarios derived from the JSON test cases.
     *
     * @return a stream of {@link Arguments} (description, mutator, expectedSize)
     */
    private static Stream<Arguments> sizeScenarioProvider() {
        return Stream.of(// 1. Newly created list – already covered by explicit test but kept for completeness.
        Arguments.of("When a newly created COWArrayList is empty, size() should return 0.", (Consumer<COWArrayList<Integer>>) lst -> {
        }, // No mutation.
        0), // 2. After adding a single element via add(E)
        Arguments.of("After adding a single element via add(E), size() should return 1.", (Consumer<COWArrayList<Integer>>) lst -> lst.add(42), 1), // 3. After adding five elements (using add(E) repeatedly)
        Arguments.of("After adding five elements (using add(E) repeatedly), size() should return 5.", (Consumer<COWArrayList<Integer>>) lst -> {
            lst.add(1);
            lst.add(2);
            lst.add(3);
            lst.add(4);
            lst.add(5);
        }, 5), // 4. After adding five elements then removing two (using remove(int))
        Arguments.of("After adding five elements then removing two (using remove(int)), size() should return 3.", (Consumer<COWArrayList<Integer>>) lst -> {
            lst.add(10);
            lst.add(20);
            lst.add(30);
            lst.add(40);
            lst.add(50);
            lst.remove(0);
            lst.remove(0);
        }, // Remove by index – remove the first two elements.
        // after previous removal, original index 1 becomes 0
        3), // 5. After adding elements and then calling clear()
        Arguments.of("After adding elements and then calling clear(), size() should return 0.", (Consumer<COWArrayList<Integer>>) lst -> {
            lst.add(7);
            lst.add(8);
            lst.add(9);
            lst.clear();
        }, 0));
    }

    @Test
    void sizeIsZeroWhenListIsEmpty() {
        assertEquals(0, list.size(), "Size of a newly created list should be 0");
    }

    @Test
    void sizeReflectsNumberOfAddedElements() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size(), "Size should match the number of added elements");
    }

    @Test
    void sizeDecreasesAfterRemovingElements() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals(3, list.size());
        // remove by object
        list.remove(Integer.valueOf(2));
        assertEquals(2, list.size(), "Size should decrease after a successful remove");
        // remove by index
        list.remove(0);
        assertEquals(1, list.size(), "Size should decrease after removing by index");
    }

    @Test
    void sizeIsZeroAfterClear() {
        list.add(5);
        list.add(6);
        assertEquals(2, list.size());
        list.clear();
        assertEquals(0, list.size(), "Size should be 0 after clear()");
    }

    @Test
    void sizeRemainsConsistentAcrossMultipleCalls() {
        list.add(100);
        list.add(200);
        int firstCall = list.size();
        int secondCall = list.size();
        assertEquals(firstCall, secondCall, "Consecutive size() calls should return the same value when no modification occurs");
    }

    /**
     * Executes a series of mutation scenarios (add, remove, clear) and verifies
     * that {@link COWArrayList#size()} returns the expected value.
     *
     * @param description human‑readable description of the scenario
     * @param mutator    a {@link Consumer} that mutates the list according to the scenario
     * @param expected   the size that should be observed after the mutation
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sizeScenarioProvider")
    void sizeVariousScenarios(String description, Consumer<COWArrayList<Integer>> mutator, int expected) {
        // Apply the scenario‑specific mutations on a fresh list instance.
        mutator.accept(list);
        // Verify that size() reflects the expected number of elements.
        assertEquals(expected, list.size(), () -> "After scenario \"" + description + "\" the size should be " + expected);
    }
}
