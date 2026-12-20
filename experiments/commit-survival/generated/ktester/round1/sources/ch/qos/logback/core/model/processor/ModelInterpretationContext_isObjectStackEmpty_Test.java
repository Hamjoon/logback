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
    private Context // Mockito will provide a mock instance
    mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state
        mic = null;
    }

    @Test
    void shouldReturnTrueWhenObjectStackIsEmpty() {
        // Given: a newly created ModelInterpretationContext (objectStack is empty)
        // When:
        boolean empty = mic.isObjectStackEmpty();
        // Then:
        assertTrue(empty, "Object stack should be reported as empty");
    }

    @Test
    void shouldReturnFalseWhenObjectStackIsNotEmpty() {
        // Given:
        // push a dummy object onto the stack
        mic.pushObject(new Object());
        // When:
        boolean empty = mic.isObjectStackEmpty();
        // Then:
        assertFalse(empty, "Object stack should not be reported as empty after a push");
    }

    @Test
    void shouldReturnTrueAfterPoppingAllObjects() {
        // Given: push a single object
        Object dummy = new Object();
        mic.pushObject(dummy);
        // When: pop the only element
        Object popped = mic.popObject();
        assertEquals(dummy, popped, "Popped object should be the one that was pushed");
        // Then: the stack must be empty
        assertTrue(mic.isObjectStackEmpty(), "Object stack should be empty after popping the last element");
    }

    @Test
    void shouldThrowNPEWhenObjectStackIsNull() throws Exception {
        // Given: forcibly set the internal objectStack field to null to simulate corruption
        Field objectStackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        objectStackField.setAccessible(true);
        objectStackField.set(mic, null);
        // When / Then: invoking isObjectStackEmpty() must throw NullPointerException
        assertThrows(NullPointerException.class, mic::isObjectStackEmpty, "Calling isObjectStackEmpty() with a null internal stack should throw NPE");
    }
}
