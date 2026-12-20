package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class NewRuleAction_finish_3_STest {

    @Test
    public void testFinish() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create the action under test
        NewRuleAction action = new NewRuleAction();

        // the selector pattern that the action should register
        String selectorPattern = "myElement";

        // a dummy rule (Action) that will be stored
        Action dummyRule = Mockito.mock(Action.class);

        // inject the private fields 'name' and 'rule' via reflection
        Field nameField = NewRuleAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(action, selectorPattern);

        Field ruleField = NewRuleAction.class.getDeclaredField("rule");
        ruleField.setAccessible(true);
        ruleField.set(action, dummyRule);

        // mock the interpretation context hierarchy
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        action.finish(saxEc);

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> ruleCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), ruleCaptor.capture());

        // the selector should contain the pattern we set
        assertEquals("Selector pattern must match the injected name",
                selectorPattern, selectorCaptor.getValue().getElementPath());

        // the rule stored must be the same instance we injected
        assertSame("Stored rule must be the injected dummy rule",
                dummyRule, ruleCaptor.getValue());
    }
}
