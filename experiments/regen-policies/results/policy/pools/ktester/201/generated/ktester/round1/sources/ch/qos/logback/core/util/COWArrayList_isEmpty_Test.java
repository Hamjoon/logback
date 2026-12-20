package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_isEmpty_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to guarantee isolation
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        list = null;
    }

    /**
     * Supplies the arguments for {@link #isEmpty_variousScenarios}.
     *
     * @return a stream of arguments: description, preparer, expected result
     */
    private static Stream<Arguments> isEmptyProvider() {
        return Stream.of(// 1. New list – should be empty
        Arguments.of("A newly created COWArrayList has no elements; isEmpty() should return true.", (Consumer<COWArrayList<Integer>>) (lst) -> {
        }, // no mutation
        true), // 2. After adding a single element – should not be empty
        Arguments.of("After adding a single element to the list, isEmpty() should return false.", (Consumer<COWArrayList<Integer>>) (lst) -> lst.add(42), false), // 3. After adding elements and clearing – should be empty again
        Arguments.of("After adding elements and then calling clear(), the list becomes empty again; isEmpty() should return true.", (Consumer<COWArrayList<Integer>>) (lst) -> {
            lst.add(1);
            lst.add(2);
            lst.clear();
        }, true));
    }

    @Test
    void isEmpty_onNewList_returnsTrue() {
        // given – a newly created list (handled in @BeforeEach)
        // when
        boolean result = list.isEmpty();
        // then
        assertTrue(result, "A freshly created COWArrayList should be empty");
    }

    @Test
    void isEmpty_afterAddingElement_returnsFalse() {
        // given
        list.add(42);
        // when
        boolean result = list.isEmpty();
        // then
        assertFalse(result, "COWArrayList should report non‑empty after an element is added");
    }

    @Test
    void isEmpty_afterClear_returnsTrue() {
        // given
        list.add(1);
        list.add(2);
        list.clear();
        // when
        boolean result = list.isEmpty();
        // then
        assertTrue(result, "COWArrayList should be empty after clear() is invoked");
    }

    /**
     * Parameterized test that executes the three scenarios defined in the JSON.
     *
     * @param description human‑readable description of the scenario
     * @param preparer   a lambda that mutates the list to the required state
     * @param expected   the expected result of {@code isEmpty()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("isEmptyProvider")
    void isEmpty_variousScenarios(String description, Consumer<COWArrayList<Integer>> preparer, boolean expected) {
        // given – the list is freshly created (handled in @BeforeEach)
        preparer.accept(list);
        // when
        boolean actual = list.isEmpty();
        // then
        if (expected) {
            assertTrue(actual, description);
        } else {
            assertFalse(actual, description);
        }
    }
}
