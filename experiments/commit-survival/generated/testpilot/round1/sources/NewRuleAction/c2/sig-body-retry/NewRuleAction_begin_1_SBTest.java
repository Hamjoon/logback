package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // ---------- happy path ----------
        // Mock the attributes containing both required values
        Attributes fullAttrs = mock(Attributes.class);
        when(fullAttrs.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(fullAttrs.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        // Mock the Joran infrastructure
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        RuleStore ruleStore = mock(RuleStore.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // Spy on the action to verify protected methods
        NewRuleAction action = spy(new NewRuleAction());

        // Invoke the method under test
        action.begin(ec, "newRule", fullAttrs);

        // Verify that the rule was added with the correct selector and class name
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), classCaptor.capture());

        // ElementSelector does not expose getPattern(); retrieve it via reflection
        Field patternField = selectorCaptor.getValue().getClass().getDeclaredField("pattern");
        patternField.setAccessible(true);
        String capturedPattern = (String) patternField.get(selectorCaptor.getValue());

        assertEquals("myPattern", capturedPattern);
        assertEquals("myActionClass", classCaptor.getValue());

        // Verify that no error was recorded and inError is false
        Field inErrorField = ActionBase.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertFalse((Boolean) inErrorField.get(action));

        // ---------- error path: missing pattern ----------
        // Reset interactions on the spy and rule store
        reset(action, ruleStore);

        Attributes missingPatternAttrs = mock(Attributes.class);
        when(missingPatternAttrs.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(missingPatternAttrs.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        action.begin(ec, "newRule", missingPatternAttrs);

        // Verify that addError was called with the expected message
        verify(action).addError(contains("No 'pattern' attribute"));

        // Ensure that no rule was added
        verify(ruleStore, never()).addRule(Mockito.any(ElementSelector.class), Mockito.anyString());

        // Verify that inError is now true
        assertTrue((Boolean) inErrorField.get(action));

        // ---------- error path: missing actionClass ----------
        reset(action, ruleStore);
        Attributes missingClassAttrs = mock(Attributes.class);
        when(missingClassAttrs.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(missingClassAttrs.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);

        action.begin(ec, "newRule", missingClassAttrs);

        verify(action).addError(contains("No 'actionClass' attribute"));
        verify(ruleStore, never()).addRule(Mockito.any(ElementSelector.class), Mockito.anyString());
        assertTrue((Boolean) inErrorField.get(action));
    }
}
