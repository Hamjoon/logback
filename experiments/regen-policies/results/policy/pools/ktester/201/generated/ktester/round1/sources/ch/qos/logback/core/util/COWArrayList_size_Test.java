package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class COWArrayList_size_Test {

    private COWArrayList<Integer> list;

    private Integer[] model;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh instance
        model = new Integer[0];
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear reference for GC; not strictly required
        list = null;
        model = null;
    }

//     private static Stream<Arguments> removeScenarios() {
//         return Stream.of(// Scenario 1: remove by index
//         Arguments.of("Remove element at index 1; size should become 2", (Runnable) () -> list.remove(1), 2), // Scenario 2: remove by object twice
//         Arguments.of("Remove element by object twice; size should become 1", (Runnable) () -> {
//             // removes 100
//             list.remove(Integer.valueOf(100));
//             // removes 200 (now at index 0)
//             list.remove(Integer.valueOf(200));
//         }, 1));
//     }

    @Test
    void sizeOnEmptyListShouldBeZero() {
        assertEquals(0, list.size(), "Size of a newly created list must be 0");
    }

    @Test
    void sizeAfterAddingElementsShouldReflectCount() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size(), "Size should match number of added elements");
    }

    @Test
    void sizeAfterAddingAndRemovingElementsShouldUpdateCorrectly() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals(3, list.size());
        // remove element 2
        list.remove(Integer.valueOf(2));
        assertEquals(2, list.size());
        list.clear();
        assertEquals(0, list.size(), "Size after clear should be 0");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeWhenEmpty
     * -------------------------------------------------------------- */
    @Test
    void testSizeWhenEmpty() {
        // A newly created COWArrayList should report size 0.
        assertEquals(0, list.size(), "Size of a newly created list must be 0");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeAfterSingleAdd
     * -------------------------------------------------------------- */
    @Test
    void testSizeAfterSingleAdd() {
        // After adding one element via add(E), size() must return 1.
        list.add(42);
        assertEquals(1, list.size(), "Size should be 1 after a single add");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeAfterMultipleAdds
     * -------------------------------------------------------------- */
    @Test
    void testSizeAfterMultipleAdds() {
        // Add five distinct elements using add(int, E) at various positions.
        // [10]
        list.add(0, 10);
        // [10,20]
        list.add(1, 20);
        // [10,15,20]
        list.add(1, 15);
        // [5,10,15,20]
        list.add(0, 5);
        // [5,10,15,20,25]
        list.add(4, 25);
        assertEquals(5, list.size(), "Size should reflect total number of added elements (5)");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeAfterAddAll
     * -------------------------------------------------------------- */
    @Test
    void testSizeAfterAddAll() {
        // Add a collection of four elements with addAll(Collection) and verify size() returns 4.
        Collection<Integer> toAdd = Arrays.asList(1, 2, 3, 4);
        list.addAll(toAdd);
        assertEquals(4, list.size(), "Size should be 4 after addAll of four elements");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeAfterRemove
     *  Two scenarios are covered via a parameterized test.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("removeScenarios")
    void testSizeAfterRemove(String description, Runnable actions, int expectedSize) {
        // Populate the list with three elements first.
        list.addAll(Arrays.asList(100, 200, 300));
        // Perform the scenario‑specific actions (remove by index or by object).
        actions.run();
        // Verify the final size matches the expectation.
        assertEquals(expectedSize, list.size(), description);
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeAfterClear
     * -------------------------------------------------------------- */
    @Test
    void testSizeAfterClear() {
        // Add several elements, call clear(), and confirm size() returns 0.
        list.addAll(Arrays.asList(7, 8, 9, 10));
        assertFalse(list.isEmpty(), "List should not be empty before clear");
        list.clear();
        assertEquals(0, list.size(), "Size after clear should be 0");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeAfterConcurrentModification
     * -------------------------------------------------------------- */
    @Test
    void testSizeAfterConcurrentModification() throws InterruptedException {
        // Pre‑populate with one element.
        list.add(0);
        // Two threads each add one element.
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(2);
        Runnable addTask = () -> {
            try {
                list.add(1);
            } finally {
                latch.countDown();
            }
        };
        executor.submit(addTask);
        executor.submit(addTask);
        // Wait for both threads to finish.
        latch.await();
        executor.shutdownNow();
        // Expect three elements total (the original + two added concurrently).
        assertEquals(3, list.size(), "Size should reflect all concurrent modifications (expected 3)");
    }

    /* --------------------------------------------------------------
     *  Test group: testSizeUnchangedAfterFailedAddNull
     * -------------------------------------------------------------- */
    @Test
    void testSizeUnchangedAfterFailedAddNull() {
        // Attempt to add a null element; CopyOnWriteArrayList throws NPE.
        assertThrows(NullPointerException.class, () -> list.add(null), "Adding null should throw NullPointerException");
        // Size must remain unchanged (still 0).
        assertEquals(0, list.size(), "Size should remain 0 after failed null add");
    }
}