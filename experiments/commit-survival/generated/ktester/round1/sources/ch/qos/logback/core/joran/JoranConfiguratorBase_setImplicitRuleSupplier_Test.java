package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.ArgumentMatchers.any;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.Action;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_setImplicitRuleSupplier_Test {

    private TestConfigurator configurator;

    /**
     * A tiny concrete subclass that lets us instantiate the abstract base class.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for this test
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for this test
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for this test
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not needed for this test – return a dummy value
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
    }

    @AfterEach
    void teardownAfterEach() {
        configurator = null;
    }

    @Test
    void setImplicitRuleSupplier_assignsCorrectSupplier() {
        // Arrange: create a mock interpreter
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        // Act: invoke the method under test
        configurator.setImplicitRuleSupplier(interpreter);
        // Assert: verify that setImplicitActionSupplier was called with a Supplier that
        // creates an ImplicitModelAction instance.
        verify(interpreter).setImplicitActionSupplier(argThat((Supplier<Action> supplier) -> {
            // The supplier should not be null
            assertNotNull(supplier, "Supplier argument is null");
            // The supplier must produce an ImplicitModelAction when invoked
            Object produced = supplier.get();
            assertTrue(produced instanceof ImplicitModelAction, "Supplier did not produce an ImplicitModelAction");
            // argument matches
            return true;
        }));
    }

    @Test
    void setImplicitRuleSupplier_nullInterpreter_throwsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> configurator.setImplicitRuleSupplier(null), "Expected NullPointerException when interpreter is null");
    }

    @Test
    void setImplicitRuleSupplier_interpreterThrowsRuntimeException_propagates() {
        // Arrange
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        RuntimeException failure = new RuntimeException("setter failure");
        doThrow(failure).when(interpreter).setImplicitActionSupplier(any());
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.setImplicitRuleSupplier(interpreter), "Exception should propagate unchanged");
        assertSame(failure, thrown, "Propagated exception should be the original one");
        assertEquals("setter failure", thrown.getMessage());
    }

    @Test
    void setImplicitRuleSupplier_interpreterThrowsIllegalArgumentException_propagates() {
        // Arrange
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        IllegalArgumentException iae = new IllegalArgumentException("invalid supplier");
        doThrow(iae).when(interpreter).setImplicitActionSupplier(any());
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurator.setImplicitRuleSupplier(interpreter), "IllegalArgumentException should propagate unchanged");
        assertSame(iae, thrown);
        assertEquals("invalid supplier", thrown.getMessage());
    }

    @Test
    void setImplicitRuleSupplier_replacesExistingSupplier() {
        // Arrange – a dummy supplier that returns a String
        Supplier<String> dummySupplier = () -> "dummy";
        AtomicReference<Supplier<?>> storedSupplier = new AtomicReference<>(dummySupplier);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        // Capture the supplier passed to setImplicitActionSupplier and store it
        doAnswer(invocation -> {
            Supplier<?> supplied = invocation.getArgument(0);
            storedSupplier.set(supplied);
            return null;
        }).when(interpreter).setImplicitActionSupplier(any());
        // Pre‑condition check: interpreter currently returns the dummy supplier
        assertSame(dummySupplier, storedSupplier.get(), "Pre‑condition: dummy supplier should be present");
        // Act
        configurator.setImplicitRuleSupplier(interpreter);
        // Assert – the stored supplier is now one that creates ImplicitModelAction
        Supplier<?> newSupplier = storedSupplier.get();
        assertNotNull(newSupplier, "Supplier should not be null after replacement");
        assertNotSame(dummySupplier, newSupplier, "Supplier should have been replaced");
        Object produced = newSupplier.get();
        assertTrue(produced instanceof ImplicitModelAction, "Replaced supplier must produce an ImplicitModelAction");
    }
}