package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class NewRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() throws Exception {
        // -----------------------------------------------------------------
        // Set up the common mocks used for the "happy path"
        // -----------------------------------------------------------------
        // mock Attributes with both required attributes present
        Attributes validAttrs = mock(Attributes.class);
        when(validAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(validAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        // mock the rule store that will receive the new rule
        RuleStore ruleStore = mock(RuleStore.class);

        // mock the interpreter that gives access to the rule store
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // mock the interpretation context that gives access to the interpreter
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);

        // spy on the action so we can verify protected addError/addInfo calls
        NewRuleAction action = spy(new NewRuleAction());

        // -----------------------------------------------------------------
        // 1) Happy path – both attributes present, rule should be added
        // -----------------------------------------------------------------
        action.begin(ec, "newRule", validAttrs);

        // verify that the rule store received a rule with the expected selector & class
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), eq("myActionClass"));
        // ElementSelector does not expose the pattern directly; we verify via toString()
        assertThat(selectorCaptor.getValue().toString(), containsString("myPattern"));

        // no error should have been recorded
        verify(action, never()).addError(anyString());

        // -----------------------------------------------------------------
        // 2) Missing 'pattern' attribute – should record an error and not add a rule
        // -----------------------------------------------------------------
        // reset interactions on the spy and the rule store
        reset(action, ruleStore);

        Attributes missingPatternAttrs = mock(Attributes.class);
        when(missingPatternAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(missingPatternAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        action.begin(ec, "newRule", missingPatternAttrs);

        // verify that addError was called with a message containing the expected text
        verify(action).addError(contains("No 'pattern' attribute"));
        // verify that no rule was added
        verify(ruleStore, never()).addRule(any(ElementSelector.class), anyString());

        // -----------------------------------------------------------------
        // 3) Missing 'actionClass' attribute – should record an error and not add a rule
        // -----------------------------------------------------------------
        reset(action, ruleStore);

        Attributes missingActionClassAttrs = mock(Attributes.class);
        when(missingActionClassAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(missingActionClassAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);

        action.begin(ec, "newRule", missingActionClassAttrs);

        verify(action).addError(contains("No 'actionClass' attribute"));
        verify(ruleStore, never()).addRule(any(ElementSelector.class), anyString());
    }
}
