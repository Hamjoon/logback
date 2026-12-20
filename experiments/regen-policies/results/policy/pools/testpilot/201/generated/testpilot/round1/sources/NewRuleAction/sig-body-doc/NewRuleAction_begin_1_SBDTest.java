package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() {
        // ----- arrange -------------------------------------------------------
        final String pattern = "myPattern";
        final String actionClass = "my.package.MyAction";

        // mock Attributes
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);

        // mock the rule store hierarchy
        RuleStore ruleStore = mock(RuleStore.class);
        InterpretationContext interpreter = mock(InterpretationContext.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);

        // instance under test
        NewRuleAction action = new NewRuleAction();

        // ----- act -----------------------------------------------------------
        action.begin(ec, "newRule", attrs);

        // ----- assert --------------------------------------------------------
        // capture arguments passed to RuleStore.addRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), classCaptor.capture());

        // verify that the selector contains the expected pattern
        assertEquals("ElementSelector should contain the supplied pattern",
                pattern, selectorCaptor.getValue().getPattern());

        // verify that the action class name is passed unchanged
        assertEquals("Action class name should be passed unchanged",
                actionClass, classCaptor.getValue());
    }
}
