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
import java.lang.reflect.Field;
import ch.qos.logback.core.model.processor.DefaultProcessor;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_getInterpretationContext_Test {

    private TestConfigurator configurator;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private SaxEventInterpretationContext mockContext;

    /* -------------------------------------------------------------
     *  Helper concrete configurator used only for testing.
     * ------------------------------------------------------------- */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op
        }

        /**
         * The test suite uses this method to inject a mocked
         * {@link SaxEventInterpreter}.  The superclass stores the
         * interpreter in the protected field {@code saxEventInterpreter},
         * so we simply assign it here.
         *
         * @param interpreter the mock interpreter to be used by the configurator
         */
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // Direct access is possible because we are in the same package and the
            // field is protected in {@link GenericXMLConfigurator}.
            this.saxEventInterpreter = interpreter;
        }
    }

    /**
     * Custom unchecked exception used in one of the test cases.
     */
    private static class CustomRuntimeException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    /**
     * Subclass of {@link SaxEventInterpretationContext} for the “subclass” test.
     */
    private static class MyInterpretationContext extends SaxEventInterpretationContext {

        // The superclass constructor expects a Context and a SaxEventInterpreter.
        // For the purpose of this test we can pass null values.
        MyInterpretationContext() {
            super(null, null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete configurator and inject the mocked interpreter.
        configurator = new TestConfigurator();
        // Stub the interpreter to return the mocked context.
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockContext);
        // Inject the mock via the helper setter we added.
        configurator.setImplicitRuleSupplier(mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockInterpreter, mockContext);
    }

    @Test
    void getInterpretationContext_returnsContextFromInterpreter() {
        // WHEN
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        // THEN
        assertNotNull(result, "The returned context should not be null");
        assertSame(mockContext, result, "The returned context must be the one supplied by the interpreter");
        // Verify that the configurator indeed delegated the call.
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }

    @Test
    void getInterpretationContext_isIdempotent() {
        // WHEN
        SaxEventInterpretationContext first = configurator.getInterpretationContext();
        SaxEventInterpretationContext second = configurator.getInterpretationContext();
        // THEN
        assertSame(first, second, "Multiple invocations should return the same instance");
        verify(mockInterpreter, times(2)).getSaxEventInterpretationContext();
    }

    /* -------------------------------------------------------------
     *  2. Null interpretation context returned by interpreter
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_propagatesNullWhenInterpreterReturnsNull() {
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(null);
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        assertNull(result, "When the interpreter returns null, the configurator should propagate null");
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }

    /* -------------------------------------------------------------
     *  3. Interpreter itself is null → NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_throwsNPEWhenInterpreterNotInitialized() throws Exception {
        // Remove the interpreter via reflection (the field is defined in GenericXMLConfigurator)
        Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        f.setAccessible(true);
        f.set(configurator, null);
        assertThrows(NullPointerException.class, configurator::getInterpretationContext, "Calling getInterpretationContext() with a null interpreter should throw NPE");
    }

    /* -------------------------------------------------------------
     *  4. Exception propagation – RuntimeException
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_propagatesRuntimeException() {
        RuntimeException ex = new RuntimeException("boom");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        RuntimeException thrown = assertThrows(RuntimeException.class, configurator::getInterpretationContext, "The RuntimeException should propagate unchanged");
        assertSame(ex, thrown);
    }

    /* -------------------------------------------------------------
     *  5. Exception propagation – IllegalStateException (specific unchecked)
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_propagatesIllegalStateException() {
        IllegalStateException ex = new IllegalStateException("illegal state");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown);
    }

    /* -------------------------------------------------------------
     *  6. Exception propagation – AssertionError (an Error, not an Exception)
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_propagatesAssertionError() {
        AssertionError err = new AssertionError("assertion failed");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(err);
        AssertionError thrown = assertThrows(AssertionError.class, configurator::getInterpretationContext);
        assertSame(err, thrown);
    }

    /* -------------------------------------------------------------
     *  7. Exception propagation – custom unchecked exception
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_propagatesCustomRuntimeException() {
        CustomRuntimeException ex = new CustomRuntimeException("custom");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        CustomRuntimeException thrown = assertThrows(CustomRuntimeException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown);
    }

    /* -------------------------------------------------------------
     *  9. Interpreter re‑assignment – new interpreter yields new context
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_reflectsInterpreterReassignment() throws Exception {
        // First call with the original interpreter (returns mockContext)
        assertSame(mockContext, configurator.getInterpretationContext());
        // Prepare a second interpreter returning a different context instance
        SaxEventInterpreter secondInterpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext secondContext = mock(SaxEventInterpretationContext.class);
        when(secondInterpreter.getSaxEventInterpretationContext()).thenReturn(secondContext);
        // Re‑assign the internal interpreter via the protected setter we added
        configurator.setImplicitRuleSupplier(secondInterpreter);
        // Subsequent call must return the new context
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        assertSame(secondContext, result, "After re‑assignment the returned context must come from the new interpreter");
    }

    /* -------------------------------------------------------------
     * 10. Interpreter returns a subclass of SaxEventInterpretationContext
     * ------------------------------------------------------------- */
    @Test
    void getInterpretationContext_returnsSubclassInstanceUnchanged() {
        MyInterpretationContext subclassInstance = new MyInterpretationContext();
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(subclassInstance);
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        assertNotNull(result);
        assertSame(subclassInstance, result, "The subclass instance should be returned unchanged");
        assertTrue(result instanceof MyInterpretationContext, "Runtime type must be preserved (should be MyInterpretationContext)");
    }
}
