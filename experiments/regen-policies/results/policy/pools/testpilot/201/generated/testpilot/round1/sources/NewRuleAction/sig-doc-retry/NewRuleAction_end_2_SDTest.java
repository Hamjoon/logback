package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_end_2_SDTest {

    /**
     * Dummy action used to verify that {@link NewRuleAction} correctly
     * instantiates the class specified by the {@code class} attribute and
     * registers it with the {@link RuleStore}.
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
        InterpretationContext ic = mock(InterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);
        when(ic.getRuleStore()).thenReturn(ruleStore);

        // Create the action under test.
        NewRuleAction action = new NewRuleAction();

        // Use reflection to set the private fields that the end() method relies on.
        // These fields are normally populated by the start() method.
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
        // NewRuleAction.end expects an InterpretationContext; the concrete
        // implementation used in production is SaxEventInterpretationContext,
        // but for the purpose of this unit test a mock of the interface is
        // sufficient.
        action.end(ic, "newRule");

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<java.util.function.Supplier<Action>> supplierCaptor =
                ArgumentCaptor.forClass(java.util.function.Supplier.class);

        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        // Verify that the selector contains the expected pattern.
        ElementSelector capturedSelector = selectorCaptor.getValue();
        // In recent Logback versions the selector exposes the pattern via getPattern()
        assertThat(capturedSelector.getPattern(), is(pattern));

        // Verify that the created action is an instance of DummyAction.
        Action createdAction = supplierCaptor.getValue().get();
        assertThat(createdAction, instanceOf(DummyAction.class));

        // Ensure no other interactions with the mock context.
        verifyNoMoreInteractions(ic, ruleStore);
    }
}
