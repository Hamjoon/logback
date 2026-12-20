package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_add_2_Test {

    /**
     * Model array required by the COWArrayList constructor.
     */
    private static final Integer[] MODEL = new Integer[0];

    /**
     * Instance under test – created fresh before each test method.
     */
    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // A new list for every test guarantees isolation.
        list = new COWArrayList<>(MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but makes intent clear.
        list.clear();
    }

    /**
     * Provides normal insertion scenarios.
     *
     * <p>Each {@code Arguments} consists of:
     * <ul>
     *   <li>initial array content</li>
     *   <li>index at which to insert</li>
     *   <li>element to insert</li>
     *   <li>expected array after insertion</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> normalInsertionProvider() {
        return Stream.of(// Insert into an empty list at index 0.
        Arguments.of(new String[] {}, 0, "first", new String[] { "first" }), // Insert at the end (index == size) of a pre‑populated list.
        Arguments.of(new String[] { "a", "b" }, 2, "c", new String[] { "a", "b", "c" }), // Insert in the middle, shifting the tail.
        Arguments.of(new String[] { "a", "c" }, 1, "b", new String[] { "a", "b", "c" }));
    }

    /**
     * Provides illegal index values for exception‑testing.
     */
    private static Stream<Arguments> illegalIndexProvider() {
        return Stream.of(Arguments.of(-1, "neg"), // size will be 3 in the test
        Arguments.of(5, "outOfRange"));
    }

    /**
     * Asserts that the private {@code fresh} flag of a {@link COWArrayList}
     * instance is {@code false}. Uses reflection to access the field.
     */
    private static void assertFreshFlagIsFalse(Object cowList) {
        try {
            Field freshField = COWArrayList.class.getDeclaredField("fresh");
            freshField.setAccessible(true);
            AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowList);
            assertFalse(fresh.get(), "The 'fresh' flag must be false after the operation");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'fresh' field via reflection: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("add(int, E) at index 0 on an empty list")
    void addAtZeroOnEmpty() {
        list.add(0, 42);
        assertEquals(1, list.size(), "Size should be 1 after adding one element");
        assertEquals(42, list.get(0), "Element at index 0 should be the one we added");
        assertArrayEquals(new Integer[] { 42 }, list.toArray(), "Array representation must match");
        assertFreshFlagIsFalse(list);
    }

    @Test
    @DisplayName("add(int, E) in the middle of the list")
    void addInMiddle() {
        // Build initial list [1, 3]
        list.add(0, 1);
        list.add(1, 3);
        // Insert 2 at index 1 → expected [1, 2, 3]
        list.add(1, 2);
        assertEquals(3, list.size(), "Size should be 3 after three insertions");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, list.toArray(), "List content must reflect the insertion at the middle");
        assertFreshFlagIsFalse(list);
    }

    @Test
    @DisplayName("add(int, E) at the end using current size as index")
    void addAtEndUsingSize() {
        list.add(0, 5);
        list.add(1, 6);
        // Adding at index equal to current size (2) appends the element.
        list.add(2, 7);
        assertEquals(3, list.size(), "Size should be 3 after appending");
        assertArrayEquals(new Integer[] { 5, 6, 7 }, list.toArray(), "Elements must be in insertion order");
        assertFreshFlagIsFalse(list);
    }

    @Test
    @DisplayName("add(int, E) with null element should be accepted")
    void addNullElement() {
        list.add(0, null);
        assertEquals(1, list.size(), "Size should be 1 after adding null");
        assertNull(list.get(0), "Element at index 0 must be null");
    }

    @Test
    @DisplayName("add(int, E) throws IndexOutOfBoundsException for illegal index")
    void addWithIllegalIndex() {
        // List is empty; valid indices are only 0.
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(5, 99), "Adding at an index greater than size must throw IndexOutOfBoundsException");
        assertFreshFlagIsFalse(list);
    }

    @Test
    @DisplayName("add(int, E) does not affect previously obtained typed array")
    void addDoesNotCorruptPreviousTypedArray() {
        list.add(0, 10);
        // snapshot = [10]
        Integer[] snapshot = list.asTypedArray();
        // Mutate the list after snapshot
        list.add(1, 20);
        // The previously captured array must stay unchanged (GC‑free guarantee)
        assertArrayEquals(new Integer[] { 10 }, snapshot, "Previously obtained typed array must remain unchanged after further modifications");
        assertFreshFlagIsFalse(list);
    }

    /**
     * Normal insertion scenarios – covers insertion at start, middle and end.
     */
    @ParameterizedTest(name = "{index} ⇒ insert \"{2}\" at index {0} into {1}")
    @MethodSource("normalInsertionProvider")
    void addNormalInsertion(String[] initial, int index, String element, String[] expected) {
        // Create a fresh list for each parameter set.
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // Populate the list with the initial state.
        for (int i = 0; i < initial.length; i++) {
            stringList.add(i, initial[i]);
        }
        // Perform the insertion under test.
        stringList.add(index, element);
        // Verify final state.
        assertArrayEquals(expected, stringList.toArray(), "List content after insertion does not match expectation");
        assertEquals(expected.length, stringList.size(), "Size after insertion should match expected array length");
        assertFreshFlagIsFalse(stringList);
    }

    /**
     * Exception handling – illegal indices (negative or beyond size).
     */
    @ParameterizedTest(name = "{index} ⇒ add at illegal index {0}")
    @MethodSource("illegalIndexProvider")
    void addIllegalIndexThrows(int index, String element) {
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // Pre‑populate with three elements to have size = 3.
        stringList.add(0, "a");
        stringList.add(1, "b");
        stringList.add(2, "c");
        // Capture snapshot of the list before the failing operation.
        Object[] before = stringList.toArray();
        assertThrows(IndexOutOfBoundsException.class, () -> stringList.add(index, element), "Adding at illegal index must throw IndexOutOfBoundsException");
        // Ensure the list has not changed.
        assertArrayEquals(before, stringList.toArray(), "List must remain unchanged after exception");
        assertFreshFlagIsFalse(stringList);
    }

    /**
     * Null element insertion – {@link CopyOnWriteArrayList} does not permit nulls,
     * so a {@link NullPointerException} is expected.
     */
    @Test
    @DisplayName("add(int, E) with null element throws NullPointerException")
    void addNullElementThrows() {
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // No prior elements.
        Object[] before = stringList.toArray();
        assertThrows(NullPointerException.class, () -> stringList.add(0, null), "Adding a null element must throw NullPointerException");
        // Verify list unchanged and fresh flag still false.
        assertArrayEquals(before, stringList.toArray(), "List must remain unchanged after NullPointerException");
        assertFreshFlagIsFalse(stringList);
    }
}
