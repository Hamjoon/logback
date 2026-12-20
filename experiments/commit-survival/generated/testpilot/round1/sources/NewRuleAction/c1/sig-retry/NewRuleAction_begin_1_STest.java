package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionBase;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.Interpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_STest {

    /**
     * Verify that {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * correctly creates an {@link ElementSelector} from the supplied {@code pattern}
     * attribute and registers a new rule whose action is an instance of the class
     * supplied via the {@code actionClass} attribute.
     */
    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the SAX Attributes to return the required values.
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("pattern")).thenReturn("myPattern");
        when(attributes.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // Mock the interpretation context.
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        // subst() should return the string unchanged.
        when(ec.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the interpreter that NewRuleAction will talk to.
        Interpreter interpreter = mock(Interpreter.class);
        when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // ----- act -----------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.begin(ec, "newRule", attributes);

        // ----- assert --------------------------------------------------------
        // Capture the arguments passed to addInstanceRule.
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        verify(interpreter, times(1)).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // The selector must contain the pattern we supplied.
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertThat(capturedSelector.getElementPath(), is("myPattern"));

        // The action must be an instance of DummyAction.
        Action capturedAction = actionCaptor.getValue();
        assertThat(capturedAction, instanceOf(DummyAction.class));
    }

    /**
     * A minimal Action implementation used only for the purpose of this test.
     */
    public static class DummyAction extends ActionBase {
        @Override
        public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String localName) {
            // no‑op
        }
    }
}
