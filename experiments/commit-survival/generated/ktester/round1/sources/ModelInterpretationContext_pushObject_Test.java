package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_pushObject_Test {

    @Mock
    Context // dependency required by the MIC constructor
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test so that the internal stacks start empty
        mic = new ModelInterpretationContext(mockContext);
        // Sanity‑check that the stacks are indeed empty before we start
        assertTrue(mic.isObjectStackEmpty(), "Object stack should be empty before each test");
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty before each test");
    }

    @Test
    void pushObject_shouldAddObjectToObjectStack() {
        // GIVEN
        String expected = "testObject";
        // WHEN
        mic.pushObject(expected);
        // THEN
        // The stack must contain exactly one element and that element must be the one we pushed
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(1, stack.size(), "Object stack size should be 1 after pushObject");
        assertSame(expected, stack.peek(), "Top of the stack should be the pushed object");
        // Additional convenience checks using the public API
        assertFalse(mic.isObjectStackEmpty(), "isObjectStackEmpty() must return false after push");
        assertSame(expected, mic.peekObject(), "peekObject() should return the pushed object");
        assertSame(expected, mic.popObject(), "popObject() should return the pushed object");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popObject");
    }

    @Test
    void pushObject_multipleCalls_shouldMaintainLIFOOrder() {
        // GIVEN
        String first = "first";
        String second = "second";
        // WHEN
        mic.pushObject(first);
        mic.pushObject(second);
        // THEN
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(2, stack.size(), "Object stack size should be 2 after two pushes");
        assertSame(second, stack.peek(), "The last pushed object must be on top of the stack");
        // Verify LIFO behavior via popObject()
        assertSame(second, mic.popObject(), "popObject should return the last pushed object");
        assertSame(first, mic.popObject(), "popObject should then return the first pushed object");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping all elements");
    }

    @Test
    void pushObject_nullObject_shouldAllowNullOnStack() {
        // GIVEN
        Object nullObj = null;
        // WHEN
        mic.pushObject(nullObj);
        // THEN
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(1, stack.size(), "Stack size should be 1 after pushing null");
        assertNull(stack.peek(), "Top of the stack should be null");
        assertNull(mic.peekObject(), "peekObject should return null");
        assertNull(mic.popObject(), "popObject should return null");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping the null entry");
    }

    /**
     * Verify that {@code pushObject} throws a {@link NullPointerException}
     * when the internal {@code objectStack} field has not been initialised.
     *
     * <p>This situation can only be simulated via reflection because the
     * production code always creates the stack in its constructor.</p>
     */
    @Test
    void pushObject_uninitializedStack_throwsNullPointerException() throws Exception {
        // GIVEN: force the internal stack reference to {@code null}
        Field objectStackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        objectStackField.setAccessible(true);
        objectStackField.set(mic, null);
        // WHEN / THEN: invoking pushObject must result in NPE
        assertThrows(NullPointerException.class, () -> mic.pushObject("anyObject"), "pushObject should throw NullPointerException when objectStack is null");
    }
}
