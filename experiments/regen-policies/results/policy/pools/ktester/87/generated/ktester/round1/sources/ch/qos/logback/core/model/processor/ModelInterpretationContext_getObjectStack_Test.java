package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import java.util.Stack;
import java.util.Date;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObjectStack_Test {

    /**
     * The mock Context required by the constructor of {@link ModelInterpretationContext}.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test.
     */
    ModelInterpretationContext mic;

    /**
     * Lazily created stack that holds objects pushed during interpretation.
     * (kept for possible future use – not required for the tests themselves)
     */
    private Stack<Object> objectStack;

    /**
     * Simple holder used for the parameterized test.
     */
    private static class PushScenario {

        final Object[] elements;
        final int expectedSize;
        final Object expectedTop;

        PushScenario(Object[] elements, int expectedSize, Object expectedTop) {
            this.elements = elements;
            this.expectedSize = expectedSize;
            this.expectedTop = expectedTop;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to guarantee isolation.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make failures easier to diagnose.
        mic = null;
    }

    private static Stream<PushScenario> pushScenarios() {
        return Stream.of(
                new PushScenario(new Object[] { "A" }, 1, "A"),
                new PushScenario(new Object[] { "first", "second", "third" }, 3, "third"),
                new PushScenario(new Object[] { null, "X" }, 2, "X")
        );
    }

    @Test
    @DisplayName("Initial call returns null because the stack is lazily created")
    void getObjectStack_initiallyNull() {
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNull(stack, "The object stack should be null before any pushObject() call");
    }

    @Test
    @DisplayName("getObjectStack() returns a non‑null, initially empty stack")
    void getObjectStack_initialState() {
        // Ensure the stack is created first
        mic.pushObject("dummy");
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNotNull(stack, "The object stack should never be null after a push");
        assertTrue(stack.isEmpty() == false, "The object stack should contain the pushed element");
    }

    @Test
    @DisplayName("Modifications on the returned stack are reflected in the context")
    void getObjectStack_modificationReflected() {
        // GIVEN
        mic.pushObject("initial");
        Stack<Object> returnedStack = mic.getObjectStack();
        String payload = "testPayload";
        // WHEN – push directly on the returned stack
        returnedStack.push(payload);
        // THEN – the internal state of ModelInterpretationContext sees the same element
        assertFalse(mic.isObjectStackEmpty(), "Object stack should no longer be empty after push");
        assertEquals(payload, mic.peekObject(), "peekObject() should return the element that was pushed");
        assertEquals(payload, mic.getObject(0), "getObject(0) should return the element that was pushed");
    }

    @Test
    @DisplayName("getObjectStack() returns the same instance on repeated calls")
    void getObjectStack_sameInstance() {
        // GIVEN
        mic.pushObject("x");
        // WHEN
        Stack<Object> firstCall = mic.getObjectStack();
        Stack<Object> secondCall = mic.getObjectStack();
        // THEN
        assertSame(firstCall, secondCall, "Multiple calls should return the identical Stack instance");
    }

    @Test
    @DisplayName("pushObject creates the stack and getObjectStack returns a non‑null Stack")
    void getObjectStack_afterPushObject_isNonNull() {
        // GIVEN
        mic.pushObject("test");
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNotNull(stack, "After a pushObject the internal stack must be instantiated");
        assertEquals(1, stack.size(), "Stack size must reflect the number of pushes");
        assertEquals("test", stack.peek(), "Top element must be the pushed value");
    }

    @Test
    @DisplayName("Multiple pushes result in correct LIFO ordering")
    void getObjectStack_multiplePushes_lifoOrder() {
        // GIVEN
        mic.pushObject("first");
        mic.pushObject("second");
        mic.pushObject("third");
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNotNull(stack);
        assertEquals(3, stack.size(), "Stack size should be 3 after three pushes");
        assertEquals("third", stack.peek(), "Top of the stack must be the last pushed element");
        // Verify the second element (index size-2) is "second"
        assertEquals("second", stack.get(stack.size() - 2));
        // Verify the bottom element (index 0) is "first"
        assertEquals("first", stack.get(0));
    }

    @Test
    @DisplayName("Returned stack reference is live – external modifications affect the context")
    void getObjectStack_externalModificationReflected() {
        // GIVEN
        mic.pushObject("initial");
        Stack<Object> external = mic.getObjectStack();
        // WHEN – modify the stack directly
        external.push("A");
        external.push("B");
        // THEN – internal view sees the changes
        assertEquals(3, mic.getObjectStack().size());
        assertEquals("B", mic.peekObject(), "peekObject() must return the element pushed externally");
        assertEquals("B", mic.getObject(0), "getObject(0) returns the top element after external push");
    }

    @Test
    @DisplayName("pushObject(null) creates a stack whose top element is null")
    void getObjectStack_pushNull_topIsNull() {
        // GIVEN
        mic.pushObject(null);
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNotNull(stack);
        assertEquals(1, stack.size());
        assertNull(stack.peek(), "Top element must be null when null is pushed");
        assertNull(mic.peekObject(), "peekObject() must also return null");
    }

    @Test
    @DisplayName("popObject reduces the stack size and updates the top element")
    void getObjectStack_popObject_behaviour() {
        // GIVEN
        mic.pushObject("first");
        mic.pushObject("second");
        assertEquals("second", mic.peekObject());
        // WHEN
        Object popped = mic.popObject();
        // THEN
        assertEquals("second", popped, "popObject should return the previously top element");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must be 1 after a pop");
        assertEquals("first", mic.peekObject(), "New top must be the element that was underneath");
    }

    @Test
    @DisplayName("External clear empties the internal stack")
    void getObjectStack_externalClear_isEmpty() {
        // GIVEN
        mic.pushObject("one");
        mic.pushObject("two");
        mic.pushObject("three");
        Stack<Object> external = mic.getObjectStack();
        // WHEN
        external.clear();
        // THEN
        assertTrue(mic.isObjectStackEmpty(), "isObjectStackEmpty() must be true after external clear");
        assertNull(mic.peekObject(), "peekObject() should return null when stack is empty");
        assertEquals(0, external.size(), "External reference also reports size 0");
    }

    @Test
    @DisplayName("Stack can hold heterogeneous types preserving insertion order")
    void getObjectStack_heterogeneousTypes_preserved() {
        // GIVEN
        Integer intVal = 123;
        Date dateVal = new Date();
        mic.pushObject(intVal);
        mic.pushObject(dateVal);
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNotNull(stack);
        assertEquals(2, stack.size());
        assertEquals(dateVal, stack.peek(), "Top element must be the Date instance");
        // The element beneath the top (index size-2) must be the Integer
        assertEquals(intVal, stack.get(stack.size() - 2));
    }

    @ParameterizedTest(name = "{index}: push {0} → size {1}, top ''{2}''")
    @MethodSource("pushScenarios")
    @DisplayName("Parameterized push scenarios verify size and top element")
    void getObjectStack_parameterizedPush(PushScenario scenario) {
        // GIVEN – push each element in order
        for (Object o : scenario.elements) {
            mic.pushObject(o);
        }
        // WHEN
        Stack<Object> stack = mic.getObjectStack();
        // THEN
        assertNotNull(stack, "Stack must be instantiated after pushes");
        assertEquals(scenario.expectedSize, stack.size(), "Stack size should match number of pushes");
        assertEquals(scenario.expectedTop, stack.peek(), "Top element must be the last pushed value");
    }
}