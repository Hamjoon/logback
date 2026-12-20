package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.JoranInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link NewRuleAction#finish(SaxEventInterpretationContext)} method.
 */
public class NewRuleAction_finish_3_SBTest {

    /**
     * Verifies that {@code finish} registers a new rule with the {@link RuleStore}
     * using the pattern and action class supplied via the action's internal state.
     */
    @Test
    public void testFinish() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy Action implementation that will be instantiated by finish()
        class DummyAction extends Action {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) {
                // no‑op
            }
        }

        // create the action under test and inject the required private fields
        NewRuleAction action = new NewRuleAction();

        // pattern and class name that finish() will use
        String expectedPattern = "myPattern";
        String dummyActionClassName = DummyAction.class.getName();

        // use reflection to set the private fields (pattern & className)
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, expectedPattern);

        java.lang.reflect.Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(action, dummyActionClassName);

        // ensure the action is not in error state
        java.lang.reflect.Field inErrorField = NewRuleAction.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(action, false);

        // mock the whole interpretation chain
        SaxEventInterpretationContext saxCtx = mock(SaxEventInterpretationContext.class);
        JoranInterpreter joranInterpreter = mock(JoranInterpreter.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);

        when(saxCtx.getJoranInterpreter()).thenReturn(joranInterpreter);
        when(joranInterpreter.getInterpretationContext()).thenReturn(ic);
        when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        action.finish(saxCtx);

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // the selector must contain the pattern we set
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertEquals("Selector pattern must match the one supplied to NewRuleAction",
                expectedPattern, capturedSelector.getElementPath());

        // the action must be an instance of DummyAction
        Action capturedAction = actionCaptor.getValue();
        assertTrue("Action instance must be of type DummyAction",
                capturedAction.getClass().getName().equals(dummyActionClassName));
    }
}
