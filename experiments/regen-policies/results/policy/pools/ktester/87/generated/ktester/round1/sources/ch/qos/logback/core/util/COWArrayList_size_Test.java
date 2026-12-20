package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class COWArrayList_size_Test {

    /**
     * Model array required by the constructor – an empty array is sufficient.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test interference.
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references survive between tests.
        cowaList = null;
        model = null;
    }

    @Test
    void sizeIsZeroWhenListIsEmpty() {
        assertEquals(0, cowaList.size(), "A newly created COWArrayList should report size 0");
    }

    @Test
    void sizeReflectsNumberOfAddedElements() {
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        assertEquals(3, cowaList.size(), "Size should equal the number of elements added");
    }

    @Test
    void sizeDecreasesAfterRemoval() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        assertEquals(3, cowaList.size(), "Pre‑condition check");
        // Remove by index
        // removes element '2'
        cowaList.remove(1);
        assertEquals(2, cowaList.size(), "Size should decrement after removing an element by index");
        // Remove by object
        cowaList.remove(Integer.valueOf(3));
        assertEquals(1, cowaList.size(), "Size should decrement after removing an element by object");
    }

    @Test
    void sizeIsZeroAfterClear() {
        cowaList.add(5);
        cowaList.add(6);
        assertEquals(2, cowaList.size(), "Pre‑condition check");
        cowaList.clear();
        assertEquals(0, cowaList.size(), "Size should be zero after clear() is called");
    }

    @Test
    void sizeDoesNotChangeWhenAddingExistingElementWithAddIfAbsent() {
        cowaList.add(42);
        assertEquals(1, cowaList.size(), "Pre‑condition check");
        // addIfAbsent should not add a duplicate
        cowaList.addIfAbsent(42);
        assertEquals(1, cowaList.size(), "Size should remain unchanged when addIfAbsent adds a duplicate");
    }

    /**
     * Parameterised test that verifies {@code size()} matches the number of
     * elements added for several list sizes. This demonstrates the behaviour
     * across a range of inputs without writing separate test methods.
     *
     * @param count number of elements to add to the list
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 5, 10 })
    void sizeMatchesNumberOfElementsAdded(int count) {
        // Populate the list with {@code count} distinct integers.
        for (int i = 0; i < count; i++) {
            cowaList.add(i);
        }
        assertEquals(count, cowaList.size(), () -> "Size should be " + count + " after adding " + count + " elements");
    }
}
