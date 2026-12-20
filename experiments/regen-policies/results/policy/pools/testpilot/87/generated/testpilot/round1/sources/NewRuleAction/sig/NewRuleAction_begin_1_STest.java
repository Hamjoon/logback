package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.action.ActionBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_begin_1_STest {

    /**
     * Verifies that {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * correctly creates an {@link ElementSelector} from the supplied {@code pattern}
     * attribute and registers a new rule with the {@link RuleStore} using an instance
     * of the class supplied via the {@code actionClass} attribute.
     */
    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn("myPattern");
        Mockito.when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // mock the Joran context hierarchy
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.begin(saxEc, "newRule", attrs);

        // ----- assert ---------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<ch.qos.logback.core.joran.action.Action> actionCaptor =
                ArgumentCaptor.forClass(ch.qos.logback.core.joran.action.Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // the selector must contain the pattern we supplied
        assertThat(selectorCaptor.getValue().getElementSelector(), is("myPattern"));

        // the action must be an instance of DummyAction
        assertThat(actionCaptor.getValue(), instanceOf(DummyAction.class));
    }

    /**
     * Minimal {@link ch.qos.logback.core.joran.action.Action} implementation used
     * solely for the purpose of this test.  It must be public and have a public
     * no‑arg constructor because {@link NewRuleAction} instantiates it via reflection.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test.
    }
}
