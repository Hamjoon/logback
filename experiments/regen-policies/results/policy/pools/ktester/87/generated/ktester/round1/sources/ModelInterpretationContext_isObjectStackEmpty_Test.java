package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isObjectStackEmpty_Test {

    /**
     * The instance under test.
     */
    private ModelInterpretationContext mic;

    /**
     * Mocked {@link Context} required by the constructor of {@link ModelInterpretationContext}.
     */
    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor initialises an empty objectStack, which is the state we want for the first test.
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns true when the stack is newly created and empty")
    void shouldReturnTrueWhenStackIsEmpty() {
        // GIVEN – a freshly constructed ModelInterpretationContext (handled in @BeforeEach)
        // WHEN
        boolean empty = mic.isObjectStackEmpty();
        // THEN
        assertTrue(empty, "The object stack should be reported as empty immediately after construction");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns false after an object has been pushed onto the stack")
    void shouldReturnFalseWhenStackHasElements() {
        // GIVEN
        Object dummy = new Object();
        // public API adds an element to the internal stack
        mic.pushObject(dummy);
        // WHEN
        boolean empty = mic.isObjectStackEmpty();
        // THEN
        assertFalse(empty, "The object stack should not be reported as empty after an element is pushed");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns true after pushing and then popping the only element")
    void shouldReturnTrueAfterPushAndPop() {
        // GIVEN
        Object dummy = new Object();
        mic.pushObject(dummy);
        // popObject is part of the public API and removes the top element
        Object popped = mic.popObject();
        assertSame(dummy, popped, "Popped element should be the same as the one that was pushed");
        // WHEN
        boolean empty = mic.isObjectStackEmpty();
        // THEN
        assertTrue(empty, "The object stack should be empty again after the sole element is popped");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns false when a null reference is pushed")
    void shouldReturnFalseWhenPushingNullObject() {
        // GIVEN
        // pushing a null still creates a stack entry
        mic.pushObject(null);
        // WHEN
        boolean empty = mic.isObjectStackEmpty();
        // THEN
        assertFalse(empty, "Pushing null should still make the stack non‑empty");
    }

    @Test
    @DisplayName("isObjectStackEmpty() throws NullPointerException when internal stack is null")
    void shouldThrowNPEWhenInternalStackIsNull() throws Exception {
        // GIVEN – force the private field `objectStack` to be null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, mic::isObjectStackEmpty, "Calling isObjectStackEmpty() with a null internal stack should throw NPE");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns false after multiple pushes and a single pop")
    void shouldReturnFalseWhenPartialPops() {
        // GIVEN – push three distinct objects
        Object o1 = new Object();
        Object o2 = new Object();
        Object o3 = new Object();
        mic.pushObject(o1);
        mic.pushObject(o2);
        mic.pushObject(o3);
        // pop only one element
        Object popped = mic.popObject();
        assertSame(o3, popped, "The popped element should be the last one pushed (LIFO)");
        // WHEN
        boolean empty = mic.isObjectStackEmpty();
        // THEN
        assertFalse(empty, "Stack should still contain two elements after a single pop");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns true after all elements are popped following multiple pushes")
    void shouldReturnTrueWhenAllElementsPoppedAfterMultiplePushes() {
        // GIVEN – push three objects
        mic.pushObject(new Object());
        mic.pushObject(new Object());
        mic.pushObject(new Object());
        // pop all three
        mic.popObject();
        mic.popObject();
        mic.popObject();
        // WHEN
        boolean empty = mic.isObjectStackEmpty();
        // THEN
        assertTrue(empty, "Stack should be empty after popping all previously pushed elements");
    }
}
