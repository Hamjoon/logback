package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.action.DefinePropertyAction;
import ch.qos.logback.core.joran.action.EventEvaluatorAction;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.ParamAction;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.action.conditional.ElseAction;
import ch.qos.logback.core.joran.action.conditional.IfAction;
import ch.qos.logback.core.joran.action.conditional.ThenAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.RuleStoreBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

/**
 * Fixed version of the original test.  The fixes are:
 *
 * <ul>
 *   <li>Use a concrete subclass of {@link JoranConfiguratorBase} that does not depend on the
 *       {@code ch.qos.logback.classic} module.</li>
 *   <li>Import the conditional actions from their correct package
 *       {@code ch.qos.logback.core.joran.action.conditional}.</li>
 *   <li>Replace the mock of {@link RuleStore} with a real {@link RuleStoreBase} and capture the
 *       registrations via an {@code Answer} that stores the selector path together with the
 *       concrete {@code Action} class.</li>
 *   <li>Adapt to the new {@code RuleStore.addRule} signatures (String class name or
 *       {@code Supplier<Action>}).</li>
 *   <li>Use {@code selector.toString()} instead of the removed {@code getPath()} method.</li>
 * </ul>
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_STest {

    /** Minimal concrete configurator – we only need the protected method under test. */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No instance‑specific rules needed for this test.
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a RuleStore that records every registration
        // --------------------------------------------------------------------
        RuleStoreBase ruleStore = new RuleStoreBase();

        // Map that will hold selector‑path → concrete Action class
        Map<String, Class<?>> selectorToAction = new HashMap<>();

        // Capture registrations that use a String class name
        Mockito.doAnswer(invocation -> {
            ElementSelector selector = invocation.getArgument(0);
            String className = invocation.getArgument(1);
            selectorToAction.put(selector.toString(), Class.forName(className));
            return null;
        }).when(ruleStore).addRule(Mockito.any(ElementSelector.class), Mockito.anyString());

        // Capture registrations that use a Supplier<Action>
        Mockito.doAnswer(invocation -> {
            ElementSelector selector = invocation.getArgument(0);
            @SuppressWarnings("unchecked")
            Supplier<Action> supplier = (Supplier<Action>) invocation.getArgument(1);
            selectorToAction.put(selector.toString(), supplier.get().getClass());
            return null;
        }).when(ruleStore).addRule(Mockito.any(ElementSelector.class), Mockito.<Supplier<Action>>any());

        // --------------------------------------------------------------------
        // Act – invoke the protected method via reflection
        // --------------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(new ContextBase());

        Method method = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        method.setAccessible(true);
        method.invoke(configurator, ruleStore);

        // --------------------------------------------------------------------
        // Assert – a representative subset of the expected registrations
        // --------------------------------------------------------------------
        assertThat(selectorToAction, hasEntry("configuration/property", PropertyAction.class));
        assertThat(selectorToAction, hasEntry("configuration/import", ImportAction.class));
        assertThat(selectorToAction, hasEntry("configuration/timestamp", TimestampAction.class));
        assertThat(selectorToAction, hasEntry("configuration/shutdownHook", ShutdownHookAction.class));
        assertThat(selectorToAction, hasEntry("configuration/sequenceNumberGenerator", SequenceNumberGeneratorAction.class));
        assertThat(selectorToAction, hasEntry("configuration/serializeModel", SerializeModelAction.class));
        assertThat(selectorToAction, hasEntry("configuration/defineProperty", DefinePropertyAction.class));
        assertThat(selectorToAction, hasEntry("configuration/eventEvaluator", EventEvaluatorAction.class));
        assertThat(selectorToAction, hasEntry("configuration/contextProperty", ContextPropertyAction.class));
        assertThat(selectorToAction, hasEntry("configuration/conversionRule", ConversionRuleAction.class));
        assertThat(selectorToAction, hasEntry("configuration/statusListener", StatusListenerAction.class));
        assertThat(selectorToAction, hasEntry("configuration/appender", AppenderAction.class));
        assertThat(selectorToAction, hasEntry("configuration/appender-ref", AppenderRefAction.class));
        assertThat(selectorToAction, hasEntry("configuration/newRule", NewRuleAction.class));
        assertThat(selectorToAction, hasEntry("configuration/param", ParamAction.class));
        assertThat(selectorToAction, hasEntry("configuration/sift", SiftAction.class));
        assertThat(selectorToAction, hasEntry("configuration/if", IfAction.class));
        assertThat(selectorToAction, hasEntry("configuration/then", ThenAction.class));
        assertThat(selectorToAction, hasEntry("configuration/else", ElseAction.class));
    }
}
