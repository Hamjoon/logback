package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_end_2_SBDTest {

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create the action under test
        NewRuleAction action = new NewRuleAction();

        // set the private fields that would normally be populated by begin()
        String selectorValue = "someSelector";
        String classNameValue = DummyAction.class.getName();

        Field selectorField = NewRuleAction.class.getDeclaredField("selector");
        selectorField.setAccessible(true);
        selectorField.set(action, selectorValue);

        Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(action, classNameValue);

        // mock the Joran context hierarchy
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);

        when(ec.getInterpretationContext()).thenReturn(ic);
        when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        action.end(ec, "newRule");

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);

        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), actionCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Action capturedAction = actionCaptor.getValue();

        assertThat(capturedSelector.getElementPath(), is(selectorValue));
        assertThat(capturedAction, instanceOf(DummyAction.class));

        // ensure no other interactions with the rule store
        verifyNoMoreInteractions(ruleStore);
    }

    /**
     * Minimal Action implementation used only to verify that NewRuleAction
     * correctly instantiates the class supplied via the "class" attribute.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Map<String, String> attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }
}
