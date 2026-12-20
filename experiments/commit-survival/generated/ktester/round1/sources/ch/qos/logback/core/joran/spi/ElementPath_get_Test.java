package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElementPath_get_Test {

    /**
     * Instance used by the test methods.
     */
    private ElementPath elementPath;

    /**
     * A known list of path parts used for verification.
     */
    private static final List<String> PARTS = Arrays.asList("first", "second", "third");

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ElementPath with a predefined list of parts.
        // The constructor taking a List is assumed to exist in the production code.
        elementPath = new ElementPath(PARTS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        elementPath = null;
    }

    /**
     * Creates a new {@link ElementPath} and pushes the supplied parts in order.
     */
    private static ElementPath createPath(String... parts) {
        ElementPath ep = new ElementPath();
        for (String p : parts) {
            ep.push(p);
        }
        return ep;
    }

    private static Stream<Arguments> validIndexProvider() {
        return Stream.of(Arguments.of(new String[] { "root" }, 0, "root"), Arguments.of(new String[] { "root", "branch", "leaf" }, 2, "leaf"), Arguments.of(new String[] { "root", "branch", "leaf" }, 1, "branch"));
    }

    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(// index equal to size
        Arguments.of(new String[] { "a", "b", "c" }, 3, IndexOutOfBoundsException.class), // negative index
        Arguments.of(new String[] { "x", "y" }, -1, IndexOutOfBoundsException.class), // empty path, any index
        Arguments.of(new String[] {}, 0, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> pushOperationsProvider() {
        return Stream.of(Arguments.of(new String[] { "alpha", "beta", "gamma" }, 0, "alpha"), Arguments.of(new String[] { "alpha", "beta", "gamma" }, 1, "beta"), Arguments.of(new String[] { "alpha", "beta", "gamma" }, 2, "gamma"));
    }

    private static Stream<Arguments> popOperationsProvider() {
        return Stream.of(Arguments.of(new String[] { "one", "two", "three" }, 0, "one"), Arguments.of(new String[] { "one", "two", "three" }, 1, "two"), Arguments.of(new String[] { "one", "two", "three" }, 2, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> specialStringProvider() {
        return Stream.of(Arguments.of(new String[] { "", " ", "spécial" }, 0, ""), Arguments.of(new String[] { "", " ", "spécial" }, 1, " "), Arguments.of(new String[] { "", " ", "spécial" }, 2, "spécial"));
    }

    private static Stream<Arguments> upperBoundaryProvider() {
        return Stream.of(Arguments.of(new String[] { "e1", "e2", "e3", "e4", "e5" }, 4, "e5"), Arguments.of(new String[] { "e1", "e2", "e3", "e4", "e5" }, 5, IndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> greaterThanSizeProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "b", "c" }, 4, IndexOutOfBoundsException.class), Arguments.of(new String[] { "e1", "e2", "e3", "e4", "e5" }, 6, IndexOutOfBoundsException.class));
    }

    @Test
    @DisplayName("get(int) returns the correct element for a valid index")
    void getReturnsCorrectElement() {
        // given
        // elementPath already contains ["first","second","third"]
        // when & then
        assertEquals("first", elementPath.get(0), "Element at index 0 should be 'first'");
        assertEquals("second", elementPath.get(1), "Element at index 1 should be 'second'");
        assertEquals("third", elementPath.get(2), "Element at index 2 should be 'third'");
    }

    @Test
    @DisplayName("get(int) throws IndexOutOfBoundsException for a negative index")
    void getThrowsForNegativeIndex() {
        // given
        int negativeIndex = -1;
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(negativeIndex), "Calling get with a negative index should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("get(int) throws IndexOutOfBoundsException for an index equal to size")
    void getThrowsForIndexEqualToSize() {
        // given
        // size == 3, valid indices are 0..2
        int outOfBoundsIndex = elementPath.size();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(outOfBoundsIndex), "Calling get with an index equal to size should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("get(int) throws IndexOutOfBoundsException for an index greater than size")
    void getThrowsForIndexGreaterThanSize() {
        // given
        int outOfBoundsIndex = elementPath.size() + 5;
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> elementPath.get(outOfBoundsIndex), "Calling get with an index greater than size should throw IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] get({1}) on {0} → {2}")
    @MethodSource("validIndexProvider")
    @DisplayName("Valid index retrieval")
    void getValidIndex(String[] parts, int index, String expected) {
        // given
        elementPath = createPath(parts);
        // when
        String actual = elementPath.get(index);
        // then
        assertEquals(expected, actual, () -> String.format("Expected element at index %d to be \"%s\"", index, expected));
    }

    @ParameterizedTest(name = "[{index}] get({1}) on {0} throws {2}")
    @MethodSource("invalidIndexProvider")
    @DisplayName("Invalid index retrieval (out of bounds)")
    void getInvalidIndex(String[] parts, int index, Class<? extends Throwable> exception) {
        // given
        elementPath = createPath(parts);
        // when / then
        assertThrows(exception, () -> elementPath.get(index), () -> String.format("Calling get(%d) on a path of size %d should throw %s", index, parts.length, exception.getSimpleName()));
    }

    @ParameterizedTest(name = "[{index}] after pushes get({1}) → {2}")
    @MethodSource("pushOperationsProvider")
    @DisplayName("Retrieval after push operations")
    void getAfterPush(String[] parts, int index, String expected) {
        // given
        // start empty
        elementPath = createPath();
        for (String p : parts) {
            elementPath.push(p);
        }
        // when
        String actual = elementPath.get(index);
        // then
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] after pop get({1}) → {2}")
    @MethodSource("popOperationsProvider")
    @DisplayName("Retrieval after pop operations")
    void getAfterPop(String[] initialParts, int index, Object expected) {
        // given
        elementPath = createPath(initialParts);
        // remove the last element ("three")
        elementPath.pop();
        // when / then
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> elementPath.get(index));
        } else {
            assertEquals(expected, elementPath.get(index));
        }
    }

    @Test
    @DisplayName("Duplicate retains original contents and remains independent")
    void duplicateIndependence() {
        // given – original path ["x","y"]
        elementPath = createPath("x", "y");
        ElementPath duplicate = elementPath.duplicate();
        // when – read from duplicate
        assertEquals("y", duplicate.get(1), "Duplicate should contain the same second element \"y\"");
        // then – out‑of‑bounds on duplicate
        assertThrows(IndexOutOfBoundsException.class, () -> duplicate.get(2), "Duplicate size is 2, so get(2) must throw");
        // modify original after duplication
        elementPath.push("z");
        // original now ["x","y","z"]
        assertEquals("z", elementPath.get(2), "Original should reflect the newly pushed element");
        // duplicate must stay unchanged
        assertThrows(IndexOutOfBoundsException.class, () -> duplicate.get(2), "Duplicate must remain unchanged after original is modified");
    }

    @ParameterizedTest(name = "[{index}] special strings get({1}) → \"{2}\"")
    @MethodSource("specialStringProvider")
    @DisplayName("Retrieval of special string values")
    void getSpecialStrings(String[] parts, int index, String expected) {
        elementPath = createPath(parts);
        assertEquals(expected, elementPath.get(index));
    }

    @ParameterizedTest(name = "[{index}] large list get({1}) → {2}")
    @MethodSource("upperBoundaryProvider")
    @DisplayName("Retrieval at upper boundary of a larger list")
    void getUpperBoundary(String[] parts, int index, Object expected) {
        elementPath = createPath(parts);
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> elementPath.get(index));
        } else {
            assertEquals(expected, elementPath.get(index));
        }
    }

    @ParameterizedTest(name = "[{index}] get({1}) on {0} throws {2}")
    @MethodSource("greaterThanSizeProvider")
    @DisplayName("Invalid index retrieval (greater than size)")
    void getGreaterThanSize(String[] parts, int index, Class<? extends Throwable> exception) {
        elementPath = createPath(parts);
        assertThrows(exception, () -> elementPath.get(index));
    }
}
