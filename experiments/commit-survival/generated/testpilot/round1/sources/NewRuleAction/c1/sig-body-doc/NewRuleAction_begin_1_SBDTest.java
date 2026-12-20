package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Mock the Attributes to return a valid pattern and actionClass
        Attributes okAttrs = Mockito.mock(Attributes.class);
        Mockito.when(okAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        Mockito.when(okAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        // Mock the rule infrastructure
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getRuleStore()).thenReturn(ruleStore);
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctx.getSaxEventInterpreter()).thenReturn(interpreter);

        // Spy the action to capture calls to protected addInfo / addError
        NewRuleAction okAction = Mockito.spy(new NewRuleAction());

        // Invoke the method under test
        okAction.begin(ctx, "newRule", okAttrs);

        // Verify that the rule was added with the correct selector and class name
        Mockito.verify(ruleStore).addRule(Mockito.argThat(selector ->
                selector != null && "myPattern".equals(selector.getElementSelector())),
                Mockito.eq("myActionClass"));

        // Verify that an informational message was logged
        Mockito.verify(okAction).addInfo(Mockito.contains("About to add new Joran parsing rule [myPattern,myActionClass]"));
        // No error should have been recorded
        Mockito.verify(okAction, Mockito.never()).addError(Mockito.anyString());

        // ---------- ERROR CASE: missing pattern ----------
        Attributes missingPatternAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingPatternAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn(null);
        Mockito.when(missingPatternAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn("myActionClass");

        NewRuleAction missingPatternAction = Mockito.spy(new NewRuleAction());

        missingPatternAction.begin(ctx, "newRule", missingPatternAttrs);

        // Verify that addError was called with the expected message
        Mockito.verify(missingPatternAction).addError(Mockito.eq("No 'pattern' attribute in <newRule>"));
        // Ensure that no rule was added
        Mockito.verify(ruleStore, Mockito.never()).addRule(Mockito.any(ElementSelector.class), Mockito.anyString());

        // ---------- ERROR CASE: missing actionClass ----------
        Attributes missingActionAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingActionAttrs.getValue(NewRuleAction.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        Mockito.when(missingActionAttrs.getValue(NewRuleAction.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);

        NewRuleAction missingActionAction = Mockito.spy(new NewRuleAction());

        missingActionAction.begin(ctx, "newRule", missingActionAttrs);

        // Verify that addError was called with the expected message for missing actionClass
        Mockito.verify(missingActionAction).addError(Mockito.eq("No 'actionClass' attribute in <newRule>"));
        // Ensure that no rule was added for this case either
        Mockito.verify(ruleStore, Mockito.never()).addRule(Mockito.any(ElementSelector.class), Mockito.anyString());
    }
}
