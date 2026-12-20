package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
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

        // Mock the SaxEventInterpretationContext – we do not need to stub any
        // methods because the test only verifies that the end() call completes
        // without throwing an exception.
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // ----- act -----------------------------------------------------------
        // The method under test
        newRuleAction.end(ec, "newRule");

        // ----- assert --------------------------------------------------------
        // If we reach this point, the method has executed without error.
        // As a sanity check, ensure that the injected fields are still the
        // objects we set (they should not have been altered by the method).
        assertSame("Selector should remain unchanged", selector,
                selectorField.get(newRuleAction));
        assertSame("Action should remain unchanged", mockAction,
                actionField.get(newRuleAction));
    }
}
