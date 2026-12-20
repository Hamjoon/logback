package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.Action;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_end_2_SDTest {

    /**
     * Dummy action used to verify that NewRuleAction correctly instantiates the
     * class specified by the {@code class} attribute and registers it with the
     * {@link RuleStore}.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test.
    }

    @Test
    public void testEnd() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock the interpretation context and its rule store.
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);
        when(ec.getRuleStore()).thenReturn(ruleStore);

        // Create the action under test.
        NewRuleAction action = new NewRuleAction();

        // Use reflection to set the private fields that the end() method relies on.
        // These fields are populated by the start() method in real usage.
        String pattern = "myPattern";
        String className = DummyAction.class.getName();

        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, pattern);

        java.lang.reflect.Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(action, className);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        action.end(ec, "newRule");

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // Verify that the selector contains the expected pattern.
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertThat(capturedSelector.getElementPath(), is(pattern));

        // Verify that the created action is an instance of DummyAction.
        Action capturedAction = actionCaptor.getValue();
        assertThat(capturedAction, instanceOf(DummyAction.class));

        // Ensure no other interactions with the mock context.
        verifyNoMoreInteractions(ec, ruleStore);
    }
}
