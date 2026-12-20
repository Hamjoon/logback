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

    /**
     * The context required by the {@link SaxEventInterpretationContext} constructor.
     */
    @Mock
    Context mockContext;

    /**
     * A mock {@link SaxEventInterpreter} – its behaviour is irrelevant for these tests.
     */
    @Mock
    SaxEventInterpreter mockInterpreter;

    /**
     * Instance under test.
     */
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor creates a fresh Stack<Model>, so each test gets a clean state.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    @DisplayName("peekModel() returns null when the model stack is empty")
    void peekModelReturnsNullWhenStackEmpty() {
        // Given: a freshly created interpretation context (stack is empty)
        // When
        Model result = interpretationContext.peekModel();
        // Then
        assertNull(result, "peekModel() should return null for an empty model stack");
    }

    @Test
    @DisplayName("peekModel() returns the only model on the stack without removing it")
    void peekModelReturnsSingleModel() {
        // Given
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        assertFalse(interpretationContext.isModelStackEmpty(), "Precondition: stack must contain the model");
        int sizeBefore = interpretationContext.getCopyOfModelStack().size();
        // When
        Model peeked = interpretationContext.peekModel();
        // Then
        assertSame(model, peeked, "peekModel() should return the model that was pushed");
        assertEquals(sizeBefore, interpretationContext.getCopyOfModelStack().size(), "peekModel() must not modify the stack size");
    }

    @Test
    @DisplayName("peekModel() returns the top model when multiple models are present")
    void peekModelReturnsTopModelInMultiElementStack() {
        // Given
        Model bottom = mock(Model.class);
        Model middle = mock(Model.class);
        Model top = mock(Model.class);
        interpretationContext.pushModel(bottom);
        interpretationContext.pushModel(middle);
        interpretationContext.pushModel(top);
        int sizeBefore = interpretationContext.getCopyOfModelStack().size();
        // When
        Model peeked = interpretationContext.peekModel();
        // Then
        assertSame(top, peeked, "peekModel() should return the most recently pushed model (the stack top)");
        assertEquals(sizeBefore, interpretationContext.getCopyOfModelStack().size(), "peekModel() must not alter the stack size");
    }

    @Test
    @DisplayName("peekModel() returns null after pushing a model and then popping it")
    void peekModelReturnsNullAfterPushAndPop() {
        // Given
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        Model popped = interpretationContext.popModel();
        assertSame(model, popped, "popModel() should return the previously pushed model");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after pop");
        // When
        Model result = interpretationContext.peekModel();
        // Then
        assertNull(result, "peekModel() should return null after the stack becomes empty");
    }

    @Test
    @DisplayName("peekModel() is idempotent – consecutive calls return the same instance")
    void peekModelIdempotentPeek() {
        // Given
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        // When
        Model firstPeek = interpretationContext.peekModel();
        Model secondPeek = interpretationContext.peekModel();
        // Then
        assertSame(model, firstPeek, "First peek should return the pushed model");
        assertSame(model, secondPeek, "Second peek should return the same model");
        assertSame(firstPeek, secondPeek, "Both peeks must return the identical instance");
    }

    @Test
    @DisplayName("peekModel() throws NullPointerException when internal modelStack is null")
    void peekModelThrowsWhenStackIsNull() throws Exception {
        // Given: use reflection to set the private field `modelStack` to null
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // When / Then
        assertThrows(NullPointerException.class, () -> interpretationContext.peekModel(), "Calling peekModel() with a null internal stack should throw NullPointerException");
    }
}
