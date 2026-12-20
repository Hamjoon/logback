package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_subList_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh COWArrayList before each test
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    /**
     * Populate {@code list} with the supplied values.
     */
    private void populate(List<Integer> values) {
        values.forEach(list::add);
    }

    /**
     * Convert a string representation like "[1, 2, 3]" to a List<Integer>.
     */
    private static List<Integer> parseIntList(String s) {
        if (s.equals("[]")) {
            return Collections.emptyList();
        }
        String inner = s.substring(1, s.length() - 1).trim();
        String[] parts = inner.split("\\s*,\\s*");
        List<Integer> result = new ArrayList<>(parts.length);
        for (String p : parts) {
            result.add(Integer.valueOf(p));
        }
        return result;
    }

    private static Stream<Arguments> validSubListProvider() {
        return Stream.of(// from the JSON “Valid subList scenarios” group
        Arguments.of(0, 3, "[1, 2, 3]"), Arguments.of(2, 2, "[]"), Arguments.of(0, 5, "[1, 2, 3, 4, 5]"));
    }

    private static Stream<Arguments> boundarySubListProvider() {
        return Stream.of(Arguments.of(4, 5, "[5]"), Arguments.of(0, 0, "[]"));
    }

    private static Stream<Arguments> invalidSubListProvider() {
        return Stream.of(// “Invalid subList indices” group
        Arguments.of(-1, 3, IndexOutOfBoundsException.class), Arguments.of(2, 1, IllegalArgumentException.class), Arguments.of(0, 6, IndexOutOfBoundsException.class), // “Additional invalid subList indices” group
        Arguments.of(-1, -1, IndexOutOfBoundsException.class), Arguments.of(0, -1, IndexOutOfBoundsException.class), Arguments.of(6, 6, IndexOutOfBoundsException.class), Arguments.of(6, 4, IndexOutOfBoundsException.class), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> emptyListSubListProvider() {
        return Stream.of(Arguments.of(0, 0, "[]"), Arguments.of(0, 1, "IndexOutOfBoundsException"));
    }

    private static Stream<Arguments> postClearSubListProvider() {
        return Stream.of(Arguments.of(0, 0, "[]"), Arguments.of(0, 1, "IndexOutOfBoundsException"));
    }

    @Test
    void subListReturnsCorrectView() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        List<Integer> sub = list.subList(0, 2);
        // then
        assertEquals(2, sub.size(), "Sublist size should match the requested range");
        assertEquals(10, sub.get(0));
        assertEquals(20, sub.get(1));
    }

    @Test
    void subListIsSnapshotAfterOriginalModification() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // snapshot of [1,2]
        List<Integer> sub = list.subList(0, 2);
        // when: modify the original list after the subList was obtained
        list.add(4);
        // now original list is [2,3,4]
        list.remove(Integer.valueOf(1));
        // then: the previously obtained subList must remain unchanged
        assertEquals(2, sub.size(), "Sublist size should stay the same after original list changes");
        assertEquals(1, sub.get(0));
        assertEquals(2, sub.get(1));
    }

    @Test
    void subListThrowsWhenIndicesAreInvalid() {
        // given
        list.add(5);
        list.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(-1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(0, 3));
        assertThrows(IllegalArgumentException.class, () -> list.subList(2, 1));
    }

    @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
    @MethodSource("validSubListProvider")
    void subListReturnsExpectedView(int fromIndex, int toIndex, String expectedStr) {
        // given – a list with five elements [1,2,3,4,5]
        populate(Arrays.asList(1, 2, 3, 4, 5));
        // when
        List<Integer> sub = list.subList(fromIndex, toIndex);
        // then
        List<Integer> expected = parseIntList(expectedStr);
        assertIterableEquals(expected, sub, () -> String.format("subList(%d,%d) should be %s", fromIndex, toIndex, expected));
    }

    @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
    @MethodSource("boundarySubListProvider")
    void subListBoundaryCases(int fromIndex, int toIndex, String expectedStr) {
        populate(Arrays.asList(1, 2, 3, 4, 5));
        List<Integer> sub = list.subList(fromIndex, toIndex);
        List<Integer> expected = parseIntList(expectedStr);
        assertIterableEquals(expected, sub);
    }

    @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expects={2}")
    @MethodSource("invalidSubListProvider")
    void subListInvalidIndicesThrow(int fromIndex, int toIndex, Class<? extends Throwable> expectedException) {
        populate(Arrays.asList(1, 2, 3, 4, 5));
        assertThrows(expectedException, () -> list.subList(fromIndex, toIndex), () -> String.format("subList(%d,%d) should throw %s", fromIndex, toIndex, expectedException.getSimpleName()));
    }

    @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
    @MethodSource("emptyListSubListProvider")
    void subListOnEmptyList(int fromIndex, int toIndex, String expectedOrException) {
        // list is already empty (set up by @BeforeEach)
        if (expectedOrException.equals("IndexOutOfBoundsException")) {
            assertThrows(IndexOutOfBoundsException.class, () -> list.subList(fromIndex, toIndex));
        } else {
            List<Integer> sub = list.subList(fromIndex, toIndex);
            assertTrue(sub.isEmpty(), () -> "Expected an empty sub‑list for subList(" + fromIndex + "," + toIndex + ")");
        }
    }

    @Test
    void subListHandlesNullElements() {
        // Use a raw Object list to allow mixing null and String values
        @SuppressWarnings("unchecked")
        COWArrayList<Object> objList = new COWArrayList<>(new Object[0]);
        objList.add(null);
        objList.add("a");
        objList.add("b");
        List<Object> sub = objList.subList(0, 2);
        List<Object> expected = Arrays.asList(null, "a");
        assertIterableEquals(expected, sub, "Sub‑list must contain the null element and subsequent values");
    }

    @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
    @MethodSource("postClearSubListProvider")
    void subListAfterClear(int fromIndex, int toIndex, String expectedOrException) {
        // given a populated list
        populate(Arrays.asList(1, 2, 3));
        // now the list is empty
        list.clear();
        if (expectedOrException.equals("IndexOutOfBoundsException")) {
            assertThrows(IndexOutOfBoundsException.class, () -> list.subList(fromIndex, toIndex));
        } else {
            List<Integer> sub = list.subList(fromIndex, toIndex);
            assertTrue(sub.isEmpty(), "After clear, subList(" + fromIndex + "," + toIndex + ") should be empty");
        }
    }

    @Test
    void subListReturnsCorrectView_SimpleCase() {
        // This test mirrors the original example in the scaffold – kept for completeness
        list.add(10);
        list.add(20);
        list.add(30);
        List<Integer> sub = list.subList(0, 2);
        assertEquals(2, sub.size());
        assertEquals(10, sub.get(0));
        assertEquals(20, sub.get(1));
    }

    @Test
    void subListThrowsWhenIndicesAreInvalid_SimpleChecks() {
        list.add(5);
        list.add(6);
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(-1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(0, 3));
        assertThrows(IllegalArgumentException.class, () -> list.subList(2, 1));
    }
}
