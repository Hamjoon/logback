package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_setImplicitRuleSupplier_4_STest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} so that we can
     * invoke the protected {@code setImplicitRuleSupplier} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no‑op for this test
        }

        @Override
        protected void addModelHandlerRules(RuleStore ruleStore) {
            // no‑op for this test
        }
    }

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange: create the configurator and a mock interpreter
        TestConfigurator configurator = new TestConfigurator();
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        // Act: invoke the protected method via the concrete subclass
        configurator.setImplicitRuleSupplier(interpreter);

        // Assert: verify that the interpreter received a non‑null supplier
        ArgumentCaptor<Supplier> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);
        Mockito.verify(interpreter, Mockito.times(1))
               .setImplicitRuleSupplier(supplierCaptor.capture());

        Supplier<?> supplier = supplierCaptor.getValue();
        assertNotNull("Implicit rule supplier should not be null", supplier);

        // The supplier is expected to produce an ImplicitModelAction instance
        Object supplied = supplier.get();
        assertTrue("Supplier should produce an ImplicitModelAction",
                supplied instanceof ImplicitModelAction);
    }
}
