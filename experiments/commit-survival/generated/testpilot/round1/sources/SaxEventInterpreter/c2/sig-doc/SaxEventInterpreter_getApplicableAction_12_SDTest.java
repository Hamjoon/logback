package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    /**
     * Verify that {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}
     * returns the action that was registered for a matching element path and returns a
     * {@link NOPAction} when no rule matches.
     */
    @Test
    public void testGetApplicableAction() {
        // -----------------------------------------------------------------
        // 1. Set up the interpreter with a dummy context and a custom rule.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(new ContextBase());

        // a simple Action implementation – we only need an instance, its behaviour
        // is irrelevant for this test.
        class DummyAction extends Action {
            @Override
            public void begin(InterpretationContext ic, String name, Attributes attributes) { }
            @Override
            public void end(InterpretationContext ic, String name) { }
        }
        DummyAction dummyAction = new DummyAction();

        // Register the rule for the pattern "root/child"
        interpreter.addInstanceRule("root/child", dummyAction);

        // ---------------------------------------------------------------
        // 2. Build an ElementPath that matches the registered pattern.
        // ---------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("root");
        matchingPath.addElement("child");

        // Mock Attributes – the interpreter does not inspect them for this test.
        Attributes attrs = Mockito.mock(Attributes.class);

        // ---------------------------------------------------------------
        // 3. Invoke the method under test and verify the returned action.
        // ---------------------------------------------------------------
        Action resultForMatch = interpreter.getApplicableAction(matchingPath, attrs);
        assertSame("The interpreter should return the action registered for the matching pattern",
                dummyAction, resultForMatch);

        // ---------------------------------------------------------------
        // 4. Build an ElementPath that does NOT match any rule.
        // ---------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("root");
        nonMatchingPath.addElement("other");

        // ---------------------------------------------------------------
        // 5. Verify that a NOPAction (the default) is returned for a miss.
        // ---------------------------------------------------------------
        Action resultForMiss = interpreter.getApplicableAction(nonMatchingPath, attrs);
        assertThat("When no rule matches, a NOPAction must be returned",
                resultForMiss, instanceOf(NOPAction.class));
    }
}
