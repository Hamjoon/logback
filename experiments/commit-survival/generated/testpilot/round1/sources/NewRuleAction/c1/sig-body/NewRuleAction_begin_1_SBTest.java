package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Attributes to return a valid pattern and actionClass
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("my.package.MyAction");

        // mock the RuleStore that will receive the new rule
        RuleStore ruleStore = mock(RuleStore.class);

        // mock the JoranInterpreter that provides the RuleStore
        JoranInterpreter interpreter = mock(JoranInterpreter.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // mock the SaxEventInterpretationContext that provides the interpreter
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);

        // the action under test
        NewRuleAction action = new NewRuleAction();

        // ----- act -----------------------------------------------------------
        action.begin(ec, "newRule", attributes);

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), classCaptor.capture());

        // the selector should contain the pattern we supplied
        assertThat(selectorCaptor.getValue().getElementPath(), is("myPattern"));
        // the action class name should be exactly what we supplied
        assertThat(classCaptor.getValue(), is("my.package.MyAction"));

        // ensure the action did not go into error state
        // the 'inError' field is protected in Action; use reflection to read it
        java.lang.reflect.Field inErrorField = Action.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(action);
        assertFalse("Action should not be in error state", inError);
    }
}
