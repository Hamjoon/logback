package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.action.ActionBase;          // <-- added import
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_begin_1_SDTest {

    /**
     * Dummy action used only for the purpose of this test. It does nothing
     * but allows us to verify that NewRuleAction correctly instantiates the
     * class given by the {@code actionClass} attribute.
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

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the SAX attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn("myPattern");
        Mockito.when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // Mock the InterpretationContext that receives the new rule
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);

        // Mock the SaxEventInterpretationContext used by NewRuleAction
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ec.getInterpretationContext()).thenReturn(ic);
        // NewRuleAction calls ec.subst(...) on attribute values – we simply return the value unchanged
        Mockito.when(ec.subst(Mockito.anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // ----- act -----------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();
        newRuleAction.begin(ec, "newRule", attrs);

        // ----- assert ---------------------------------------------------------
        // Capture the arguments passed to InterpretationContext.addInstanceRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<ActionBase> actionCaptor = ArgumentCaptor.forClass(ActionBase.class);
        Mockito.verify(ic).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // Verify that the selector contains the pattern we supplied
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertThat(capturedSelector.getElementPath(), is("myPattern"));

        // Verify that the instantiated action is of the expected type
        ActionBase capturedAction = actionCaptor.getValue();
        assertThat(capturedAction, instanceOf(DummyAction.class));
    }
}
