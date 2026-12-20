package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code setImplicitRuleSupplier} method of {@link JoranConfiguratorBase}.
 */
public class JoranConfiguratorBase_setImplicitRuleSupplier_4_SBTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that provides empty
     * implementations for the abstract methods. This allows us to invoke the protected
     * {@code setImplicitRuleSupplier} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void addImplicitRules(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void addModelHandler(RuleStore rs) {
            // no‑op for test
        }
    }

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange: create a mock interpreter and a captor for the supplier argument
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        ArgumentCaptor<Supplier> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);

        // Act: invoke the protected method via the concrete subclass
        new TestConfigurator().setImplicitRuleSupplier(interpreter);

        // Assert: verify that setImplicitActionSupplier was called exactly once
        Mockito.verify(interpreter, Mockito.times(1))
               .setImplicitActionSupplier(supplierCaptor.capture());

        // Retrieve the captured supplier and ensure it creates an ImplicitModelAction
        Supplier<?> capturedSupplier = supplierCaptor.getValue();
        assertNotNull("Supplier should not be null", capturedSupplier);
        Object actionInstance = capturedSupplier.get();
        assertThat("Supplier must produce an ImplicitModelAction",
                actionInstance, instanceOf(ImplicitModelAction.class));
    }
}
