package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Attributes to return a valid pattern and actionClass
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("my.package.MyAction");

        // Mock the RuleStore and the interpreter chain
        ch.qos.logback.core.joran.spi.RuleStore ruleStore = mock(ch.qos.logback.core.joran.spi.RuleStore.class);
        ch.qos.logback.core.joran.spi.SaxEventInterpreter interpreter = mock(ch.qos.logback.core.joran.spi.SaxEventInterpreter.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);

        // Instance of the class under test
        NewRuleAction action = new NewRuleAction();

        // ----- Act -----------------------------------------------------------
        action.begin(ec, "newRule", attributes);

        // ----- Assert --------------------------------------------------------
        // Verify that the rule was added with the correct selector and class name
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), classCaptor.capture());

        // Use the selector's pattern rather than its toString representation
        assertThat(selectorCaptor.getValue().getPattern(), is("myPattern"));
        assertThat(classCaptor.getValue(), is("my.package.MyAction"));

        // Verify that the action did not go into error state
        // The 'inError' field is protected in the superclass Action, so we access it via reflection
        java.lang.reflect.Field inErrorField = Action.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(action);
        assertFalse("Action should not be in error state for valid attributes", inError);
    }
}
