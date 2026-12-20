package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Mock the Attributes to return a valid pattern and actionClass
        Attributes okAttrs = mock(Attributes.class);
        when(okAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(okAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        // Mock the rule infrastructure
        RuleStore ruleStore = mock(RuleStore.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        when(ctx.getSaxEventInterpreter()).thenReturn(interpreter);

        // Spy the action to capture calls to protected addInfo / addError
        NewRuleAction okAction = spy(new NewRuleAction());

        // Invoke the method under test
        okAction.begin(ctx, "newRule", okAttrs);

        // Capture the selector that was passed to the rule store
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), eq("myActionClass"));

        // Verify that the selector represents the expected pattern
        ElementSelector capturedSelector = selectorCaptor.getValue();
        // The ElementSelector's toString() returns the pattern string in the current Logback version
        assertThat(capturedSelector.toString(), is("myPattern"));

        // Verify that an informational message was logged
        verify(okAction).addInfo(Mockito.contains("About to add new Joran parsing rule [myPattern,myActionClass]"));
        // No error should have been recorded
        verify(okAction, never()).addError(anyString());

        // ---------- ERROR CASE: missing pattern ----------
        Attributes missingPatternAttrs = mock(Attributes.class);
        when(missingPatternAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(missingPatternAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        NewRuleAction missingPatternAction = spy(new NewRuleAction());

        missingPatternAction.begin(ctx, "newRule", missingPatternAttrs);

        // Verify that addError was called with the expected message
        verify(missingPatternAction).addError(eq("No 'pattern' attribute in <newRule>"));
        // Ensure that no rule was added
        verify(ruleStore, never()).addRule(any(ElementSelector.class), anyString());

        // ---------- ERROR CASE: missing actionClass ----------
        Attributes missingActionAttrs = mock(Attributes.class);
        when(missingActionAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(missingActionAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);

        NewRuleAction missingActionAction = spy(new NewRuleAction());

        missingActionAction.begin(ctx, "newRule", missingActionAttrs);

        // Verify that addError was called with the expected message for missing actionClass
        verify(missingActionAction).addError(eq("No 'actionClass' attribute in <newRule>"));
        // Ensure that no rule was added for this case either
        verify(ruleStore, never()).addRule(any(ElementSelector.class), anyString());
    }
}
