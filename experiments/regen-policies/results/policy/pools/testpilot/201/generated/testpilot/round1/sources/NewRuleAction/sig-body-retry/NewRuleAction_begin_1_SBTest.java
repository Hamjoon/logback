package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Attributes to return a valid pattern and actionClass
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("pattern")).thenReturn("myPattern");
        when(attributes.getValue("actionClass")).thenReturn("my.ActionClass");

        // mock the RuleStore that will receive the new rule
        RuleStore ruleStore = mock(RuleStore.class);

        // mock the SaxEventInterpreter to return the mocked RuleStore
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // mock the SaxEventInterpretationContext to return the mocked interpreter
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);

        // spy on NewRuleAction to verify that no error is reported
        NewRuleAction action = spy(new NewRuleAction());

        // ----- act -----------------------------------------------------------
        action.begin(ec, "newRule", attributes);

        // ----- assert --------------------------------------------------------
        // verify that RuleStore.addRule was called with the correct selector and class name
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), classCaptor.capture());

        // obtain the pattern from the captured ElementSelector via reflection
        Field patternField = ElementSelector.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String capturedPattern = (String) patternField.get(selectorCaptor.getValue());

        assertEquals("myPattern", capturedPattern);
        assertEquals("my.ActionClass", classCaptor.getValue());

        // verify that the action did not go into error state
        Field inErrorField = NewRuleAction.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (Boolean) inErrorField.get(action);
        assertFalse("Action should not be in error state", inError);

        // verify that addError was never invoked
        verify(action, never()).addError(anyString());
    }
}
