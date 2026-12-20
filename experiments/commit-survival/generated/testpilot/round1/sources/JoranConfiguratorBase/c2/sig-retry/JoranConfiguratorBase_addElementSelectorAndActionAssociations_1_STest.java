package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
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
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code addElementSelectorAndActionAssociations}
 * method of {@link JoranConfiguratorBase}.
 *
 * The test creates a concrete subclass that exposes the method,
 * invokes it on a fresh {@link RuleStore} and then verifies that
 * a representative set of element selectors have been associated
 * with the expected {@link Action} implementations.
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_STest {

    /**
     * Minimal concrete subclass that makes the protected method
     * publicly accessible.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        /** Expose the protected method for testing. */
        public void invokeAddElementSelectorAndActionAssociations(RuleStore rs) {
            addElementSelectorAndActionAssociations(rs);
        }
    }

    /**
     * Very small {@link RuleStore} implementation that simply records
     * the selector → action mappings in a {@link HashMap}.
     */
    private static class SimpleRuleStore implements RuleStore {

        private final Map<ElementSelector, Action> ruleMap = new HashMap<>();

        @Override
        public void addRule(ElementSelector selector, Action action) {
            ruleMap.put(selector, action);
        }

        @Override
        public void addImplicitRule(ElementSelector selector, Action action) {
            ruleMap.put(selector, action);
        }

        @Override
        public void addInstanceRule(ElementSelector selector, Action action) {
            ruleMap.put(selector, action);
        }

        @Override
        public Map<ElementSelector, Action> getRuleMap() {
            return ruleMap;
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() {
        // Arrange: a fresh RuleStore and the test configurator.
        RuleStore ruleStore = new SimpleRuleStore();
        TestConfigurator configurator = new TestConfigurator();

        // Act: populate the RuleStore with the default element‑selector/action pairs.
        configurator.invokeAddElementSelectorAndActionAssociations(ruleStore);

        // Retrieve the internal map for verification.
        Map<ElementSelector, Action> ruleMap = ruleStore.getRuleMap();

        // Basic sanity check – at least a few rules must have been added.
        assertTrue("RuleStore should contain rules after invocation", ruleMap.size() > 0);

        // Helper to assert a selector/action pair.
        // The selector string must match exactly what Logback registers.
        assertSelectorAction(ruleMap, "configuration/property", PropertyAction.class);
        assertSelectorAction(ruleMap, "configuration/include", ImportAction.class);
        assertSelectorAction(ruleMap, "configuration/timestamp", TimestampAction.class);
        assertSelectorAction(ruleMap, "configuration/shutdownHook", ShutdownHookAction.class);
        assertSelectorAction(ruleMap, "configuration/sequenceNumberGenerator", SequenceNumberGeneratorAction.class);
        assertSelectorAction(ruleMap, "configuration/define", DefinePropertyAction.class);
        assertSelectorAction(ruleMap, "configuration/eventEvaluator", EventEvaluatorAction.class);
        assertSelectorAction(ruleMap, "configuration/statusListener", StatusListenerAction.class);
        assertSelectorAction(ruleMap, "configuration/appender", AppenderAction.class);
        assertSelectorAction(ruleMap, "configuration/appender-ref", AppenderRefAction.class);
        assertSelectorAction(ruleMap, "configuration/newRule", NewRuleAction.class);
        assertSelectorAction(ruleMap, "configuration/param", ParamAction.class);
        assertSelectorAction(ruleMap, "configuration/sift", SiftAction.class);
        assertSelectorAction(ruleMap, "configuration/if", IfAction.class);
        assertSelectorAction(ruleMap, "configuration/if/then", ThenAction.class);
        assertSelectorAction(ruleMap, "configuration/if/else", ElseAction.class);
        assertSelectorAction(ruleMap, "configuration/convertRule", ConversionRuleAction.class);
        assertSelectorAction(ruleMap, "configuration/serializeModel", SerializeModelAction.class);
    }

    /**
     * Utility that checks whether the given selector is present in the map
     * and whether the associated {@link Action} is an instance of the expected class.
     */
    private void assertSelectorAction(Map<ElementSelector, Action> ruleMap,
                                      String selectorPattern,
                                      Class<? extends Action> expectedActionClass) {
        ElementSelector selector = new ElementSelector(selectorPattern);
        assertThat("RuleStore should contain selector: " + selectorPattern,
                ruleMap.keySet(), Matchers.hasItem(selector));

        Action action = ruleMap.get(selector);
        assertThat("Action for selector '" + selectorPattern + "' should be of type " + expectedActionClass.getSimpleName(),
                action, Matchers.instanceOf(expectedActionClass));
    }
}
