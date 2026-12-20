package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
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
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class JoranConfiguratorBase_buildModelInterpretationContext_5_STest {

    /**
     * Minimal concrete subclass that only exposes the protected
     * {@code buildModelInterpretationContext()} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        /** expose the protected method for the test */
        void publicBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a configurator and give it a mock Context
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(mockContext);          // ContextAware method

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        configurator.publicBuildModelInterpretationContext();

        // -----------------------------------------------------------------
        // Retrieve the internal SaxEventInterpretationContext via reflection
        // -----------------------------------------------------------------
        Field icField = JoranConfiguratorBase.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        SaxEventInterpretationContext ic = (SaxEventInterpretationContext) icField.get(configurator);
        assertNotNull("interpretationContext must have been created", ic);

        // -----------------------------------------------------------------
        // Obtain the RuleStore – try the public getter first, otherwise use reflection
        // -----------------------------------------------------------------
        RuleStore ruleStore;
        try {
            Method getter = SaxEventInterpretationContext.class.getMethod("getRuleStore");
            ruleStore = (RuleStore) getter.invoke(ic);
        } catch (NoSuchMethodException e) {
            // fallback: private field named "ruleStore"
            Field rsField = SaxEventInterpretationContext.class.getDeclaredField("ruleStore");
            rsField.setAccessible(true);
            ruleStore = (RuleStore) rsField.get(ic);
        }
        assertNotNull("RuleStore must be present", ruleStore);

        // -----------------------------------------------------------------
        // Obtain the map of ElementSelector → Action – again try a public method first
        // -----------------------------------------------------------------
        Map<ElementSelector, Action> actionMap;
        try {
            Method getter = ruleStore.getClass().getMethod("getActionMap");
            //noinspection unchecked
            actionMap = (Map<ElementSelector, Action>) getter.invoke(ruleStore);
        } catch (NoSuchMethodException e) {
            // fallback: private field named "actionMap"
            Field amField = ruleStore.getClass().getDeclaredField("actionMap");
            amField.setAccessible(true);
            //noinspection unchecked
            actionMap = (Map<ElementSelector, Action>) amField.get(ruleStore);
        }
        assertNotNull("Action map must not be null", actionMap);
        assertFalse("Action map must contain entries", actionMap.isEmpty());

        // -----------------------------------------------------------------
        // Verify that a representative set of actions have been registered.
        // -----------------------------------------------------------------
        // 1. Core property handling
        assertThat(actionMap,
                hasEntry(equalTo(new ElementSelector("configuration/property")), instanceOf(PropertyAction.class)));

        // 2. Conditional actions
        assertThat(actionMap,
                hasEntry(equalTo(new ElementSelector("configuration/if")), instanceOf(IfAction.class)));
        assertThat(actionMap,
                hasEntry(equalTo(new ElementSelector("configuration/then")), instanceOf(ThenAction.class)));
        assertThat(actionMap,
                hasEntry(equalTo(new ElementSelector("configuration/else")), instanceOf(ElseAction.class)));

        // 3. Sift handling (used for dynamic logger configuration)
        assertThat(actionMap,
                hasEntry(equalTo(new ElementSelector("configuration/sift")), instanceOf(SiftAction.class)));

        // 4. A sanity checker must have been added to the interpretation context
        Object sanityChecker = ic.getObject("SANITY_CHECKER"); // constant key defined by Logback
        assertThat(sanityChecker, instanceOf(SanityChecker.class));

        // 5. Verify that at least one of the “standard” actions is present
        assertThat(actionMap.keySet(),
                hasItem(new ElementSelector("configuration/import")));
        assertThat(actionMap.get(new ElementSelector("configuration/import")), instanceOf(ImportAction.class));
    }
}
