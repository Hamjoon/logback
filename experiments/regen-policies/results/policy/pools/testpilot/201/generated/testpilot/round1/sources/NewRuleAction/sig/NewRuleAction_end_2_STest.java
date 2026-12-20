package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class NewRuleAction_end_2_STest {

    /**
     * Dummy action used to verify that {@link NewRuleAction#end(SaxEventInterpretationContext, String)}
     * correctly instantiates the class specified by the "class" attribute and registers it with the
     * {@link RuleStore}.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test.
    }

    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – prepare a NewRuleAction with the required private state.
        // -----------------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();

        // Use reflection to set the private fields that are normally populated
        // by the begin() method (className and selector).
        setPrivateField(newRuleAction, "className", DummyAction.class.getName());
        setPrivateField(newRuleAction, "selector", "mySelector");

        // Mock the SaxEventInterpretationContext hierarchy.
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        newRuleAction.end(saxEc, "newRule");

        // -----------------------------------------------------------------
        // Assert – verify that a rule was added with the expected selector
        // and that the instantiated action is of the DummyAction type.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // The selector stored in the rule must match the selector we set.
        assertEquals("mySelector", selectorCaptor.getValue().getElementPath());

        // The action instance must be a DummyAction.
        Action createdAction = actionCaptor.getValue();
        assertNotNull(createdAction);
        assertTrue("Created action should be an instance of DummyAction",
                createdAction instanceof DummyAction);
    }

    /**
     * Utility method to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
