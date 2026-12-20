package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}.
 */
public class SaxEventInterpreter_getApplicableAction_12_STest {

    @Test
    public void testGetApplicableAction() {
        // --------------------------------------------------------------------
        // 1. Prepare a SaxEventInterpreter with a known explicit action mapping.
        // --------------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(new Context());

        // Use a simple NOPAction as the custom action we will register.
        Action customAction = new NOPAction();
        String registeredPath = "myElement";
        interpreter.addAction(registeredPath, customAction);

        // --------------------------------------------------------------------
        // 2. Create a mock ElementPath that pretends to represent the registered path.
        // --------------------------------------------------------------------
        ElementPath matchingPath = Mockito.mock(ElementPath.class);
        Mockito.when(matchingPath.toString()).thenReturn(registeredPath);

        // --------------------------------------------------------------------
        // 3. Verify that the interpreter returns the registered action for the matching path.
        // --------------------------------------------------------------------
        Action resultForMatch = interpreter.getApplicableAction(matchingPath, null);
        assertSame("The interpreter should return the explicitly registered action",
                customAction, resultForMatch);

        // --------------------------------------------------------------------
        // 4. Create another mock ElementPath that does NOT match any registered action.
        // --------------------------------------------------------------------
        ElementPath nonMatchingPath = Mockito.mock(ElementPath.class);
        Mockito.when(nonMatchingPath.toString()).thenReturn("unknownElement");

        // --------------------------------------------------------------------
        // 5. Verify that the interpreter falls back to a NOPAction for unknown paths.
        // --------------------------------------------------------------------
        Action resultForNoMatch = interpreter.getApplicableAction(nonMatchingPath, null);
        assertThat("For an unknown element the interpreter must return a NOPAction",
                resultForNoMatch, instanceOf(NOPAction.class));
        // Ensure it is not the same instance we registered earlier.
        assertNotSame("The fallback NOPAction must be a different instance",
                customAction, resultForNoMatch);
    }
}
