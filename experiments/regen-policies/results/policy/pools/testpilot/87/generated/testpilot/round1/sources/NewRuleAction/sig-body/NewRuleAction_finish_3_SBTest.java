package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_finish_3_SBTest {

    // Simple dummy Action implementation used for instantiation by NewRuleAction
    public static class DummyAction extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, java.util.Map<String, String> attributes) {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op
        }

        @Override
        public void finish(InterpretationContext ic) {
            // no‑op
        }
    }

    @Test
    public void testFinish() throws Exception {
        // Arrange ------------------------------------------------------------
        final String pattern = "myPattern";
        final String className = DummyAction.class.getName();

        NewRuleAction newRuleAction = new NewRuleAction();

        // Use reflection to set the private fields that NewRuleAction expects
        Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(newRuleAction, pattern);

        Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(newRuleAction, className);

        // Mock the Joran infrastructure
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // Act ----------------------------------------------------------------
        newRuleAction.finish(saxEc);

        // Assert -------------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Action capturedAction = actionCaptor.getValue();

        assertThat("ElementSelector pattern should match the one set on NewRuleAction",
                capturedSelector.getPattern(), is(pattern));

        assertThat("Action instance should be of the DummyAction type",
                capturedAction, instanceOf(DummyAction.class));
    }
}
