package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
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
        // ----- Arrange -------------------------------------------------------
        // Mock the Attributes to return a valid pattern and actionClass
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("my.ActionClass");

        // Mock the RuleStore that will receive the new rule
        RuleStore ruleStore = mock(RuleStore.class);

        // Mock the SaxEventInterpreter to return the mocked RuleStore
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // Mock the SaxEventInterpretationContext to return the mocked interpreter
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);

        // Spy on NewRuleAction to verify internal calls (addInfo / addError)
        NewRuleAction action = spy(new NewRuleAction());

        // ----- Act -----------------------------------------------------------
        action.begin(ec, "newRule", attributes);

        // ----- Assert --------------------------------------------------------
        // Verify that the rule was added with the correct selector and class name
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), classCaptor.capture());

        // ElementSelector exposes the pattern via getElementPath()
        assertThat(selectorCaptor.getValue().getElementPath(), is("myPattern"));
        assertThat(classCaptor.getValue(), is("my.ActionClass"));

        // Verify that no error was recorded
        verify(action, never()).addError(anyString());

        // Verify that an informational message was logged
        verify(action).addInfo(contains("myPattern"));
        verify(action).addInfo(contains("my.ActionClass"));
    }
}
