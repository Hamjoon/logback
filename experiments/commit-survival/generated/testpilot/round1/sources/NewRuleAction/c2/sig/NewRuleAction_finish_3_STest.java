package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests the {@code finish} method of {@link NewRuleAction}.
 */
public class NewRuleAction_finish_3_STest {

    /**
     * Verifies that {@code finish} registers a new rule with the
     * {@link RuleStore} using the pattern and class supplied via the
     * private fields {@code pattern} and {@code className}.
     */
    @Test
    public void testFinish() throws Exception {
        // ----- arrange -------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // set the private fields that would normally be populated by begin()
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, "myPattern");

        java.lang.reflect.Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(action, DummyAction.class.getName());

        // mock the interpretation context hierarchy
        SaxEventInterpretationContext saxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxCtx.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        action.finish(saxCtx);

        // ----- assert --------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // the selector must contain the pattern we set
        assertEquals("myPattern", selectorCaptor.getValue().getPattern());

        // the action instance must be of the dummy class we specified
        assertTrue("Registered action should be an instance of DummyAction",
                actionCaptor.getValue() instanceof DummyAction);
    }

    /**
     * Simple {@link Action} implementation used only for class‑loading
     * verification in the test.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required.
    }
}
