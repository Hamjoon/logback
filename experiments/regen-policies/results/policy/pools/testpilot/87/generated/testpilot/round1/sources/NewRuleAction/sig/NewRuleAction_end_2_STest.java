package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_end_2_STest {

    /**
     * Dummy action used to verify that NewRuleAction correctly instantiates the
     * class named in the "actionClass" attribute and registers it with the rule store.
     */
    public static class DummyAction extends ActionBase {
        @Override
        public void begin(InterpretationContext ic, String name, java.util.Map<String, String> attributes) {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op
        }
    }

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the SaxEventInterpretationContext and its collaborators
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        // Stub the navigation chain: ec -> ic -> ruleStore
        Mockito.when(ec.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // Provide the attributes that NewRuleAction expects to find in the context
        String pattern = "myPattern";
        String actionClassName = DummyAction.class.getName();

        Mockito.when(ec.getObject("pattern")).thenReturn(pattern);
        Mockito.when(ec.getObject("actionClass")).thenReturn(actionClassName);

        // ----- act -----------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();
        newRuleAction.end(ec, "newRule");

        // ----- assert --------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Object> actionCaptor = ArgumentCaptor.forClass(Object.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Object capturedAction = actionCaptor.getValue();

        // Verify that the selector contains the expected pattern
        assertNotNull("ElementSelector should not be null", capturedSelector);
        assertThat("Selector pattern should match the supplied pattern",
                capturedSelector.getElementPath(), is(pattern));

        // Verify that the instantiated action is of the expected type
        assertNotNull("Action instance should not be null", capturedAction);
        assertThat("Action instance should be of type DummyAction",
                capturedAction, instanceOf(DummyAction.class));

        // Ensure that the context no longer holds the temporary objects
        Mockito.verify(ec).removeObject("pattern");
        Mockito.verify(ec).removeObject("actionClass");
    }
}
