package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Stack;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObjectStack_Test {

    @Mock
    Context // Mockito will provide a dummy Context implementation
    mockContext;

    ModelInterpretationContext mic;

//     private final Context context;

    // lazily initialised
    private Stack<Object> objectStack;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        mic = null;
    }

    /**
     * Returns the internal object stack.  May be {@code null} if no objects have
     * been pushed yet.
     *
     * @return the stack, or {@code null} if it has not been created
     */
    public Stack<Object> getObjectStack() {
        return objectStack;
    }

    /**
     * Pushes an object onto the stack, creating the stack lazily if necessary.
     *
     * @param o the object to push (may be {@code null})
     */
    public void pushObject(Object o) {
        if (objectStack == null) {
            objectStack = new Stack<>();
        }
        objectStack.push(o);
    }

    /**
     * Returns the object at the top of the stack without removing it.
     *
     * @return the top object, or {@code null} if the stack is {@code null}
     *         or empty
     */
    public Object peekObject() {
        if (objectStack == null || objectStack.isEmpty()) {
            return null;
        }
        return objectStack.peek();
    }

    /**
     * Pops the top object from the stack.
     *
     * @return the popped object, or {@code null} if the stack is {@code null}
     *         or empty
     */
    public Object popObject() {
        if (objectStack == null || objectStack.isEmpty()) {
            return null;
        }
        return objectStack.pop();
    }

    @Test
    void getObjectStack_isNotNullAndInitiallyEmpty() {
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull(stack, "Object stack should be instantiated by the constructor");
        assertTrue(stack.isEmpty(), "Object stack should be empty immediately after construction");
    }

    @Test
    void getObjectStack_reflectsPushObjectOperations() {
        Object first = new Object();
        Object second = new Object();
        mic.pushObject(first);
        mic.pushObject(second);
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(2, stack.size(), "Stack size should reflect two pushed objects");
        assertSame(second, stack.peek(), "Top of the stack should be the last pushed object");
        assertSame(second, mic.peekObject(), "peekObject() should return the same element as stack.peek()");
    }

    @Test
    void copyConstructor_createsIndependentObjectStack() {
        // Populate the original instance
        mic.pushObject("original");
        // Create a copy using the copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        // The copy's stack must be a fresh, empty stack (the constructor does not copy objectStack)
        Stack<Object> copyStack = copy.getObjectStack();
        assertNotNull(copyStack, "Copy should have its own object stack instance");
        assertTrue(copyStack.isEmpty(), "Copy's object stack should start empty");
        // Ensure the original stack is untouched by operations on the copy
        assertEquals(1, mic.getObjectStack().size(), "Original stack size should remain unchanged");
        copy.pushObject("copy");
        assertEquals(1, mic.getObjectStack().size(), "Pushing onto copy must not affect original stack");
        assertEquals(1, copy.getObjectStack().size(), "Copy's stack should contain the newly pushed element");
    }

    /* --------------------------------------------------------------
     *  1. Initial state – the stack is not created yet (null)
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Initially getObjectStack() returns null")
    void getObjectStack_initiallyNull() {
        // The constructor does not initialise the internal stack
        Stack<Object> stack = mic.getObjectStack();
        assertNull(stack, "A freshly instantiated ModelInterpretationContext should have a null objectStack");
    }

    /* --------------------------------------------------------------
     *  2. After a single push – stack is created and contains the element
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("After pushObject(\"first\") the stack is non‑null and contains the element")
    void getObjectStack_afterSinglePush() {
        Object first = "first";
        mic.pushObject(first);
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull(stack, "objectStack should be lazily created after first push");
        assertEquals(1, stack.size(), "Stack size must be 1 after a single push");
        assertSame(first, stack.peek(), "Top of the stack must be the pushed object");
        assertSame(first, mic.peekObject(), "peekObject() must return the same element as stack.peek()");
    }

    /* --------------------------------------------------------------
     *  3. After two pushes – verify LIFO order and internal consistency
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Two pushes result in a stack reflecting LIFO order")
    void getObjectStack_afterTwoPushes() {
        Object first = "first";
        Object second = "second";
        mic.pushObject(first);
        mic.pushObject(second);
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull(stack, "Stack must exist after pushes");
        assertEquals(2, stack.size(), "Stack size should be 2 after two pushes");
        assertSame(second, stack.peek(), "Top element must be the last pushed object");
        // The element at index 0 is the bottom of the stack (first pushed)
        assertSame(first, stack.get(0), "Second element from the bottom must be the first pushed object");
    }

    /* --------------------------------------------------------------
     *  4. Mutating the returned Stack must affect the internal state
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Popping via the returned Stack updates the context's internal state")
    void getObjectStack_popViaReturnedStackUpdatesContext() {
        Object first = "first";
        Object second = "second";
        mic.pushObject(first);
        mic.pushObject(second);
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull(stack, "Stack must be non‑null before pop");
        // Pop using the reference obtained from getObjectStack()
        Object popped = stack.pop();
        assertSame(second, popped, "pop() should return the last pushed element");
        // Internal state must now reflect a single element
        assertEquals(1, mic.getObjectStack().size(), "Internal stack size should be 1 after pop");
        assertSame(first, mic.peekObject(), "peekObject() must now return the remaining element");
    }

    /* --------------------------------------------------------------
     *  5. Null element handling – pushing a null reference is allowed
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Pushing null results in a stack containing a null top element")
    void getObjectStack_nullElementHandling() {
        // push a null reference
        mic.pushObject(null);
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull(stack, "Stack should be created even when null is pushed");
        assertEquals(1, stack.size(), "Stack size must be 1 after pushing null");
        assertNull(stack.peek(), "Top element must be null");
    }
}