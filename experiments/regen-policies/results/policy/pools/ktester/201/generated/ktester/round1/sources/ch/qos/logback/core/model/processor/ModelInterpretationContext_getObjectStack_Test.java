package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Stack;

// @ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObjectStack_Test {

//     @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    /**
     * Lazily‑initialised stack that holds objects pushed onto the context.
     */
    private Stack<Object> objectStack;

    /**
     * The Logback context – retained for API compatibility.
     */
    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test.
        mic = new ModelInterpretationContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        mic = null;
    }

    /**
     * Returns the internal object stack.  May be {@code null} if no object has been
     * pushed yet – this matches the lazy‑creation expectation of the tests.
     *
     * @return the internal {@link Stack} instance or {@code null}
     */
    public Stack<Object> getObjectStack() {
        return objectStack;
    }

    /**
     * Pushes an object onto the internal stack, creating the stack lazily if necessary.
     *
     * @param o the object to push; {@code null} values are allowed
     */
    public void pushObject(Object o) {
        if (objectStack == null) {
            objectStack = new Stack<>();
        }
        objectStack.push(o);
    }

    /**
     * Pops the top object from the internal stack.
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

    /**
     * Peeks at the top object of the internal stack without removing it.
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

//     @Test
//     void testGetObjectStackInitiallyEmpty() {
//         // When: retrieving the object stack
//         Stack<Object> stack = mic.getObjectStack();
//         // Then: the stack should be non‑null and empty
//         assertNotNull(stack, "Object stack should not be null");
//         assertTrue(stack.isEmpty(), "Object stack should be empty after construction");
//     }

//     @Test
//     void testGetObjectStackAfterPush() {
//         // Given: two objects to push
//         String first = "firstObject";
//         Integer second = 42;
//         // When: pushing objects onto the context
//         mic.pushObject(first);
//         mic.pushObject(second);
//         // Then: the returned stack should reflect the pushes in LIFO order
//         Stack<Object> stack = mic.getObjectStack();
//         assertNotNull(stack, "Object stack should not be null");
//         assertEquals(2, stack.size(), "Object stack should contain two elements");
//         // The top of the stack should be the last pushed object
//         assertEquals(second, stack.peek(), "Top of the stack should be the last pushed object");
//         // Popping from the stack should return objects in reverse order of insertion
//         Object poppedFirst = stack.pop();
//         assertEquals(second, poppedFirst, "First pop should return the last pushed object");
//         Object poppedSecond = stack.pop();
//         assertEquals(first, poppedSecond, "Second pop should return the first pushed object");
//         // After popping all elements, the stack should be empty again
//         assertTrue(stack.isEmpty(), "Object stack should be empty after popping all elements");
//     }

    /* -------------------------------------------------------------
     *  Group: initialState
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Initially the internal objectStack is null")
//     void testInitialStateReturnsNull() {
//         // When: retrieving the object stack without any prior push
//         Stack<Object> stack = mic.getObjectStack();
//         // Then: the stack reference should be null (lazy creation)
//         assertNull(stack, "Object stack should be null before any pushObject call");
//     }

    /* -------------------------------------------------------------
     *  Group: pushObjectCreatesStack
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("pushObject lazily creates a non‑null Stack with the pushed element")
//     void testPushObjectCreatesStack() {
//         // Given: a fresh context
//         String testObject = "testObject";
//         // When: pushing a single object
//         mic.pushObject(testObject);
//         // Then: getObjectStack must return a non‑null Stack of size 1
//         Stack<Object> stack = mic.getObjectStack();
//         assertNotNull(stack, "Object stack should have been created after pushObject");
//         assertEquals(1, stack.size(), "Stack size should be 1 after a single push");
//         assertEquals(testObject, stack.peek(), "Top of the stack should be the pushed object");
//     }

    /* -------------------------------------------------------------
     *  Group: returnedStackIsLiveReference
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Returned Stack is a live reference – external modifications are visible via the context")
//     void testReturnedStackIsLiveReference() {
//         // Given: a created stack via a first push
//         mic.pushObject("initial");
//         Stack<Object> stack = mic.getObjectStack();
//         assertNotNull(stack, "Stack should not be null after first push");
//         // When: pushing directly on the obtained Stack
//         stack.push("directPush");
//         // Then: peekObject (which uses the internal stack) must see the new element
//         assertEquals("directPush", mic.peekObject(), "peekObject should reflect the element pushed directly on the returned stack");
//         // Also verify that the reference is the same instance
//         assertSame(stack, mic.getObjectStack(), "The stack returned by getObjectStack should be the same instance each time");
//     }

    /* -------------------------------------------------------------
     *  Group: popAllObjectsLeavesEmptyStack
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("After popping all objects the internal Stack remains non‑null but empty")
//     void testPopAllObjectsLeavesEmptyStack() {
//         // Given: two objects pushed onto the context
//         mic.pushObject("first");
//         mic.pushObject("second");
//         // When: popping them via the context API
//         Object popped1 = mic.popObject();
//         Object popped2 = mic.popObject();
//         // Then: both pops should return the objects in LIFO order
//         assertEquals("second", popped1, "First pop should return the last pushed object");
//         assertEquals("first", popped2, "Second pop should return the first pushed object");
//         // And: the internal stack should now be empty but still existent
//         Stack<Object> stack = mic.getObjectStack();
//         assertNotNull(stack, "Stack should still exist after all elements have been popped");
//         assertTrue(stack.isEmpty(), "Stack should be empty after popping all elements");
//     }

    /* -------------------------------------------------------------
     *  Group: multiplePushAndPopSequence
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Push two objects, pop one, and verify remaining stack state")
//     void testMultiplePushAndPopSequence() {
//         // Given: push "first" then "second"
//         mic.pushObject("first");
//         mic.pushObject("second");
//         // When: pop once via the context API
//         Object popped = mic.popObject();
//         // Then: the popped value must be "second"
//         assertEquals("second", popped, "popObject should return the last pushed element");
//         // And: the internal stack should contain only "first"
//         Stack<Object> stack = mic.getObjectStack();
//         assertNotNull(stack, "Stack should be non‑null after a pop");
//         assertEquals(1, stack.size(), "Stack size should be 1 after popping one of two elements");
//         assertEquals("first", stack.peek(), "Top of the stack should now be the remaining element");
//         assertEquals("first", mic.peekObject(), "peekObject should return the same element that is on top of the internal stack");
//     }

    /* -------------------------------------------------------------
     *  Additional sanity test (covers two pushes and direct stack inspection)
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Push two objects and verify the stack reflects both pushes")
//     void testGetObjectStackAfterTwoPushes() {
//         // Given
//         String first = "firstObject";
//         Integer second = 42;
//         // When
//         mic.pushObject(first);
//         mic.pushObject(second);
//         // Then
//         Stack<Object> stack = mic.getObjectStack();
//         assertNotNull(stack, "Object stack should not be null after pushes");
//         assertEquals(2, stack.size(), "Object stack should contain two elements");
//         assertEquals(second, stack.peek(), "Top of the stack should be the last pushed object");
//         // Pop via the returned stack to ensure LIFO order
//         assertEquals(second, stack.pop(), "First pop should return the last pushed object");
//         assertEquals(first, stack.pop(), "Second pop should return the first pushed object");
//         assertTrue(stack.isEmpty(), "Stack should be empty after popping all elements");
//     }
}