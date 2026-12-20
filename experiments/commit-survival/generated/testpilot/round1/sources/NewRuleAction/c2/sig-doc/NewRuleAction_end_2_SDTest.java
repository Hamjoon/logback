package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link NewRuleAction#end(SaxEventInterpretationContext, String)}.
 */
public class NewRuleAction_end_2_SDTest {

    /**
     * A minimal {@link Action} implementation used only for verification.
     */
    public static class MyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, java.util.Map<String, String> attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }

    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the NewRuleAction and inject the required fields
        // -----------------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();

        // pattern and className are private fields in NewRuleAction; set them via reflection
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(newRuleAction, "myPattern");

        java.lang.reflect.Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(newRuleAction, MyAction.class.getName());

        // -----------------------------------------------------------------
        // Mock the SaxEventInterpretationContext and the JoranInterpreter
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);
        Mockito.when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // Capture the arguments passed to addInstanceRule and assert their correctness
        Mockito.doAnswer(invocation -> {
            ElementSelector selector = invocation.getArgument(0);
            Action action = invocation.getArgument(1);

            // The selector must contain the pattern we set above
            assertEquals("myPattern", selector.getPattern());

            // The action must be an instance of the dummy MyAction class
            assertTrue("Action should be an instance of MyAction", action instanceof MyAction);
            return null;
        }).when(interpreter).addInstanceRule(Mockito.any(ElementSelector.class), Mockito.any(Action.class));

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        newRuleAction.end(ec, "newRule");

        // -----------------------------------------------------------------
        // Verify – ensure the interpreter was asked to add the rule exactly once
        // -----------------------------------------------------------------
        Mockito.verify(interpreter, Mockito.times(1))
               .addInstanceRule(Mockito.any(ElementSelector.class), Mockito.any(Action.class));
    }
}
