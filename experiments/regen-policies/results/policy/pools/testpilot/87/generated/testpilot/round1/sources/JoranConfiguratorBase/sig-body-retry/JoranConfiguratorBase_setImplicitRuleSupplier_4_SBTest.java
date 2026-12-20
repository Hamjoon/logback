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
     * Minimal concrete subclass of {@link JoranConfiguratorBase}. No overrides are required
     * because {@link JoranConfiguratorBase} already provides default (non‑abstract) implementations
     * for its protected methods. This subclass simply exists so that we can instantiate the
     * abstract base class and invoke the protected {@code setImplicitRuleSupplier} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // No additional implementation needed.
    }

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange: create a mock interpreter and a captor for the supplier argument
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        ArgumentCaptor<Supplier<?>> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);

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
