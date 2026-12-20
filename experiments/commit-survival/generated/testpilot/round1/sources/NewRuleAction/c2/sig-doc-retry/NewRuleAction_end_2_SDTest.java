package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.Interpreter;          // <-- correct type for the interpreter
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Test for {@link NewRuleAction#end(SaxEventInterpretationContext, String)}.
 */
public class NewRuleAction_end_2_SDTest {

    /**
     * A minimal {@link Action} implementation used only for verification.
     */
    public static class MyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) {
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
        // Mock the SaxEventInterpretationContext and the Interpreter
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Interpreter interpreter = Mockito.mock(Interpreter.class);
        Mockito.when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // Capture the arguments passed to addInstanceRule and assert their correctness
        Mockito.doAnswer(invocation -> {
            ElementSelector selector = invocation.getArgument(0);
            Action action = invocation.getArgument(1);

            // Verify the selector contains the pattern we set above (via reflection, because
            // getPattern() may not be present in older Logback versions)
            java.lang.reflect.Field selPatternField = selector.getClass()
                    .getDeclaredField("pattern");
            selPatternField.setAccessible(true);
            String selPattern = (String) selPatternField.get(selector);
            assertEquals("myPattern", selPattern);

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
