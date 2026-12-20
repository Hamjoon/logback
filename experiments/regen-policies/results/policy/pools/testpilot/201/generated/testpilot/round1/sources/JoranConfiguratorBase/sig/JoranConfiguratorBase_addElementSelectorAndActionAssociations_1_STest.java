package ch.qos.logback.core.joran;

import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.action.DefinePropertyAction;
import ch.qos.logback.core.joran.action.EventEvaluatorAction;
import ch.qos.logback.core.joran.action.IfAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.action.ParamAction;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.ThenAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.joran.action.ElseAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;
import static org.junit.Assert.*;

public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_STest {

    @Test
    public void testAddElementSelectorAndActionAssociations() throws Exception {
        // Arrange – a mock RuleStore to capture the registrations
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);

        // Use a concrete JoranConfigurator (subclass of JoranConfiguratorBase)
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(new ContextBase());

        // Use reflection to invoke the protected method
        Method method = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        method.setAccessible(true);
        method.invoke(configurator, mockRuleStore);

        // Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Object> actionCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockRuleStore, Mockito.atLeastOnce())
                .addRule(selectorCaptor.capture(), actionCaptor.capture());

        // Build a map selectorPath -> actionClass for easy assertions
        Map<String, Class<?>> selectorToAction = new HashMap<>();
        List<ElementSelector> selectors = selectorCaptor.getAllValues();
        List<Object> actions = actionCaptor.getAllValues();
        for (int i = 0; i < selectors.size(); i++) {
            selectorToAction.put(selectors.get(i).getPath(), actions.get(i).getClass());
        }

        // Verify a representative subset of the expected registrations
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
