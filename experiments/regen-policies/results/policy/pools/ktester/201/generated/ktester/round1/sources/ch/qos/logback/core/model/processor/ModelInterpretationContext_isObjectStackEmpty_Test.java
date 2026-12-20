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

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test case
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns true when the stack is initially empty")
    void shouldReturnTrueWhenStackIsEmpty() {
        // Given: a newly created ModelInterpretationContext (objectStack is empty)
        // When:
        boolean empty = mic.isObjectStackEmpty();
        // Then:
        assertTrue(empty, "objectStack should be reported as empty immediately after construction");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns false after an object is pushed")
    void shouldReturnFalseWhenStackHasElements() {
        // Given:
        // push a dummy object onto the stack
        mic.pushObject(new Object());
        // When:
        boolean empty = mic.isObjectStackEmpty();
        // Then:
        assertFalse(empty, "objectStack should not be empty after pushing an element");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns true after pushing and then popping the only element")
    void shouldReturnTrueAfterPushAndPop() {
        // Given:
        Object dummy = new Object();
        mic.pushObject(dummy);
        // Ensure it is not empty after the push
        assertFalse(mic.isObjectStackEmpty(), "pre‑condition failed: stack should not be empty after push");
        // When:
        // remove the element we just added
        Object popped = mic.popObject();
        assertSame(dummy, popped, "popObject should return the same instance that was pushed");
        // Then:
        assertTrue(mic.isObjectStackEmpty(), "objectStack should be empty after popping the only element");
    }

    @Test
    @DisplayName("isObjectStackEmpty() returns false when a null reference is pushed")
    void shouldReturnFalseWhenNullIsPushed() {
        // Given: push a null reference onto the stack
        mic.pushObject(null);
        // When:
        boolean empty = mic.isObjectStackEmpty();
        // Then:
        assertFalse(empty, "objectStack should not be empty after pushing a null reference");
    }

    @Test
    @DisplayName("isObjectStackEmpty() throws NullPointerException when internal stack is null")
    void shouldThrowNPEWhenInternalStackIsNull() throws Exception {
        // Given: force the private field 'objectStack' to null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // When / Then: invoking the method should result in NPE
        assertThrows(NullPointerException.class, mic::isObjectStackEmpty, "Calling isObjectStackEmpty() with a null internal stack should throw NullPointerException");
    }
}
