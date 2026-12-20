package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_getInterpretationContext_Test {

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private SaxEventInterpretationContext mockContext;

    private TestJoranConfigurator configurator;

    /**
     * Concrete subclass used only for testing.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {

        TestJoranConfigurator(SaxEventInterpreter interpreter) {
            // The field {@code saxEventInterpreter} is protected in the
            // superclass hierarchy, so we can assign it directly.
            this.saxEventInterpreter = interpreter;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for this test.
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No‑op for this test.
        }

        @Override
        public void buildModelInterpretationContext() {
            // No‑op for this test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the configurator with a mocked interpreter.
        configurator = new TestJoranConfigurator(mockInterpreter);
        // Stub the interpreter to return the mocked context.
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockInterpreter, mockContext);
    }

    @Test
    void getInterpretationContext_returnsContextFromInterpreter() {
        // When
        SaxEventInterpretationContext returned = configurator.getInterpretationContext();
        // Then
        assertSame(mockContext, returned, "The returned SaxEventInterpretationContext should be the one provided by the SaxEventInterpreter");
        // Verify interaction
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }

    /* --------------------------------------------------------------
     *  Test group: getInterpretationContext_NullContext
     * -------------------------------------------------------------- */
    @Test
    void getInterpretationContext_returnsNullWhenInterpreterReturnsNull() {
        // Arrange: interpreter returns null
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(null);
        // When
        SaxEventInterpretationContext returned = configurator.getInterpretationContext();
        // Then
        assertNull(returned, "When the interpreter returns null, the method should propagate null");
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }

    /* --------------------------------------------------------------
     *  Test group: getInterpretationContext_UpdatedInterpreter
     * -------------------------------------------------------------- */
    @Test
    void getInterpretationContext_delegatesToUpdatedInterpreter() {
        // First call with the initial interpreter (already stubbed in @BeforeEach)
        assertSame(mockContext, configurator.getInterpretationContext(), "Initial call should return the first mock context");
        // Create a second interpreter and context
        SaxEventInterpreter secondMockInterpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext secondMockContext = mock(SaxEventInterpretationContext.class);
        when(secondMockInterpreter.getSaxEventInterpretationContext()).thenReturn(secondMockContext);
        // Replace the internal interpreter (protected field, accessible because test is in same package)
        configurator.saxEventInterpreter = secondMockInterpreter;
        // When: call again after replacement
        SaxEventInterpretationContext returned = configurator.getInterpretationContext();
        // Then: should return the context from the new interpreter
        assertSame(secondMockContext, returned, "After replacing the interpreter, the method should delegate to the new interpreter");
        verify(secondMockInterpreter, times(1)).getSaxEventInterpretationContext();
    }

    /* --------------------------------------------------------------
     *  Test group: getInterpretationContext_NullInterpreter
     * -------------------------------------------------------------- */
    @Test
    void getInterpretationContext_throwsNPEWhenInterpreterIsNull() {
        // Arrange: configurator with a null interpreter
        configurator = new TestJoranConfigurator(null);
        // When / Then: expect NullPointerException
        assertThrows(NullPointerException.class, configurator::getInterpretationContext, "If saxEventInterpreter is null, a NullPointerException should be thrown");
    }

    /* --------------------------------------------------------------
     *  Test group: getInterpretationContext_InterpreterThrows
     * -------------------------------------------------------------- */
    @Test
    void getInterpretationContext_propagatesInterpreterUncheckedException() {
        // Arrange: interpreter throws IllegalStateException
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(new IllegalStateException("Interpreter failure"));
        // When / Then: the same exception should propagate unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, configurator::getInterpretationContext, "Exceptions from the interpreter must be propagated without alteration");
        assertEquals("Interpreter failure", thrown.getMessage());
    }
}
