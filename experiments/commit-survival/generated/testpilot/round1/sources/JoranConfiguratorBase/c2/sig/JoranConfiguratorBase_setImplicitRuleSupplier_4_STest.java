package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_setImplicitRuleSupplier_4_STest {

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange – a concrete configurator and a mocked interpreter
        TestConfigurator configurator = new TestConfigurator();
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        ArgumentCaptor<Supplier> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);

        // Act – invoke the protected method via the public wrapper
        configurator.exposeSetImplicitRuleSupplier(interpreter);

        // Assert – the interpreter received a non‑null supplier
        Mockito.verify(interpreter).setImplicitRuleSupplier(supplierCaptor.capture());
        Supplier<?> supplier = supplierCaptor.getValue();
        assertNotNull("Implicit rule supplier must not be null", supplier);

        // The supplier must produce an ImplicitModelAction linked to this configurator
        Object action = supplier.get();
        assertNotNull("Action supplied by the supplier must not be null", action);
        assertTrue("Supplied action must be an ImplicitModelAction",
                action instanceof ImplicitModelAction);

        ImplicitModelAction implicitAction = (ImplicitModelAction) action;

        // Verify that the action holds a reference to the configurator that created it
        try {
            java.lang.reflect.Field cfgField = ImplicitModelAction.class
                    .getDeclaredField("configurator");
            cfgField.setAccessible(true);
            Object cfgInsideAction = cfgField.get(implicitAction);
            assertSame("Configurator inside ImplicitModelAction must be the same instance",
                    configurator, cfgInsideAction);
        } catch (Exception e) {
            fail("Reflection on ImplicitModelAction failed: " + e);
        }
    }

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that exposes the
     * protected {@code setImplicitRuleSupplier} method for testing and provides
     * no‑op implementations of the abstract members.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        /** Expose the protected method for the test. */
        public void exposeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            super.setImplicitRuleSupplier(interpreter);
        }

        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no‑op for test
        }

        @Override
        protected void addModelHandlerRules(RuleStore ruleStore) {
            // no‑op for test
        }

        @Override
        protected void addImplicitRules(RuleStore ruleStore) {
            // no‑op for test
        }

        // The following methods are not abstract in the current Logback version,
        // but they are overridden here to keep the subclass completely self‑contained.
        @Override
        public ContextAware getContextAware() {
            return null;
        }

        @Override
        public void addSanityChecker(SanityChecker sanityChecker) {
            // no‑op for test
        }

        @Override
        public void addSanityChecker(AppenderWithinAppenderSanityChecker checker) {
            // no‑op for test
        }
    }
}
