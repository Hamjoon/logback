package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_set_Test {

    /**
     * Model array required by the constructor – an empty array is sufficient.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    /**
     * Model array required by the constructor – an empty array is sufficient for the Integer tests.
     */
    private Integer[] intModel;

    /**
     * Instance under test for the Integer‑based tests.
     */
    private COWArrayList<Integer> intList;

    @BeforeEach
    void setupBeforeEach() {
        intModel = new Integer[0];
        intList = new COWArrayList<>(intModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test resources to clean up.
        list = null;
        model = null;
    }

    /**
     * Provides normal‑replacement test data.
     *
     * Each {@link Arguments} contains:
     *   - index to replace
     *   - new element (String, may be null)
     *   - expected previous element (String, may be null)
     *   - description (used only for readability)
     */
    private static Stream<Arguments> normalReplacementProvider() {
        return Stream.of(Arguments.of(0, "newFirst", "first", "Replace element at the beginning of the list."), Arguments.of(2, "newMiddle", "third", "Replace element in the middle of a three‑element list."), Arguments.of(4, "newLast", "fifth", "Replace the last element of a five‑element list."), Arguments.of(1, null, "second", "Replace an element with null."));
    }

    /**
     * Provides exception‑scenario test data.
     *
     * Each {@link Arguments} contains:
     *   - index to use
     *   - element (any value, not relevant)
     *   - description
     */
    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(Arguments.of(-1, "any", "Negative index on a non‑empty list"), Arguments.of(5, "outOfRange", "Index equal to size (size = 5)"), Arguments.of(6, "farOut", "Index greater than size (size = 5)"), Arguments.of(0, "any", "Any index on an empty list"));
    }

    @Test
    @DisplayName("set replaces element, returns previous value and keeps size")
    void setReplacesElementAndReturnsOld() {
        // given
        intList.add(10);
        intList.add(20);
        // list = [10, 20, 30]
        intList.add(30);
        // when
        // replace element at index 1
        Integer previous = intList.set(1, 99);
        // then
        assertEquals(20, previous, "set should return the element that was replaced");
        assertEquals(3, intList.size(), "size must stay unchanged after set");
        assertEquals(10, intList.get(0));
        assertEquals(99, intList.get(1), "element at index 1 should be the new value");
        assertEquals(30, intList.get(2));
    }

    @Test
    @DisplayName("set with null element replaces correctly")
    void setWithNullElement() {
        // given
        intList.add(1);
        intList.add(2);
        // when
        Integer previous = intList.set(0, null);
        // then
        assertEquals(1, previous);
        assertNull(intList.get(0), "element should be replaced with null");
        assertEquals(2, intList.get(1));
    }

    @Test
    @DisplayName("set throws IndexOutOfBoundsException for negative index")
    void setNegativeIndexThrows() {
        // given
        intList.add(5);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> intList.set(-1, 100));
    }

    @Test
    @DisplayName("set throws IndexOutOfBoundsException for index >= size")
    void setIndexBeyondSizeThrows() {
        // given
        intList.add(5);
        // size = 2
        intList.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> intList.set(2, 100));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalReplacementProvider")
    @DisplayName("set method – normal replacement scenarios")
    void setNormalReplacement(int index, String newElement, String expectedPrevious, String _desc) {
        // given – a list with five known elements
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        list.add("first");
        list.add("second");
        list.add("third");
        list.add("fourth");
        // size = 5
        list.add("fifth");
        // when
        String previous = list.set(index, newElement);
        // then
        assertEquals(expectedPrevious, previous, "set should return the element that was previously at the supplied index");
        assertEquals(5, list.size(), "list size must remain unchanged after set");
        // verify the new element is stored at the target index
        assertEquals(newElement, list.get(index), "element at index " + index + " should be replaced with the new value");
        // verify that other positions are untouched
        for (int i = 0; i < list.size(); i++) {
            if (i == index)
                continue;
            // the original values are known; we can compute them
            String expected = switch(i) {
                case 0 ->
                    "first";
                case 1 ->
                    "second";
                case 2 ->
                    "third";
                case 3 ->
                    "fourth";
                case 4 ->
                    "fifth";
                default ->
                    null;
            };
            assertEquals(expected, list.get(i), "element at index " + i + " should remain unchanged");
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionScenarioProvider")
    @DisplayName("set method – exception scenarios")
    void setThrowsIndexOutOfBounds(int index, String element, String _desc) {
        // given – a list that is either empty or pre‑filled with five elements
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        if (index != 0 || !_desc.equals("Any index on an empty list")) {
            // populate with five elements for the first three cases
            list.add("first");
            list.add("second");
            list.add("third");
            list.add("fourth");
            list.add("fifth");
        }
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(index, element), "set should throw IndexOutOfBoundsException for invalid index");
    }
}
