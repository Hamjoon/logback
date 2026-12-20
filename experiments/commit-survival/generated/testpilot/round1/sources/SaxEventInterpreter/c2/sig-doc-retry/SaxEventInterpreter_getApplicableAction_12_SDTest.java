package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertSame;

/**
 * Verify that {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}
 * returns the action that was registered for a matching element path and returns a
 * {@link NOPAction} when no rule matches.
 */
public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    @Test
    public void testGetApplicableAction() {
        // -----------------------------------------------------------------
        // 1. Set up the interpreter with a dummy context and a custom rule.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // RuleStore is where we register element‑to‑action mappings.
        RuleStore ruleStore = new BasicRuleStore();

        // Use a mock Action – its behaviour is irrelevant for this test.
        Action dummyAction = Mockito.mock(Action.class);

        // Register the rule for the pattern "root/child".
        ruleStore.addInstanceRule("root/child", dummyAction);

        // The interpreter needs an initial (empty) ElementPath and an event list.
        ElementPath emptyPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, emptyPath, eventList);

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
