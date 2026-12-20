package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_begin_1_STest {

    // a minimal Action implementation used only for the test
    public static class DummyAction extends ActionBase {
        @Override
        public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX attributes
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("selector")).thenReturn("mySelector");
        when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // mock the Joran interpreter that will receive the new rule
        JoranInterpreter interpreter = mock(JoranInterpreter.class);

        // mock the interpretation context to return the mocked interpreter
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // instance of the class under test
        NewRuleAction action = new NewRuleAction();

        // ----- act -----------------------------------------------------------
        action.begin(ec, "newRule", attrs);

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to addInstanceRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<ActionBase> actionCaptor = ArgumentCaptor.forClass(ActionBase.class);

        verify(interpreter, times(1)).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // the selector should match the attribute value
        assertThat(selectorCaptor.getValue(), is(new ElementSelector("mySelector")));

        // the created action must be an instance of DummyAction
        ActionBase createdAction = actionCaptor.getValue();
        assertNotNull(createdAction);
        assertThat(createdAction, instanceOf(DummyAction.class));
    }
}
