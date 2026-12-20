package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
// <-- added import for Mockito's mock()
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_pushModel_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context // Context required by the constructor
    mockContext;

    @Mock
    SaxEventInterpreter // SaxEventInterpreter required by the constructor
    mockInterpreter;

    // ----- object under test ------------------------------------------------
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Simple instantiation with mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach()throws Exception {
        /*
         * The original implementation called {@code isModelStackEmpty()} which
         * dereferences the private {@code modelStack} field.  If a test has set
         * this field to {@code null} (to simulate a corrupted state), the call
         * throws a NPE and the test framework reports a failure in the
         * teardown phase.
         *
         * To avoid this, we obtain the field via reflection and only clear it
         * when it is non‑null.  This leaves the test class in a clean state
         * without triggering another exception.
         */
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        Object stackObj = stackField.get(interpretationContext);
        if (stackObj instanceof java.util.Stack) {
            @SuppressWarnings("unchecked")
            java.util.Stack<Model> stack = (java.util.Stack<Model>) stackObj;
            while (!stack.isEmpty()) {
                interpretationContext.popModel();
            }
        }
        // If the stack is null we simply leave it; the next test will create a
        // fresh interpretationContext instance.
    }

    @Test
    void pushModel_shouldAddModelToStack_andMakeItPeekable() {
        // GIVEN
        Model model = mock(Model.class);
        // WHEN
        interpretationContext.pushModel(model);
        // THEN
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should not be empty after pushing a model");
        assertSame(model, interpretationContext.peekModel(), "The model on top of the stack should be the one that was pushed");
        assertSame(model, interpretationContext.popModel(), "popModel should return the same instance that was pushed");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping the only element");
    }

    @Test
    void pushModel_multipleCalls_shouldMaintainLIFOOrder() {
        // GIVEN
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        // WHEN
        interpretationContext.pushModel(first);
        interpretationContext.pushModel(second);
        // THEN
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should contain two elements");
        // The last pushed element must be on top.
        assertSame(second, interpretationContext.peekModel(), "Top of the stack should be the most recently pushed model");
        // Pop should return the second, then the first.
        assertSame(second, interpretationContext.popModel(), "First pop should return the second model");
        assertSame(first, interpretationContext.popModel(), "Second pop should return the first model");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping all elements");
    }

    /**
     * When the internal {@code modelStack} field is {@code null},
     * {@link SaxEventInterpretationContext#pushModel(Model)} should throw a {@link NullPointerException}.
     * This scenario simulates a corrupted internal state (e.g., after deserialization failure).
     */
    @Test
    void pushModel_whenModelStackIsNull_throwsNullPointerException() throws Exception {
        // GIVEN: force the private field 'modelStack' to be null via reflection
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        Model anyModel = mock(Model.class);
        // WHEN / THEN: calling pushModel must result in NPE
        assertThrows(NullPointerException.class, () -> interpretationContext.pushModel(anyModel), "pushModel should throw NullPointerException when internal modelStack is null");
    }
}