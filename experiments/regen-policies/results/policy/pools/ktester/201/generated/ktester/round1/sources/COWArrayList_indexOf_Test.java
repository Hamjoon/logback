package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_indexOf_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * Simple POJO used for the custom‑equals test case.
     */
    private static final class Dummy {

        private final int id;

        Dummy(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Dummy))
                return false;
            Dummy dummy = (Dummy) o;
            return id == dummy.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "Dummy{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for every test to avoid cross‑test interference.
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    /**
     * Supplies all scenarios described in the JSON test cases.
     */
    private static Stream<Arguments> indexOfProvider() {
        return Stream.of(// 1. Empty list – any element should yield -1
        Arguments.of("Empty list returns -1 for any searched element", Collections.emptyList(), "any", -1), // 2. Single element list – element present at index 0
        Arguments.of("Single‑element list returns 0 for the existing element", Collections.singletonList("alpha"), "alpha", 0), // 3. Multi‑element list – search in the middle
        Arguments.of("List [\"alpha\",\"gamma\",\"beta\",\"delta\"] returns 2 for \"beta\"", Arrays.asList("alpha", "gamma", "beta", "delta"), "beta", 2), // 4. Duplicates – first occurrence should be returned
        Arguments.of("List with duplicates returns first index for \"dup\"", Arrays.asList("first", "dup", "dup", "last"), "dup", 1), // 5. Null present at index 3
        Arguments.of("List containing null at index 3 returns 3 for null search", Arrays.asList("a", "b", "c", null, "e"), null, 3), // 6. No null entries – searching for null yields -1
        Arguments.of("List without null returns -1 when searching for null", Arrays.asList("x", "y", "z"), null, -1), // 7. Different type – searching for Integer in a String list
        Arguments.of("String list returns -1 when searching for an Integer", Arrays.asList("one", "two", "three"), 42, -1), // 8. Custom object with overridden equals()
        Arguments.of("List with Dummy(99) returns 0 when searching for an equal Dummy", Collections.singletonList(new Dummy(99)), new Dummy(99), 0));
    }

    @Test
    void indexOfShouldReturnCorrectIndexWhenElementIsPresent() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        int idx = list.indexOf(20);
        // then
        assertEquals(1, idx, "indexOf should return the index of the first matching element");
    }

    @Test
    void indexOfShouldReturnMinusOneWhenElementIsAbsent() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // when
        int idx = list.indexOf(99);
        // then
        assertEquals(-1, idx, "indexOf must return -1 when the element is not in the list");
    }

    @Test
    void indexOfShouldHandleNullElements() {
        // given
        list.add(null);
        list.add(5);
        list.add(null);
        // when
        int firstNullIdx = list.indexOf(null);
        int absentIdx = list.indexOf(100);
        // then
        assertEquals(0, firstNullIdx, "indexOf should return the index of the first null element");
        assertEquals(-1, absentIdx, "indexOf should return -1 for a value not present (including null)");
    }

    @Test
    void indexOfShouldReturnMinusOneWhenObjectIsOfDifferentType() {
        // given
        COWArrayList<Object> mixedList = new COWArrayList<>(new Object[0]);
        mixedList.add("string");
        mixedList.add(42);
        // when
        // Double not present
        int idx = mixedList.indexOf(3.14);
        // then
        assertEquals(-1, idx, "indexOf must return -1 when searching for an object of a different type");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("indexOfProvider")
    void indexOfParameterizedTests(String description, List<Object> initialElements, Object search, int expected) {
        // given – create a fresh list and populate it according to the test case
        @SuppressWarnings("unchecked")
        COWArrayList<Object> paramList = new COWArrayList<>(new Object[0]);
        for (Object e : initialElements) {
            paramList.add(e);
        }
        // when
        int actual = paramList.indexOf(search);
        // then
        assertEquals(expected, actual, description);
    }
}
