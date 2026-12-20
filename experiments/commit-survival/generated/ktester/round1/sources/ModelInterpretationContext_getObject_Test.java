package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObject_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Context dependency – its behaviour is not required for getObject()
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
        // Populate the object stack with known values for the default tests
        mic.pushObject("first");
        mic.pushObject(123);
        // third element
        mic.pushObject(new Object());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        mic = null;
        mockContext = null;
    }

    private static Stream<Arguments> validIndexProvider() {
        return Stream.of(Arguments.of(0, "firstObject"), Arguments.of(1, 42));
    }

    private static Stream<Arguments> outOfBoundsProvider() {
        return Stream.of(// equal to size
        Arguments.of(2), // negative index
        Arguments.of(-1));
    }

    private static Stream<Arguments> extremeIndexProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void getObject_returnsFirstPushedElement() {
        Object result = mic.getObject(0);
        assertEquals("first", result, "The object at index 0 should be the first pushed element");
    }

    @Test
    void getObject_returnsSecondPushedElement() {
        Object result = mic.getObject(1);
        assertEquals(123, result, "The object at index 1 should be the second pushed element");
    }

    @Test
    void getObject_returnsThirdPushedElement() {
        // peek returns the top (third) element
        Object third = mic.peekObject();
        Object result = mic.getObject(2);
        assertSame(third, result, "The object at index 2 should be the third pushed element");
    }

    @Test
    void getObject_throwsIndexOutOfBoundsWhenIndexIsInvalid() {
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(3), "Requesting an index beyond the stack size should throw IndexOutOfBoundsException");
    }

    /* -------------------------------------------------------------
     *  Group: Valid index retrieval
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => i={0}, expected={1}")
    @MethodSource("validIndexProvider")
    void getObject_validIndices(int i, Object expected) {
        // Arrange: a fresh context with exactly two elements
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("firstObject");
        mic.pushObject(42);
        // Act
        Object result = mic.getObject(i);
        // Assert
        assertSame(expected, result, () -> "Expected element at index " + i + " to be the same reference that was pushed");
    }

    /* -------------------------------------------------------------
     *  Group: Index out of bounds handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => i={0}")
    @MethodSource("outOfBoundsProvider")
    void getObject_indexOutOfBounds(int i) {
        // Arrange: context with exactly two elements
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("a");
        mic.pushObject("b");
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(i), "Calling getObject(" + i + ") should throw IndexOutOfBoundsException");
    }

    /* -------------------------------------------------------------
     *  Group: Empty stack behavior
     * ------------------------------------------------------------- */
    @Test
    void getObject_emptyStackThrows() {
        // Arrange: a brand‑new context with no pushes
        mic = new ModelInterpretationContext(mockContext);
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(0), "Retrieving from an empty stack must throw IndexOutOfBoundsException");
    }

    /* -------------------------------------------------------------
     *  Group: Null object handling
     * ------------------------------------------------------------- */
    @Test
    void getObject_returnsNullWhenNullPushed() {
        mic = new ModelInterpretationContext(mockContext);
        // index 0
        mic.pushObject(null);
        Object result = mic.getObject(0);
        assertNull(result, "The method should return the exact null reference that was pushed");
    }

    /* -------------------------------------------------------------
     *  Group: Deep index retrieval
     * ------------------------------------------------------------- */
    @Test
    void getObject_deepIndexRetrieval() {
        mic = new ModelInterpretationContext(mockContext);
        // push five distinct objects
        mic.pushObject("obj0");
        mic.pushObject("obj1");
        mic.pushObject("obj2");
        mic.pushObject("obj3");
        // index 4
        mic.pushObject("fifthObject");
        Object result = mic.getObject(4);
        assertEquals("fifthObject", result, "The object at the deepest valid index (4) should be returned");
    }

    /* -------------------------------------------------------------
     *  Group: Boundary after pop
     * ------------------------------------------------------------- */
    @Test
    void getObject_afterPop_validAndInvalidIndices() {
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("firstObject");
        mic.pushObject("secondObject");
        mic.pushObject("thirdObject");
        // Remove the topmost element
        // now size == 2 (indices 0 and 1)
        mic.popObject();
        // Valid index 1 -> should be "secondObject"
        assertEquals("secondObject", mic.getObject(1), "After a pop, index 1 should refer to the former second element");
        // Invalid index 2 -> out of bounds
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(2), "After a pop, index equal to size should throw");
    }

    /* -------------------------------------------------------------
     *  Group: Large stack random access
     * ------------------------------------------------------------- */
    @Test
    void getObject_largeStackRandomAccess() {
        mic = new ModelInterpretationContext(mockContext);
        // push 100 objects named "object0" .. "object99"
        for (int i = 0; i < 100; i++) {
            mic.pushObject("object" + i);
        }
        Object result = mic.getObject(73);
        assertEquals("object73", result, "Random access at index 73 should return the correctly positioned object");
    }

    /* -------------------------------------------------------------
     *  Group: Negative large index
     * ------------------------------------------------------------- */
    @Test
    void getObject_negativeLargeIndexThrows() {
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("a");
        mic.pushObject("b");
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(-5), "A large negative index must result in IndexOutOfBoundsException");
    }

    /* -------------------------------------------------------------
     *  Group: Stack immutability on getObject
     * ------------------------------------------------------------- */
    @Test
    void getObject_multipleCallsDoNotMutateStack() {
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("firstObject");
        // Call getObject several times
        for (int i = 0; i < 3; i++) {
            assertEquals("firstObject", mic.getObject(0), "Repeated getObject calls must return the same reference");
        }
        // Verify the stack size is still 1
        assertEquals(1, mic.getObjectStack().size(), "The internal stack must remain unchanged after getObject calls");
    }

    /* -------------------------------------------------------------
     *  Group: Null internal stack handling
     * ------------------------------------------------------------- */
    @Test
    void getObject_nullInternalStackThrowsNPE() throws Exception {
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("dummy");
        // Use reflection to set the private field `objectStack` to null
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        assertThrows(NullPointerException.class, () -> mic.getObject(0), "When the internal stack is null, getObject should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Group: Extreme index values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => i={0}")
    @MethodSource("extremeIndexProvider")
    void getObject_extremeIndices(int i) {
        mic = new ModelInterpretationContext(mockContext);
        mic.pushObject("x");
        mic.pushObject("y");
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(i), "Extreme index " + i + " must result in IndexOutOfBoundsException");
    }
}