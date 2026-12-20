package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.Action;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.action.ActionBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_SDTest {

    /**
     * Verify that {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * correctly registers a new rule when both required attributes are present.
     */
    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX attributes
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("pattern")).thenReturn("myPattern");
        when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // mock the interpretation context hierarchy
        InterpretationContext ic = mock(InterpretationContext.class);
        SaxEventInterpretationContext sec = mock(SaxEventInterpretationContext.class);
        when(sec.getInterpretationContext()).thenReturn(ic);

        // ----- act -----------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();
        newRuleAction.begin(sec, "newRule", attrs);

        // ----- assert ---------------------------------------------------------
        // capture the arguments passed to addInstanceRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        verify(ic, times(1)).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // the selector must contain the pattern we supplied
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertThat(capturedSelector.getElementPath(), is("myPattern"));

        // the action must be an instance of our DummyAction class
        Action capturedAction = actionCaptor.getValue();
        assertThat(capturedAction, instanceOf(DummyAction.class));
    }

    /**
     * A minimal {@link Action} implementation used only for reflection‑based
     * instantiation inside the test.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test.
    }
}
