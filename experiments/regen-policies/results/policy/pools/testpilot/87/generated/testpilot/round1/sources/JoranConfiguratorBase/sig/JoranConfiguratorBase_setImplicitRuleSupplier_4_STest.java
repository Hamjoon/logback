package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code setImplicitRuleSupplier} method of {@link JoranConfiguratorBase}.
 */
public class JoranConfiguratorBase_setImplicitRuleSupplier_4_STest {

    @Test
    public void testSetImplicitRuleSupplier() {
        // Create a minimal concrete subclass of the abstract JoranConfiguratorBase.
        JoranConfiguratorBase configurator = new JoranConfiguratorBase() {
            @Override
            protected void addInstanceRules(RuleStore ruleStore) {
                // No‑op for this test.
            }

            @Override
            protected void addImplicitRules(RuleStore ruleStore) {
                // No‑op for this test.
            }
        };

        // Mock the interpreter that will receive the implicit rule supplier.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        // Invoke the method under test.
        configurator.setImplicitRuleSupplier(interpreter);

        // Verify that the interpreter's setter was called exactly once with a non‑null supplier.
        ArgumentCaptor<Supplier> captor = ArgumentCaptor.forClass(Supplier.class);
        Mockito.verify(interpreter, Mockito.times(1)).setImplicitRuleSupplier(captor.capture());

        Supplier<?> supplier = captor.getValue();
        assertNotNull("Implicit rule supplier should not be null", supplier);

        // The supplier should produce an ImplicitModelAction instance.
        Object suppliedRule = supplier.get();
        assertThat("Supplier should provide an ImplicitModelAction", suppliedRule, instanceOf(ImplicitModelAction.class));
    }
}
