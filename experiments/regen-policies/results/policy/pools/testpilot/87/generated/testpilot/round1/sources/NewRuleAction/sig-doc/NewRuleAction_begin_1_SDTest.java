package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.Rule;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SDTest {

    /**
     * Dummy rule used only for the purpose of this test.
     */
    public static class DummyRule extends Rule {
        // No additional behaviour required.
    }

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // Mock the Joran context hierarchy
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);

        when(saxEc.getInterpretationContext()).thenReturn(ic);
        when(ic.getRuleStore()).thenReturn(ruleStore);

        // Build the Attributes object expected by NewRuleAction
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "class", "class", "CDATA", DummyRule.class.getName());
        attrs.addAttribute("", "selector", "selector", "CDATA", "mySelector");

        // ----- act -----------------------------------------------------------
        action.begin(saxEc, "newRule", (Attributes) attrs);

        // ----- assert --------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Rule> ruleCaptor = ArgumentCaptor.forClass(Rule.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), ruleCaptor.capture());

        // Verify selector content
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertNotNull("Selector must not be null", capturedSelector);
        // ElementSelector stores the selector string; its toString() returns it.
        assertEquals("mySelector", capturedSelector.toString());

        // Verify that the rule instance is of the expected type
        Rule capturedRule = ruleCaptor.getValue();
        assertNotNull("Rule must not be null", capturedRule);
        assertTrue("Rule should be an instance of DummyRule", capturedRule instanceof DummyRule);
    }
}
