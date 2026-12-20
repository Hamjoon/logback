package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Attributes to return a valid pattern and actionClass
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("my.package.MyAction");

        // create a real interpretation context (which internally creates a JoranInterpreter)
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(context);

        // the action under test
        NewRuleAction action = new NewRuleAction();

        // ----- act -----------------------------------------------------------
        action.begin(ec, "newRule", attributes);

        // ----- assert --------------------------------------------------------
        // obtain the RuleStore that the action should have populated
        RuleStore ruleStore = ec.getJoranInterpreter().getRuleStore();

        // the RuleStore keeps a list of Rule objects; we locate the one we added
        Field rulesField = RuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> rules = (List<?>) rulesField.get(ruleStore);

        // there should be exactly one rule and it must match our inputs
        assertThat("Exactly one rule should have been added", rules, hasSize(1));

        Object rule = rules.get(0);
        // Rule has getElementSelector() and getActionClassName() methods
        Method getSelector = rule.getClass().getMethod("getElementSelector");
        Method getActionClassName = rule.getClass().getMethod("getActionClassName");

        ElementSelector selector = (ElementSelector) getSelector.invoke(rule);
        String actionClassName = (String) getActionClassName.invoke(rule);

        assertThat("Selector path must match the pattern attribute", selector.getElementPath(), is("myPattern"));
        assertThat("Action class name must match the attribute", actionClassName, is("my.package.MyAction"));

        // ensure the action did not go into error state
        Field inErrorField = Action.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(action);
        assertFalse("Action should not be in error state", inError);
    }

    // -----------------------------------------------------------------------
    // Helper methods to keep the test concise
    // -----------------------------------------------------------------------
    private static <T> T mock(Class<T> classToMock) {
        return org.mockito.Mockito.mock(classToMock);
    }

    private static <T> T when(T methodCall) {
        return org.mockito.Mockito.when(methodCall);
    }
}
