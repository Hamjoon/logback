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

    /**
     * The class under test.
     */
    private ModelInterpretationContext mic;

    /**
     * A mock Context required by the constructor of ModelInterpretationContext.
     */
    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        mic = new ModelInterpretationContext(mockContext);
        // Verify the stack is initially empty – this also doubles as a sanity‑check.
        assertTrue(mic.isObjectStackEmpty(), "Object stack should be empty after construction");
    }

    @Test
    @DisplayName("pushObject adds a non‑null object to the top of the stack")
    void pushObject_addsObject() {
        // GIVEN
        String expected = "myString";
        // WHEN
        mic.pushObject(expected);
        // THEN
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(1, stack.size(), "Stack size should be 1 after one push");
        assertSame(expected, stack.peek(), "The object on top of the stack must be the one that was pushed");
    }

    @Test
    @DisplayName("pushObject works with null values")
    void pushObject_allowsNull() {
        // GIVEN
        Object nullObj = null;
        // WHEN
        mic.pushObject(nullObj);
        // THEN
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(1, stack.size(), "Stack size should be 1 after pushing null");
        assertNull(stack.peek(), "The top element should be null");
    }

    @Test
    @DisplayName("pushObject can be called repeatedly and preserves order (LIFO)")
    void pushObject_multiplePushes_preservesLifoOrder() {
        // GIVEN
        Integer first = 1;
        String second = "second";
        Object third = new Object();
        // WHEN
        mic.pushObject(first);
        mic.pushObject(second);
        mic.pushObject(third);
        // THEN
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(3, stack.size(), "Stack should contain three elements");
        // The stack is LIFO, so peek should return the last pushed element.
        assertSame(third, stack.pop(), "First pop should return the last pushed object (third)");
        assertSame(second, stack.pop(), "Second pop should return the second pushed object");
        assertSame(first, stack.pop(), "Third pop should return the first pushed object");
        assertTrue(stack.isEmpty(), "Stack must be empty after popping all elements");
    }

    /**
     * Group: testPushObject_NullObjectStack_ThrowsNullPointerException
     *
     * Simulates a corrupted internal state where {@code objectStack} is {@code null}.
     * The method {@code pushObject} should throw a {@link NullPointerException}
     * irrespective of the argument supplied.
     */
    @Test
    @DisplayName("pushObject throws NPE when internal objectStack is null")
    void pushObject_NullObjectStack_ThrowsNullPointerException() throws Exception {
        // GIVEN – force the private field objectStack to be null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // WHEN / THEN – any call to pushObject must result in NPE
        assertThrows(NullPointerException.class, () -> mic.pushObject("sampleObject"), "Calling pushObject when objectStack is null should throw NullPointerException");
    }

    /**
     * Group: testPushObject_NullObject_PushesNullSuccessfully
     *
     * Verifies that pushing a {@code null} reference is allowed and that the
     * stack reflects this correctly (size incremented and {@code peekObject()}
     * returns {@code null}).
     */
    @Test
    @DisplayName("pushObject pushes null and peekObject returns null")
    void pushObject_NullObject_PushesNullSuccessfully() {
        // GIVEN
        int initialSize = mic.getObjectStack().size();
        // WHEN
        mic.pushObject(null);
        // THEN
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(initialSize + 1, stack.size(), "Stack size should increase by one after pushing null");
        assertNull(mic.peekObject(), "peekObject() must return null after a null has been pushed");
        assertNull(stack.peek(), "Direct stack peek must also be null");
    }
}
