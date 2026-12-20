package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionBase;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_end_2_STest {

    /**
     * Verifies that {@link NewRuleAction#end(SaxEventInterpretationContext, String)} creates an
     * instance of the supplied action class and registers it with the {@link InterpretationContext}
     * using the selector built from the supplied pattern.
     */
    @Test
    public void testEnd() throws Exception {
        // ----- test data -------------------------------------------------------
        final String pattern = "myPattern";
        final String actionClassName = DummyAction.class.getName();

        // ----- mocks -----------------------------------------------------------
        // mock the SAX attributes that NewRuleAction#begin will read
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("pattern")).thenReturn(pattern);
        when(attributes.getValue("actionClass")).thenReturn(actionClassName);

        // mock the SaxEventInterpretationContext used by the action
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        // the action calls ec.subst(..) for both pattern and class name – return the raw value
        when(saxEc.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // mock the underlying InterpretationContext that receives the new rule
        InterpretationContext ic = mock(InterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // mock a Logback Context (required by ActionBase for OptionHelper)
        Context logbackContext = mock(Context.class);
        // -----------------------------------------------------------------------

        // ----- exercise ---------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        // ActionBase (super‑class) needs a Context to be able to instantiate the action class
        action.setContext(logbackContext);

        // simulate the <newRule> element start – this populates selector & className
        action.begin(saxEc, "newRule", attributes);
        // now invoke the method under test
        action.end(saxEc, "newRule");
        // -----------------------------------------------------------------------

        // ----- verify -----------------------------------------------------------
        // capture the arguments passed to InterpretationContext.addInstanceRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        verify(ic, times(1)).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // the selector should contain the original pattern
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertThat(capturedSelector.getElementPath(), is(pattern));

        // the action instance should be of the DummyAction type
        Action capturedAction = actionCaptor.getValue();
        assertThat(capturedAction, instanceOf(DummyAction.class));
    }

    /**
     * Minimal concrete {@link Action} implementation used only for instantiation
     * by {@link NewRuleAction#end(...)}.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test
    }
}
