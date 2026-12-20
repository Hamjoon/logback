package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code end} method of {@link NewRuleAction}.
 */
public class NewRuleAction_end_2_SBTest {

    /**
     * Verifies that {@code end} registers a new rule with the {@link RuleStore}
     * when both {@code pattern} and {@code actionClass} are correctly set.
     */
    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();
        newRuleAction.setPattern("myPattern");
        newRuleAction.setActionClass(DummyAction.class.getName());

        // Mock the Joran context hierarchy
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        newRuleAction.end(saxEc, "newRule");

        // ----- assert --------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // The selector must contain the pattern we supplied
        assertEquals("myPattern", selectorCaptor.getValue().getElementSelector());

        // The created action must be an instance of our dummy class
        assertThat(actionCaptor.getValue(), instanceOf(DummyAction.class));
    }

    /**
     * Minimal {@link Action} implementation used only for instantiation
     * by {@link NewRuleAction} during the test.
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
