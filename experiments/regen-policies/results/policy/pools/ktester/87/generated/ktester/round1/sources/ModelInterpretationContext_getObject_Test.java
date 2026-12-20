package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObject_Test {

    @Mock
    private Context // dependency required by the constructor
    mockContext;

    // class under test
    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Provides a set of valid index retrieval scenarios.
     * Each argument contains:
     *   - the index to query,
     *   - the expected object to be returned,
     *   - a list of objects that must be pushed onto the stack beforehand.
     */
    private static Stream<Arguments> validIndexProvider() {
        return Stream.of(// Push a single object and retrieve it at index 0
        Arguments.of(0, "first", List.of("first")), // Push two objects and retrieve the second one (index 1)
        Arguments.of(1, 200, List.of("first", 200)));
    }

    /**
     * Supplies scenarios that must result in an {@link IndexOutOfBoundsException}.
     * Each argument contains:
     *   - the index to query,
     *   - a list of objects to push onto the stack before the call.
     */
    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(// Empty stack, any index is invalid
        Arguments.of(0, List.of()), // Negative index with a non‑empty stack
        Arguments.of(-1, List.of("only")), // Index equal to size (out‑of‑range) with two elements
        Arguments.of(2, List.of("a", "b")), // Very large index far beyond the current size
        Arguments.of(100, List.of("x", "y", "z")));
    }

    @Test
    @DisplayName("getObject returns the object that was pushed at the given index")
    void getObject_returnsCorrectElement() {
        // given
        String first = "firstObject";
        Integer second = 42;
        // index 0
        mic.pushObject(first);
        // index 1
        mic.pushObject(second);
        // when / then
        assertSame(first, mic.getObject(0), "Object at index 0 should be the first pushed object");
        assertSame(second, mic.getObject(1), "Object at index 1 should be the second pushed object");
    }

    @Test
    @DisplayName("getObject on an empty stack throws IndexOutOfBoundsException")
    void getObject_emptyStack_throwsException() {
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(0), "Calling getObject on an empty stack should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("getObject with an out‑of‑range index throws IndexOutOfBoundsException")
    void getObject_outOfRangeIndex_throwsException() {
        // given
        mic.pushObject("onlyOne");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(2), "Index greater than stack size should throw IndexOutOfBoundsException");
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(-1), "Negative index should throw IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] getObject(i={0}) should return {1}")
    @MethodSource("validIndexProvider")
    @DisplayName("Valid index retrieval")
    void getObject_validIndices_returnsExpected(int i, Object expected, List<Object> toPush) {
        // Arrange – push the supplied objects in order
        toPush.forEach(mic::pushObject);
        // Act
        Object actual = mic.getObject(i);
        // Assert
        assertSame(expected, actual, () -> String.format("Expected object %s at index %d, but got %s", expected, i, actual));
    }

    @ParameterizedTest(name = "[{index}] getObject(i={0}) should throw IndexOutOfBoundsException")
    @MethodSource("invalidIndexProvider")
    @DisplayName("Invalid index handling")
    void getObject_invalidIndices_throwsException(int i, List<Object> toPush) {
        // Arrange
        toPush.forEach(mic::pushObject);
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(i), () -> String.format("Calling getObject(%d) should throw IndexOutOfBoundsException", i));
    }

    @Test
    @DisplayName("Retrieve middle element in a larger stack")
    void getObject_middleElementInLargerStack() {
        // given – push five distinct objects
        mic.pushObject("first");
        mic.pushObject("second");
        mic.pushObject("third");
        mic.pushObject("fourth");
        mic.pushObject("fifth");
        // when
        // index 2 -> "third"
        Object result = mic.getObject(2);
        // then
        assertEquals("third", result, "The element at index 2 should be the third pushed object");
    }

    @Test
    @DisplayName("Null objectStack handling – should throw NullPointerException")
    void getObject_nullObjectStack_throwsNPE() throws Exception {
        // Arrange – force the internal stack to null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> mic.getObject(0), "When objectStack is null, getObject should propagate NullPointerException");
    }
}
