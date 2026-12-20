package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code end} method of {@link NewRuleAction}.
 */
public class NewRuleAction_end_2_SBDTest {

    /**
     * Simple {@link Action} implementation used for instantiation by {@code NewRuleAction}.
     */
    public static class DummyAction extends ActionBase {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void testEnd() throws Exception {
        // -------------------------------------------------
        // Arrange – mock the interpretation context and interpreter
        // -------------------------------------------------
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);
        Mockito.when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // -------------------------------------------------
        // Arrange – prepare the NewRuleAction instance
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        NewRuleAction action = new NewRuleAction();
        action.setContext(mockContext);

        // Use reflection to set the private fields that would normally be set by begin()
        Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, "myPattern");

        Field classField = NewRuleAction.class.getDeclaredField("actionClass");
        classField.setAccessible(true);
        classField.set(action, DummyAction.class.getName());

        // -------------------------------------------------
        // Act – invoke the method under test
        // -------------------------------------------------
        action.end(ec, "newRule");

        // -------------------------------------------------
        // Assert – verify that a rule was added with the expected selector and action
        // -------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(interpreter).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Action capturedAction = actionCaptor.getValue();

        assertEquals("myPattern", capturedSelector.getElementPath());
        assertThat(capturedAction, Matchers.instanceOf(DummyAction.class));
    }
}
