package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.RuleStoreBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import ch.qos.logback.core.joran.action.DefinePropertyAction;
import ch.qos.logback.core.joran.action.EventEvaluatorAction;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.ParamAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tests the protected {@code addElementSelectorAndActionAssociations} method of
 * {@link JoranConfiguratorBase}. The test creates a real {@link RuleStoreBase},
 * invokes the method via reflection and then inspects the internal rule list
 * and the set of transparent path parts to verify that the expected selectors
 * and path parts have been registered.
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_SBTest {

    @Test
    public void testAddElementSelectorAndActionAssociations() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a concrete RuleStore implementation.
        // -----------------------------------------------------------------
        RuleStoreBase ruleStore = new RuleStoreBase();

        // -----------------------------------------------------------------
        // 2. Create a (mocked) instance of JoranConfiguratorBase that will
        //    execute the real protected method.
        // -----------------------------------------------------------------
        JoranConfiguratorBase configurator = Mockito.mock(
                JoranConfiguratorBase.class,
                Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // -----------------------------------------------------------------
        Method addMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        addMethod.setAccessible(true);
        addMethod.invoke(configurator, ruleStore);

        // -----------------------------------------------------------------
        // 4. Extract the internal rule list from RuleStoreBase.
        // -----------------------------------------------------------------
        Field rulesField = RuleStoreBase.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> ruleList = (List<?>) rulesField.get(ruleStore);

        // Collect selector patterns for easier assertions.
        List<String> selectorPatterns = new ArrayList<>();
        for (Object ruleObj : ruleList) {
            // RuleStoreBase has an inner static class Rule with a field 'selector'.
            Field selectorField = ruleObj.getClass().getDeclaredField("selector");
            selectorField.setAccessible(true);
            ElementSelector selector = (ElementSelector) selectorField.get(ruleObj);
            selectorPatterns.add(selector.toString());
        }

        // -----------------------------------------------------------------
        // 5. Verify that a representative subset of selectors is present.
        //    (Testing every selector would be redundant – a few key ones are
        //    enough to prove that the method executed correctly.)
        // -----------------------------------------------------------------
        assertThat("Selector for variable must be registered",
                selectorPatterns, Matchers.hasItem("*/variable"));
        assertThat("Selector for configuration/import must be registered",
                selectorPatterns, Matchers.hasItem("configuration/import"));
        assertThat("Selector for configuration/timestamp must be registered",
                selectorPatterns, Matchers.hasItem("configuration/timestamp"));
        assertThat("Selector for */appender must be registered",
                selectorPatterns, Matchers.hasItem("*/appender"));
        assertThat("Selector for */if/then must be registered",
                selectorPatterns, Matchers.hasItem("*/if/then"));
        assertThat("Selector for */if/else must be registered",
                selectorPatterns, Matchers.hasItem("*/if/else"));
        assertThat("Selector for */appender/sift must be registered",
                selectorPatterns, Matchers.hasItem("*/appender/sift"));

        // -----------------------------------------------------------------
        // 6. Extract the transparent path parts set.
        // -----------------------------------------------------------------
        Field transparentField = RuleStoreBase.class.getDeclaredField("transparentPathParts");
        transparentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> transparentParts = (Set<String>) transparentField.get(ruleStore);

        // -----------------------------------------------------------------
        // 7. Verify that the expected transparent path parts are present.
        // -----------------------------------------------------------------
        assertThat("Transparent part 'if' must be registered",
                transparentParts, Matchers.hasItem("if"));
        assertThat("Transparent part 'then' must be registered",
                transparentParts, Matchers.hasItem("then"));
        assertThat("Transparent part 'else' must be registered",
                transparentParts, Matchers.hasItem("else"));
        assertThat("Transparent part 'sift' must be registered",
                transparentParts, Matchers.hasItem("sift"));
    }
}
