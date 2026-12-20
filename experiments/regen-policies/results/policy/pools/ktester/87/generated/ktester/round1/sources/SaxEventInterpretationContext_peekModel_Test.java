package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Stack;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_peekModel_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the internal stack is cleared so tests stay independent.
        // The stack may be null in one test; guard against NPE.
        if (interpretationContext.modelStack != null) {
            interpretationContext.modelStack.clear();
        }
    }

    @Test
    void peekModel_returnsNull_whenStackIsEmpty() {
        // Given: a newly created context (its modelStack is empty)
        assertTrue(interpretationContext.isModelStackEmpty(), "Pre‑condition: model stack should be empty");
        // When
        Model result = interpretationContext.peekModel();
        // Then
        assertNull(result, "peekModel should return null when the stack is empty");
    }

    @Test
    void peekModel_returnsTopModel_whenStackHasElements() {
        // Given
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        // push two models; the second one is on the top of the stack
        interpretationContext.pushModel(first);
        interpretationContext.pushModel(second);
        // When
        Model top = interpretationContext.peekModel();
        // Then
        assertNotNull(top, "peekModel should not return null when the stack has elements");
        assertSame(second, top, "peekModel should return the model at the top of the stack");
    }

    @Test
    void peekModel_doesNotRemoveElementFromStack() {
        // Given
        Model only = mock(Model.class);
        interpretationContext.pushModel(only);
        int sizeBefore = interpretationContext.modelStack.size();
        // When
        Model peeked = interpretationContext.peekModel();
        // Then
        assertSame(only, peeked, "peekModel should return the sole element");
        assertEquals(sizeBefore, interpretationContext.modelStack.size(), "peekModel must not modify the stack size");
    }

    /**
     * Group: peekModel_whenStackIsEmpty_returnsNull
     *
     * Verifies that {@code peekModel()} returns {@code null} when the internal
     * model stack is empty.
     */
    @Test
    void peekModel_whenStackIsEmpty_returnsNull() {
        // Pre‑condition: the stack must be empty
        assertTrue(interpretationContext.isModelStackEmpty(), "Pre‑condition: model stack should be empty");
        // Exercise
        Model result = interpretationContext.peekModel();
        // Verify
        assertNull(result, "peekModel should return null when the stack is empty");
    }

    /**
     * Group: peekModel_whenStackIsNotEmpty_returnsTopModel
     *
     * Pushes two models and checks that the topmost one is returned.
     */
    @Test
    void peekModel_whenStackIsNotEmpty_returnsTopModel() {
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        // Push two models; the second becomes the stack top
        interpretationContext.pushModel(first);
        interpretationContext.pushModel(second);
        // Exercise
        Model top = interpretationContext.peekModel();
        // Verify
        assertNotNull(top, "peekModel should not return null when the stack has elements");
        assertSame(second, top, "peekModel must return the model at the top of the stack");
    }

    /**
     * Group: peekModel_returnsSameReference
     *
     * Ensures that the reference returned by {@code peekModel()} is exactly the
     * same object that was pushed (no copying takes place).
     */
    @Test
    void peekModel_returnsSameReference() {
        Model uniqueModel = mock(Model.class);
        interpretationContext.pushModel(uniqueModel);
        Model peeked = interpretationContext.peekModel();
        assertSame(uniqueModel, peeked, "peekModel should return the exact same reference that was pushed");
    }

    /**
     * Group: peekModel_doesNotAlterStackSize
     *
     * Confirms that calling {@code peekModel()} does not modify the size of the
     * internal stack.
     */
    @Test
    void peekModel_doesNotAlterStackSize() {
        Model only = mock(Model.class);
        interpretationContext.pushModel(only);
        int sizeBefore = interpretationContext.modelStack.size();
        // Exercise
        Model peeked = interpretationContext.peekModel();
        // Verify
        assertSame(only, peeked, "peekModel should return the sole element");
        assertEquals(sizeBefore, interpretationContext.modelStack.size(), "peekModel must not change the stack size");
    }

    /**
     * Group: peekModel_whenModelStackIsNull_throwsNullPointerException
     *
     * Uses reflection to set the internal {@code modelStack} field to {@code null}
     * and expects a {@link NullPointerException} when {@code peekModel()} is invoked.
     */
    @Test
    void peekModel_whenModelStackIsNull_throwsNullPointerException() throws Exception {
        // Obtain the private (package‑private) field via reflection
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        // Preserve the original stack so we can restore it after the test
        @SuppressWarnings("unchecked")
        Stack<Model> originalStack = (Stack<Model>) stackField.get(interpretationContext);
        try {
            // Inject a null value
            stackField.set(interpretationContext, null);
            // Exercise & Verify
            assertThrows(NullPointerException.class, () -> interpretationContext.peekModel(), "peekModel should throw NullPointerException when modelStack is null");
        } finally {
            // Restore a non‑null stack to avoid NPE in @AfterEach teardown
            stackField.set(interpretationContext, (originalStack != null) ? originalStack : new Stack<>());
        }
    }
}
