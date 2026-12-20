package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.Interpreter;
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

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testEnd() throws Exception {
        // -------------------------------------------------
        // Arrange – mock the interpreter that will receive the rule
        // -------------------------------------------------
        Interpreter interpreter = Mockito.mock(Interpreter.class);

        // -------------------------------------------------
        // Arrange – create a real SaxEventInterpretationContext and inject the mock interpreter
        // -------------------------------------------------
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext();

        // The field name differs between Logback versions (it used to be "joranInterpreter").
        // Try both possibilities.
        try {
            setPrivateField(ec, "interpreter", interpreter);
        } catch (NoSuchFieldException e) {
            setPrivateField(ec, "joranInterpreter", interpreter);
        }

        // -------------------------------------------------
        // Arrange – prepare the NewRuleAction instance
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        NewRuleAction action = new NewRuleAction();
        action.setContext(mockContext);

        // Use reflection to set the private fields that would normally be set by begin()
        setPrivateField(action, "pattern", "myPattern");
        setPrivateField(action, "actionClass", DummyAction.class.getName());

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

        // Retrieve the element path via reflection to stay compatible with different Logback versions
        String elementPath;
        try {
            Method getPath = capturedSelector.getClass().getMethod("getElementPath");
            elementPath = (String) getPath.invoke(capturedSelector);
        } catch (NoSuchMethodException nsme) {
            // Fallback to the older method name if it exists
            Method getPath = capturedSelector.getClass().getMethod("getPath");
            elementPath = (String) getPath.invoke(capturedSelector);
        }

        assertEquals("myPattern", elementPath);
        assertThat(capturedAction, Matchers.instanceOf(DummyAction.class));
    }
}
