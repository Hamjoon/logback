package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class ElementPath_get_Test {

    /**
     * Instance created before each test method.
     */
    private ElementPath elementPath;

    /**
     * Sample data used for constructing {@link ElementPath} instances.
     */
    private static final List<String> SAMPLE_LIST = Arrays.asList("first", "second", "third");

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ElementPath using the List‑based constructor for most tests.
        elementPath = new ElementPath(SAMPLE_LIST);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        elementPath = null;
    }

    private static Stream<Arguments> normalRetrievalProvider() {
        return Stream.of(Arguments.of("After pushing three elements ['alpha','beta','gamma'], get(0) should return the first element.", Arrays.asList("alpha", "beta", "gamma"), 0, "alpha"), Arguments.of("After pushing three elements ['alpha','beta','gamma'], get(2) should return the last element.", Arrays.asList("alpha", "beta", "gamma"), 2, "gamma"));
    }

    private static Stream<Arguments> boundaryIndicesProvider() {
        return Stream.of(Arguments.of("When the list contains exactly one element ['single'], get(0) should return that element.", Collections.singletonList("single"), 0, "single"), Arguments.of("With four elements ['a','b','c','delta'], get(3) (size‑1) should return the last element.", Arrays.asList("a", "b", "c", "delta"), 3, "delta"));
    }

    private static Stream<Arguments> invalidNegativeProvider() {
        return Stream.of(Arguments.of("Calling get(-1) should throw IndexOutOfBoundsException because the index is negative.", Arrays.asList("any", "list"), -1));
    }

    private static Stream<Arguments> invalidOutOfRangeProvider() {
        return Stream.of(Arguments.of("With three elements ['x','y','z'], get(5) exceeds the list size and must throw IndexOutOfBoundsException.", Arrays.asList("x", "y", "z"), 5), Arguments.of("When the internal partList is empty, any get(i) (including get(0)) should throw IndexOutOfBoundsException.", Collections.emptyList(), 0));
    }

    @Test
    @DisplayName("get(int) returns the correct element for a valid index")
    void testGetReturnsCorrectElement() {
        assertEquals("first", elementPath.get(0), "Element at index 0 should be 'first'");
        assertEquals("second", elementPath.get(1), "Element at index 1 should be 'second'");
        assertEquals("third", elementPath.get(2), "Element at index 2 should be 'third'");
    }

    @Test
    @DisplayName("get(int) works with an ElementPath created from a slash‑separated String")
    void testGetWithStringConstructor() {
        ElementPath pathFromString = new ElementPath("alpha/beta/gamma");
        assertEquals("alpha", pathFromString.get(0));
        assertEquals("beta", pathFromString.get(1));
        assertEquals("gamma", pathFromString.get(2));
    }

    @Test
    @DisplayName("get(int) throws IndexOutOfBoundsException for negative index")
    void testGetNegativeIndexThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(-1), "Negative index should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("get(int) throws IndexOutOfBoundsException when index equals size")
    void testGetIndexEqualToSizeThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(elementPath.size()), "Index equal to size should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("get(int) throws IndexOutOfBoundsException on empty ElementPath")
    void testGetOnEmptyPathThrows() {
        // uses default constructor -> empty list
        ElementPath emptyPath = new ElementPath();
        assertEquals(0, emptyPath.size(), "Empty path should have size 0");
        assertThrows(IndexOutOfBoundsException.class, () -> emptyPath.get(0), "Accessing any index on an empty path should throw IndexOutOfBoundsException");
    }

    // ---------- Normal retrieval ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalRetrievalProvider")
    void testNormalRetrieval(String description, List<String> initialElements, int index, String expected) {
        // Build a fresh ElementPath for each invocation
        ElementPath path = new ElementPath(initialElements);
        assertEquals(expected, path.get(index), description);
    }

    // ---------- Boundary indices ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryIndicesProvider")
    void testBoundaryIndices(String description, List<String> initialElements, int index, String expected) {
        ElementPath path = new ElementPath(initialElements);
        assertEquals(expected, path.get(index), description);
    }

    // ---------- Invalid indices – negative ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidNegativeProvider")
    void testInvalidNegativeIndices(String description, List<String> initialElements, int index) {
        ElementPath path = new ElementPath(initialElements);
        assertThrows(IndexOutOfBoundsException.class, () -> path.get(index), description);
    }

    // ---------- Invalid indices – out of range ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidOutOfRangeProvider")
    void testInvalidOutOfRangeIndices(String description, List<String> initialElements, int index) {
        ElementPath path = new ElementPath(initialElements);
        assertThrows(IndexOutOfBoundsException.class, () -> path.get(index), description);
    }

    // ---------- Invalid element type – ClassCastException ----------
    @Test
    @DisplayName("get(int) throws ClassCastException when internal list contains a non‑String")
    void testClassCastExceptionWhenNonStringStored() throws Exception {
        // Build a normal ElementPath with a single valid element.
        ElementPath path = new ElementPath(Collections.singletonList("valid"));
        // Use reflection to replace the stored element with an Integer.
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ArrayList<String> rawList = (ArrayList<String>) partListField.get(path);
        // raw cast to bypass generic check
        rawList.set(0, (String) (Object) Integer.valueOf(123));
        // Now the get(0) call should attempt to cast the Integer to String and fail.
        assertThrows(ClassCastException.class, () -> path.get(0), "Calling get(0) on a path whose internal list holds a non‑String should throw ClassCastException");
    }
}
