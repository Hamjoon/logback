package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}.
 */
public class SaxEventInterpreter_getApplicableAction_12_STest {

    @Test
    public void testGetApplicableAction() {
        // --------------------------------------------------------------------
        // 1. Prepare a SaxEventInterpreter with a known explicit action mapping.
        // --------------------------------------------------------------------
        // ContextBase is a concrete implementation of the abstract Context class.
        ContextBase context = new ContextBase();

        // Mock the collaborators required by the SaxEventInterpreter constructor.
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        // Create the interpreter using the full‑argument constructor.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // Use a simple NOPAction as the custom action we will register.
        Action customAction = new NOPAction();
        String registeredPath = "myElement";

        // Register the custom action for the given element path.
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
