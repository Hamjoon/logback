package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import java.util.function.Supplier;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code setImplicitRuleSupplier} method of {@link JoranConfiguratorBase}.
 * The test verifies that the supplied {@link SaxEventInterpreter} receives a supplier that
 * creates {@link ImplicitModelAction} instances.
 */
public class JoranConfiguratorBase_setImplicitRuleSupplier_4_SBTest {

    /**
     * Concrete subclass exposing the protected method for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // Abstract methods from JoranConfiguratorBase are no‑ops for this test.
        @Override
        protected void addInstanceRules(RuleStore ruleStore) { /* no‑op */ }

        @Override
        protected void addImplicitRules(RuleStore ruleStore) { /* no‑op */ }

        // Public wrapper to invoke the protected method.
        void invokeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            setImplicitRuleSupplier(interpreter);
        }
    }

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange: create the configurator and a mock interpreter.
        TestConfigurator configurator = new TestConfigurator();
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);

        // Act: call the method under test.
        configurator.invokeSetImplicitRuleSupplier(interpreter);

        // Assert: verify that the interpreter received a supplier.
        ArgumentCaptor<Supplier<?>> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);
        verify(interpreter, times(1)).setImplicitActionSupplier(supplierCaptor.capture());

        Supplier<?> capturedSupplier = supplierCaptor.getValue();
        assertNotNull("Supplier should not be null", capturedSupplier);

        // The supplier should create an ImplicitModelAction instance.
        Object action = capturedSupplier.get();
        assertTrue("Supplier must produce an ImplicitModelAction",
                action instanceof ImplicitModelAction);
    }
}
