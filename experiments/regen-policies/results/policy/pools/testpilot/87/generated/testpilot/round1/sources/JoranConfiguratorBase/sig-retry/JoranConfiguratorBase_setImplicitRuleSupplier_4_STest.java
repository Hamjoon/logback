package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code setImplicitRuleSupplier} method of {@link JoranConfiguratorBase}.
 */
public class JoranConfiguratorBase_setImplicitRuleSupplier_4_STest {

    /**
     * Minimal concrete subclass of the abstract {@link JoranConfiguratorBase}.
     */
    private static class MinimalConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) throws Exception {
            // No‑op for this test.
        }

        @Override
        protected void addImplicitRules(RuleStore ruleStore) throws Exception {
            // No‑op for this test.
        }
    }

    /**
     * Test implementation of {@link SaxEventInterpreter} that captures the
     * {@link Supplier} passed to {@code setImplicitRuleSupplier}.
     */
    private static class CapturingInterpreter extends SaxEventInterpreter {
        private Supplier<ImplicitModelAction> capturedSupplier;

        @Override
        public void setImplicitRuleSupplier(Supplier<ImplicitModelAction> supplier) {
            this.capturedSupplier = supplier;
        }

        Supplier<ImplicitModelAction> getCapturedSupplier() {
            return capturedSupplier;
        }
    }

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange: create configurator and interpreter instances.
        JoranConfiguratorBase configurator = new MinimalConfigurator();
        CapturingInterpreter interpreter = new CapturingInterpreter();

        // Act: invoke the method under test.
        configurator.setImplicitRuleSupplier(interpreter);

        // Assert: the interpreter received a non‑null supplier.
        Supplier<ImplicitModelAction> supplier = interpreter.getCapturedSupplier();
        assertNotNull("Implicit rule supplier should not be null", supplier);

        // The supplier should produce an ImplicitModelAction instance.
        Object suppliedRule = supplier.get();
        assertThat("Supplier should provide an ImplicitModelAction",
                suppliedRule, instanceOf(ImplicitModelAction.class));
    }
}
