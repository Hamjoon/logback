package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class NewRuleAction_end_2_SBDTest {

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create the action under test
        NewRuleAction newRuleAction = new NewRuleAction();

        // Prepare the selector and a mock Action that should be registered
        ElementSelector selector = new ElementSelector("mySelector");
        Action mockAction = Mockito.mock(Action.class);

        // Inject the private fields 'selector' and 'action' via reflection
        Field selectorField = NewRuleAction.class.getDeclaredField("selector");
        selectorField.setAccessible(true);
        selectorField.set(newRuleAction, selector);

        Field actionField = NewRuleAction.class.getDeclaredField("action");
        actionField.setAccessible(true);
        actionField.set(newRuleAction, mockAction);

        // Mock the SaxEventInterpretationContext and its JoranInterpreter
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);
        Mockito.when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // ----- act -----------------------------------------------------------
        newRuleAction.end(ec, "newRule");

        // ----- assert --------------------------------------------------------
        // Verify that the interpreter received the expected rule registration
        Mockito.verify(interpreter, Mockito.times(1))
               .addInstanceRule(selector, mockAction);
    }
}
