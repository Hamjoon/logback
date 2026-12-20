package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElementPath_get_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ElementPath elementPath;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor and populate the internal list via the public API.
        elementPath = new ElementPath();
        elementPath.push("first");
        elementPath.push("second");
        elementPath.push("third");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the garbage collector and makes the test intent clear.
        elementPath = null;
    }

    // ---------- Valid index retrieval ----------
    private static Stream<Arguments> validIndexProvider() {
        return Stream.of(// single element "root"
        Arguments.of(List.of("root"), 0, "root"), // three elements ["root","child","leaf"]
        Arguments.of(List.of("root", "child", "leaf"), 0, "root"), Arguments.of(List.of("root", "child", "leaf"), 1, "child"), Arguments.of(List.of("root", "child", "leaf"), 2, "leaf"), // single null element
        Arguments.of(Collections.singletonList(null), 0, null));
    }

    // ---------- Out‑of‑bounds index handling ----------
    private static Stream<Arguments> oobProvider() {
        return Stream.of(// empty list, index 0
        Arguments.of(Collections.emptyList(), 0), // list ["a","b"], index -1
        Arguments.of(List.of("a", "b"), -1), // list ["x","y","z"], index 3
        Arguments.of(List.of("x", "y", "z"), 3));
    }

    // ---------- Retrieval after push and pop ----------
    private static Stream<Arguments> pushPopProvider() {
        return Stream.of(// empty → push "alpha"
        Arguments.of(Collections.emptyList(), List.of("alpha"), false, 0, "alpha"), // ["x","y"] → pop removes "y"
        Arguments.of(List.of("x", "y"), Collections.emptyList(), true, 0, "x"), // empty → pop on empty (still empty)
        Arguments.of(Collections.emptyList(), Collections.emptyList(), true, 0, IndexOutOfBoundsException.class));
    }

    // ---------- Special string values ----------
    private static Stream<Arguments> specialStringProvider() {
        return Stream.of(Arguments.of("", ""), Arguments.of("  ", "  "), Arguments.of("ñ", "ñ"));
    }

    // ---------- Extreme index values ----------
    private static Stream<Arguments> extremeIndexProvider() {
        return Stream.of(// single element, MAX_VALUE index
        Arguments.of(List.of("only"), Integer.MAX_VALUE), // two elements, MIN_VALUE index
        Arguments.of(List.of("a", "b"), Integer.MIN_VALUE));
    }

    @Test
    void get_returnsElementAtSpecifiedIndex() {
        // given – elementPath already contains ["first","second","third"] (setupBeforeEach)
        // when
        String result = elementPath.get(1);
        // then
        assertEquals("second", result, "ElementPath#get should return the element stored at the supplied index");
    }

    @Test
    void get_throwsIndexOutOfBoundsException_forNegativeIndex() {
        // given – elementPath with 3 elements
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(-1), "Calling get with a negative index must throw IndexOutOfBoundsException");
    }

    @Test
    void get_throwsIndexOutOfBoundsException_forIndexEqualToSize() {
        // given – elementPath with 3 elements (size == 3)
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(3), "Calling get with an index equal to size must throw IndexOutOfBoundsException");
    }

    @Test
    void get_worksWithStringConstructor() {
        // given – construct via the String ctor which splits on '/' and ignores empty parts
        String pathStr = "/alpha/beta//gamma/";
        // expected parts: ["alpha","beta","gamma"]
        ElementPath fromString = new ElementPath(pathStr);
        // when
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(expected.get(i), fromString.get(i), "Element at index " + i + " should match the expected split part");
        }
        // also verify size matches expectation
        assertEquals(expected.size(), fromString.size(), "Size of ElementPath created from string should match number of non‑empty parts");
    }

    @ParameterizedTest(name = "valid retrieval – list={0}, index={1} → expected={2}")
    @MethodSource("validIndexProvider")
    void get_validIndex_returnsExpected(List<String> parts, int index, String expected) {
        // Arrange – build a fresh ElementPath with the supplied parts
        elementPath = new ElementPath();
        parts.forEach(elementPath::push);
        // Act
        String actual = elementPath.get(index);
        // Assert
        assertEquals(expected, actual, () -> "Expected element at index " + index + " to be '" + expected + "'");
    }

    @ParameterizedTest(name = "OOB – list={0}, index={1} → throws IndexOutOfBoundsException")
    @MethodSource("oobProvider")
    void get_outOfBounds_throwsException(List<String> parts, int index) {
        elementPath = new ElementPath();
        parts.forEach(elementPath::push);
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(index), "Expected IndexOutOfBoundsException for index " + index);
    }

    @ParameterizedTest(name = "push/pop – start={0}, pushes={1}, doPop={2}, index={3} → expected={4}")
    @MethodSource("pushPopProvider")
    void get_afterPushAndPop(List<String> start, List<String> pushes, boolean doPop, int index, Object expected) {
        elementPath = new ElementPath();
        start.forEach(elementPath::push);
        pushes.forEach(elementPath::push);
        if (doPop) {
            elementPath.pop();
        }
        if (expected instanceof Class && ((Class<?>) expected).equals(IndexOutOfBoundsException.class)) {
            assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(index), "Expected IndexOutOfBoundsException after pop on empty path");
        } else {
            String actual = elementPath.get(index);
            assertEquals(expected, actual, "Expected element after push/pop to be '" + expected + "'");
        }
    }

    // ---------- Retrieval from duplicated ElementPath ----------
    @Test
    void get_duplicate_returnsSameElementsEvenAfterOriginalIsModified() {
        // Arrange original with two elements
        ElementPath original = new ElementPath();
        original.push("root");
        original.push("child");
        // Duplicate
        ElementPath duplicate = original.duplicate();
        // Verify duplicate returns expected element at index 1
        assertEquals("child", duplicate.get(1), "Duplicate should contain the same elements as the original at the time of duplication");
        // Modify original
        original.push("extra");
        // Ensure duplicate remains unchanged
        assertEquals(2, duplicate.size(), "Duplicate size must stay unchanged after original is mutated");
        assertEquals("child", duplicate.get(1), "Duplicate should still return the original second element after original is modified");
    }

    // ---------- Large list boundary handling ----------
    @Test
    void get_largeList_boundaryIndices() {
        elementPath = new ElementPath();
        for (int i = 0; i < 100; i++) {
            elementPath.push("e" + i);
        }
        assertAll(() -> assertEquals("e0", elementPath.get(0), "First element should be e0"), () -> assertEquals("e99", elementPath.get(99), "Last element should be e99"), () -> assertEquals("e50", elementPath.get(50), "Middle element should be e50"));
    }

    @ParameterizedTest(name = "special string – value=''{0}'' → get(0)=''{1}''")
    @MethodSource("specialStringProvider")
    void get_specialStringValues(String value, String expected) {
        elementPath = new ElementPath();
        elementPath.push(value);
        assertEquals(expected, elementPath.get(0), "Expected special string value to be returned unchanged");
    }

    // ---------- Multiple identical elements ----------
    @Test
    void get_identicalElements_returnsCorrectByIndex() {
        elementPath = new ElementPath();
        elementPath.push("dup");
        elementPath.push("dup");
        elementPath.push("dup");
        assertEquals("dup", elementPath.get(1), "Even when elements are identical, get(1) should return the element at that index");
    }

    // ---------- Non‑String element handling ----------
    @Test
    void get_nonStringElement_throwsClassCastException() throws Exception {
        elementPath = new ElementPath();
        // Use reflection to inject an Integer into the internal partList
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ArrayList<Object> rawList = (ArrayList<Object>) partListField.get(elementPath);
        // non‑String entry
        rawList.add(42);
        assertThrows(ClassCastException.class, () -> elementPath.get(0), "Retrieving a non‑String element should result in ClassCastException");
    }

    @ParameterizedTest(name = "extreme index – list size={0}.size(), index={1} → throws IndexOutOfBoundsException")
    @MethodSource("extremeIndexProvider")
    void get_extremeIndices_throwException(List<String> parts, int index) {
        elementPath = new ElementPath();
        parts.forEach(elementPath::push);
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(index), "Using extreme index " + index + " must throw IndexOutOfBoundsException");
    }
}