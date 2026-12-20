package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class COWArrayList_remove_Test {

    /**
     * Empty model array required by the constructor.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new list for every test to guarantee isolation.
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but makes intent clear.
        list.clear();
    }

    /**
     * Supplies all test scenarios described in the JSON specification.
     *
     * @return a stream of {@link Arguments} for the parameterised test
     */
    private static Stream<Arguments> removalScenarios() {
        return Stream.of(// -----------------------------------------------------------------
        // element present
        // -----------------------------------------------------------------
        of(// initial list
        Arrays.asList("a", "b"), // element to remove
        "a", // expected result
        true, // expected list after removal
        Arrays.asList("b"), "element present – remove \"a\""), // -----------------------------------------------------------------
        // element absent
        // -----------------------------------------------------------------
        of(Arrays.asList("a", "b"), "c", false, Arrays.asList("a", "b"), "element absent – attempt to remove \"c\""), // -----------------------------------------------------------------
        // remove null when present
        // -----------------------------------------------------------------
        of(Arrays.asList(null, "a", "b"), null, true, Arrays.asList("a", "b"), "remove null when present"), // -----------------------------------------------------------------
        // remove null when absent
        // -----------------------------------------------------------------
        of(Arrays.asList("a", "b"), null, false, Arrays.asList("a", "b"), "remove null when absent"), // -----------------------------------------------------------------
        // remove from empty list
        // -----------------------------------------------------------------
        of(Collections.emptyList(), "any", false, Collections.emptyList(), "remove from empty list"), // -----------------------------------------------------------------
        // duplicate elements – only first occurrence removed
        // -----------------------------------------------------------------
        of(Arrays.asList("a", "a", "b"), "a", true, Arrays.asList("a", "b"), "duplicate elements – first \"a\" removed"), // -----------------------------------------------------------------
        // different type – removal should fail
        // -----------------------------------------------------------------
        of(Arrays.asList("a", "b"), 123, false, Arrays.asList("a", "b"), "different type – attempt to remove Integer 123"), // -----------------------------------------------------------------
        // equal but distinct instance – should succeed
        // -----------------------------------------------------------------
        of(Arrays.asList("a", "b"), new String("a"), true, Arrays.asList("b"), "equal but distinct instance – new String(\"a\")"));
    }

    @Test
    void removeExistingElement_returnsTrueAndUpdatesSnapshot() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        Integer[] beforeRemoval = (Integer[]) list.asTypedArray();
        assertArrayEquals(new Integer[] { 10, 20, 30 }, beforeRemoval, "Pre‑condition: list should contain the three added elements");
        // when
        boolean result = list.remove(Integer.valueOf(20));
        // then
        assertTrue(result, "remove(Object) should return true for an element that exists");
        assertEquals(2, list.size(), "Size should decrease after successful removal");
        assertArrayEquals(new Integer[] { 10, 30 }, (Integer[]) list.asTypedArray(), "Snapshot must reflect the removed element");
        // also verify that the element is really gone
        assertFalse(list.contains(20), "List must no longer contain the removed element");
    }

    @Test
    void removeNonExistingElement_returnsFalseAndLeavesListUnchanged() {
        // given
        list.add(1);
        list.add(2);
        Integer[] snapshotBefore = (Integer[]) list.asTypedArray();
        // when
        boolean result = list.remove(Integer.valueOf(99));
        // then
        assertFalse(result, "remove(Object) should return false when the element is absent");
        assertEquals(2, list.size(), "Size must stay unchanged when removal fails");
        assertArrayEquals(snapshotBefore, (Integer[]) list.asTypedArray(), "Snapshot must stay unchanged when removal fails");
    }

    @Test
    void removeNullElement_whenNullPresent_returnsTrue() {
        // given
        list.add(null);
        list.add(5);
        assertTrue(list.contains(null), "Pre‑condition: list must contain a null element");
        // when
        boolean result = list.remove(null);
        // then
        assertTrue(result, "remove(null) should return true when a null element is present");
        assertEquals(1, list.size(), "Size should decrease after removing null");
        assertFalse(list.contains(null), "List must no longer contain null");
        assertArrayEquals(new Integer[] { 5 }, (Integer[]) list.asTypedArray(), "Snapshot must reflect removal of null");
    }

    @Test
    void removeNullElement_whenNullAbsent_returnsFalse() {
        // given
        list.add(7);
        list.add(8);
        assertFalse(list.contains(null), "Pre‑condition: list must not contain null");
        // when
        boolean result = list.remove(null);
        // then
        assertFalse(result, "remove(null) should return false when null is absent");
        assertEquals(2, list.size(), "Size must stay unchanged");
        assertArrayEquals(new Integer[] { 7, 8 }, (Integer[]) list.asTypedArray(), "Snapshot must stay unchanged");
    }

    /**
     * Parameterised test that drives all removal scenarios.
     *
     * @param initialElements   elements that the list should contain before removal
     * @param elementToRemove   the argument passed to {@code remove(Object)}
     * @param expectedResult    the boolean value expected from {@code remove}
     * @param expectedElements  the list content expected after the call
     * @param description       a short description used as the test name
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("removalScenarios")
    void removeObject_variousScenarios(List<String> initialElements, Object elementToRemove, boolean expectedResult, List<String> expectedElements, String description) {
        // -----------------------------------------------------------------
        // GIVEN – create a fresh String‑typed list and populate it
        // -----------------------------------------------------------------
        COWArrayList<String> localList = new COWArrayList<>(new String[0]);
        initialElements.forEach(localList::add);
        Object[] snapshotBefore = localList.asTypedArray();
        // -----------------------------------------------------------------
        // WHEN – invoke the method under test
        // -----------------------------------------------------------------
        boolean result = localList.remove(elementToRemove);
        // -----------------------------------------------------------------
        // THEN – verify contract
        // -----------------------------------------------------------------
        assertEquals(expectedResult, result, () -> "remove(" + elementToRemove + ") should return " + expectedResult);
        // size must match the expected collection size
        assertEquals(expectedElements.size(), localList.size(), "List size after removal should match expected size");
        // the snapshot must reflect the expected state
        assertArrayEquals(expectedElements.toArray(new String[0]), localList.asTypedArray(), "Snapshot after removal does not match expected content");
        // verify that the list contains exactly the expected elements
        assertEquals(new HashSet<>(expectedElements), new HashSet<>(localList), "List contents after removal differ from expected");
        // additional sanity check: if removal succeeded, the element must not be present
        if (expectedResult) {
            assertFalse(localList.contains(elementToRemove), "List must not contain the removed element after successful removal");
        } else {
            // when removal fails, the original snapshot must stay unchanged
            assertArrayEquals(snapshotBefore, localList.asTypedArray(), "Snapshot must stay unchanged when removal fails");
        }
    }
}
