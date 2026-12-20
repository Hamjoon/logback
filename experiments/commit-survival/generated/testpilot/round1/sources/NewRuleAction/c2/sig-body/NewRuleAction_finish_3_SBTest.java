package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_finish_3_SBTest {

    @Test
    public void testFinish() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create the action under test
        NewRuleAction newRuleAction = new NewRuleAction();

        // set the private fields 'pattern' and 'action' via reflection
        String expectedPattern = "myPattern";
        Action dummyAction = Mockito.mock(Action.class);

        Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(newRuleAction, expectedPattern);

        Field actionField = NewRuleAction.class.getDeclaredField("action");
        actionField.setAccessible(true);
        actionField.set(newRuleAction, dummyAction);

        // mock the SaxEventInterpretationContext hierarchy
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        newRuleAction.finish(saxEc);

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Action capturedAction = actionCaptor.getValue();

        // verify selector contains the expected pattern
        assertThat(capturedSelector.getElementSelector(), is(expectedPattern));
        // verify the same action instance is registered
        assertSame(dummyAction, capturedAction);
    }
}
