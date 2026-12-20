package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.DefinePropertyAction;
import ch.qos.logback.core.joran.action.EventEvaluatorAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.ParamAction;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_STest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that provides a no‑op
     * implementation of the abstract {@code addInstanceRules} method.  This allows us
     * to instantiate the configurator and invoke the protected {@code addElementSelectorAndActionAssociations}
     * method via reflection.
     */
    private static class MinimalConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // No instance‑specific rules needed for this test.
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() throws Exception {
        // Arrange: create a configurator and an empty RuleStore.
        MinimalConfigurator configurator = new MinimalConfigurator();
        RuleStore ruleStore = new RuleStore();

        // Act: invoke the protected method using reflection.
        java.lang.reflect.Method method = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        method.setAccessible(true);
        method.invoke(configurator, ruleStore);

        // Assert: a representative set of selectors must be present and bound to the expected action types.

        // 1. Core configuration actions
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/property")) instanceof PropertyAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/define")) instanceof DefinePropertyAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/timestamp")) instanceof TimestampAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/shutdownHook")) instanceof ShutdownHookAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/import")) instanceof ImportAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/appender")) instanceof AppenderAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/appender-ref")) instanceof AppenderRefAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/newRule")) instanceof NewRuleAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/param")) instanceof ParamAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/statusListener")) instanceof StatusListenerAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/evaluator")) instanceof EventEvaluatorAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/sequenceNumberGenerator")) instanceof SequenceNumberGeneratorAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/serializeModel")) instanceof SerializeModelAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/sift")) instanceof SiftAction);
        assertTrue(ruleStore.getAction(new ElementSelector("configuration/conversionRule")) instanceof ConversionRuleAction);

        // 2. Conditional actions (these are top‑level, not under "configuration")
        assertTrue(ruleStore.getAction(new ElementSelector("if")) instanceof IfAction);
        assertTrue(ruleStore.getAction(new ElementSelector("then")) instanceof ThenAction);
        assertTrue(ruleStore.getAction(new ElementSelector("else")) instanceof ElseAction);
    }
}
