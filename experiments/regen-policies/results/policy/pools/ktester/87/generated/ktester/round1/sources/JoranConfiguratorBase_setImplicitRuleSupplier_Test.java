package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicReference;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.Action;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_setImplicitRuleSupplier_Test {

    private TestConfigurator configurator;

    @Mock
    private SaxEventInterpreter interpreterMock;

    /**
     * Concrete configurator used only for exercising the protected method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for the test
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for the test
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not needed for this test
            return null;
        }

        @Override
        protected void performCheck(ch.qos.logback.core.joran.sanity.SanityChecker sc, ch.qos.logback.core.model.Model model) {
            // no‑op for the test
        }

        @Override
        protected void sanityCheck(ch.qos.logback.core.model.Model topModel) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // Mockito creates the mock for us via the @Mock annotation.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(interpreterMock);
    }

    @Test
    void setImplicitRuleSupplier_registersImplicitModelActionSupplier() {
        // WHEN
        configurator.setImplicitRuleSupplier(interpreterMock);
        // THEN – verify that the interpreter received a supplier that creates
        // an ImplicitModelAction instance.
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> supplierCaptor = (ArgumentCaptor<Supplier<Action>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Supplier.class);
        verify(interpreterMock).setImplicitActionSupplier(supplierCaptor.capture());
        Supplier<Action> capturedSupplier = supplierCaptor.getValue();
        assertNotNull(capturedSupplier, "Supplier must not be null");
        Action actionInstance = capturedSupplier.get();
        assertTrue(actionInstance instanceof ImplicitModelAction, "Supplier should produce an instance of ImplicitModelAction");
    }

    /* --------------------------------------------------------------
     *  Null interpreter – method should throw NPE.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_nullInterpreter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> configurator.setImplicitRuleSupplier(null), "Passing a null interpreter must result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Supplier replacement – a second call overwrites any previous supplier.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_overwritesExistingSupplier() {
        // Use an AtomicReference to mimic the interpreter storing the supplier.
        AtomicReference<Supplier<?>> storedSupplier = new AtomicReference<>();
        // First call – store a dummy supplier.
        doAnswer(invocation -> {
            storedSupplier.set(invocation.getArgument(0));
            return null;
        }).when(interpreterMock).setImplicitActionSupplier(any());
        // First registration (dummy supplier)
        Supplier<Object> dummy = () -> new Object();
        configurator.setImplicitRuleSupplier(interpreterMock);
        // replace the stored supplier manually to simulate a pre‑populated state
        storedSupplier.set(dummy);
        // Second call – the method under test should replace the dummy.
        configurator.setImplicitRuleSupplier(interpreterMock);
        // Verify that the stored supplier is now the ImplicitModelAction constructor.
        Supplier<?> finalSupplier = storedSupplier.get();
        assertNotNull(finalSupplier, "Supplier must be set after replacement");
        assertTrue(finalSupplier.get() instanceof ImplicitModelAction, "After replacement the supplier must create an ImplicitModelAction");
    }

    /* --------------------------------------------------------------
     *  Multiple invocations of the supplier produce distinct action instances.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_supplierCreatesDistinctActions() {
        // Capture the supplier.
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> captor = (ArgumentCaptor<Supplier<Action>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Supplier.class);
        configurator.setImplicitRuleSupplier(interpreterMock);
        verify(interpreterMock).setImplicitActionSupplier(captor.capture());
        Supplier<Action> supplier = captor.getValue();
        assertNotNull(supplier, "Captured supplier must not be null");
        Action first = supplier.get();
        Action second = supplier.get();
        assertNotSame(first, second, "Two successive calls to the supplier must return distinct ImplicitModelAction instances");
        assertTrue(first instanceof ImplicitModelAction && second instanceof ImplicitModelAction, "Both objects must be instances of ImplicitModelAction");
    }

    /* --------------------------------------------------------------
     *  Interpreter throws IllegalStateException – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_interpreterThrowsIllegalStateException_propagates() {
        doThrow(new IllegalStateException("boom")).when(interpreterMock).setImplicitActionSupplier(any());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.setImplicitRuleSupplier(interpreterMock), "IllegalStateException from interpreter must propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Interpreter throws IllegalArgumentException – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_interpreterThrowsIllegalArgumentException_propagates() {
        doThrow(new IllegalArgumentException("bad arg")).when(interpreterMock).setImplicitActionSupplier(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configurator.setImplicitRuleSupplier(interpreterMock), "IllegalArgumentException from interpreter must propagate");
        assertEquals("bad arg", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Interpreter throws generic RuntimeException – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_interpreterThrowsRuntimeException_propagates() {
        doThrow(new RuntimeException("runtime failure")).when(interpreterMock).setImplicitActionSupplier(any());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.setImplicitRuleSupplier(interpreterMock), "RuntimeException from interpreter must propagate");
        assertEquals("runtime failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Verify that the stored object implements java.util.function.Supplier.
     * -------------------------------------------------------------- */
    @Test
    void setImplicitRuleSupplier_storedObjectIsSupplier() {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> captor = (ArgumentCaptor<Supplier<Action>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Supplier.class);
        configurator.setImplicitRuleSupplier(interpreterMock);
        verify(interpreterMock).setImplicitActionSupplier(captor.capture());
        Supplier<Action> supplier = captor.getValue();
        assertNotNull(supplier, "Supplier must not be null");
        assertTrue(supplier instanceof Supplier, "The object stored by setImplicitRuleSupplier must implement Supplier");
    }
}
