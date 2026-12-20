package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class COWArrayList_isEmpty_Test {

    /**
     * Model array required by the constructor – can be empty.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    /**
     * Simple holder for the parameterised test cases.
     */
    private static final class BasicCase {

        private final String description;

        private final Runnable precondition;

        private final boolean expectedIsEmpty;

        BasicCase(String description, Runnable precondition, boolean expectedIsEmpty) {
            this.description = description;
            this.precondition = precondition;
            this.expectedIsEmpty = expectedIsEmpty;
        }

        String description() {
            return description;
        }

        Runnable precondition() {
            return precondition;
        }

        boolean expectedIsEmpty() {
            return expectedIsEmpty;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh model array and a fresh list for each test to guarantee isolation.
        model = new Integer[0];
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list to aid GC and to ensure no state leaks between tests.
        if (list != null) {
            list.clear();
        }
        model = null;
        list = null;
    }

    /**
     * Supplies the test data for the basic behaviour group.
     *
     * <p>The cases correspond to the JSON block
     * <code>COWArrayList.isEmpty() basic behavior</code>.
     */
//     private static Stream<BasicCase> basicBehaviourProvider() {
//         return Stream.of(// 1. newly constructed list – must be empty
//         new BasicCase("A newly constructed COWArrayList should be empty", () -> {
//             /* no mutation */
//         }, true), // 2. after adding a single element – not empty
//         new BasicCase("After adding a single element, the list is no longer empty", () -> list.add(42), false), // 3. after adding and then removing the same element – empty again
//         new BasicCase("After adding an element and then removing it, the list becomes empty again", () -> {
//             list.add(99);
//             list.remove(Integer.valueOf(99));
//         }, true), // 4. after clear() on a non‑empty list – empty
//         new BasicCase("Calling clear() on a non‑empty list empties it", () -> {
//             list.add(1);
//             list.add(2);
//             list.clear();
//         }, true), // 5. after adding multiple elements – still not empty
//         new BasicCase("When multiple elements are added, isEmpty() must still return false", () -> {
//             list.add(10);
//             list.add(20);
//             list.add(30);
//         }, false));
//     }

    @Test
    @DisplayName("isEmpty() should return true for a newly created list")
    void whenNew_thenIsEmptyReturnsTrue() {
        assertTrue(list.isEmpty(), "A newly created COWArrayList must be empty");
    }

    @Test
    @DisplayName("isEmpty() should return false after adding an element")
    void whenElementAdded_thenIsEmptyReturnsFalse() {
        list.add(42);
        assertFalse(list.isEmpty(), "COWArrayList should not be empty after adding an element");
    }

    @Test
    @DisplayName("isEmpty() should return true after clearing a non‑empty list")
    void whenClearedAfterAdd_thenIsEmptyReturnsTrue() {
        list.add(1);
        list.add(2);
        assertFalse(list.isEmpty(), "Pre‑condition: list must be non‑empty before clear");
        list.clear();
        assertTrue(list.isEmpty(), "COWArrayList must be empty after clear()");
    }

    @Test
    @DisplayName("isEmpty() reflects the state of the underlying CopyOnWriteArrayList")
    void underlyingListConsistency() {
        // Verify initial state.
        assertTrue(list.isEmpty(), "Initially empty");
        // Mutate via the public API – underlying list should reflect the change.
        list.add(7);
        assertFalse(list.isEmpty(), "After add, should be non‑empty");
        // Remove the element – list should be empty again.
        list.remove(Integer.valueOf(7));
        assertTrue(list.isEmpty(), "After removing the only element, should be empty again");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicBehaviourProvider")
    @DisplayName("COWArrayList.isEmpty() basic behaviour")
    void testBasicBehaviour(BasicCase tc) {
        // Apply the pre‑condition (mutations) described in the test case.
        tc.precondition().run();
        // Verify the contract.
        assertEquals(tc.expectedIsEmpty(), list.isEmpty(), tc.description());
    }

    @Test
    @DisplayName("addIfAbsent adds a new element, making the list non‑empty")
    void whenAddIfAbsentWithNewElement_thenIsEmptyReturnsFalse() {
        // The list is empty initially.
        assertTrue(list.isEmpty(), "Pre‑condition: list must start empty");
        // addIfAbsent should add the element because it is not present.
        list.addIfAbsent(7);
        assertFalse(list.isEmpty(), "After addIfAbsent with a new element the list must be non‑empty");
    }

    @Test
    @DisplayName("addIfAbsent with an already present element does not change emptiness")
    void whenAddIfAbsentWithExistingElement_thenIsEmptyUnchanged() {
        // First add the element via addIfAbsent – list becomes non‑empty.
        list.addIfAbsent(5);
        assertFalse(list.isEmpty(), "List should be non‑empty after first addIfAbsent");
        // Capture size before the second call.
        int sizeBefore = list.size();
        // Second call with the same element – should not add another copy.
        list.addIfAbsent(5);
        // Size must stay the same and the list must still be non‑empty.
        assertEquals(sizeBefore, list.size(), "addIfAbsent must not increase size when element already present");
        assertFalse(list.isEmpty(), "List must remain non‑empty after attempting to add an existing element");
    }
}