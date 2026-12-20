package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    @Test
    public void testGetApplicableAction() {
        // ------------------------------------------------------------
        // Set up a context and the interpreter
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // RuleStore is required by the interpreter constructor.
        // The default implementation is sufficient for this test.
        RuleStore ruleStore = new DefaultRuleStore();

        // The interpreter also needs an (initial) element path and a list of SaxEvents.
        ElementPath interpreterPath = new ElementPath();          // starts empty
        List<SaxEvent> saxEventList = new ArrayList<>();          // no events needed for this test

        // Build the interpreter with all required constructor arguments.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                interpreterPath,
                saxEventList
        );

        // ------------------------------------------------------------
        // Register a simple NOPAction for the pattern "root/child"
        // ------------------------------------------------------------
        Action nopAction = new NOPAction();
        nopAction.setContext(context);
        // The RuleStore is the public API for registering actions.
        ruleStore.addRule("root/child", nopAction);

        // ------------------------------------------------------------
        // Build an ElementPath that matches the registered pattern
        // ------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("root");
        matchingPath.addElement("child");

        // ------------------------------------------------------------
        // Mock Attributes (no attributes needed for this test)
        // ------------------------------------------------------------
        Attributes attrs = Mockito.mock(Attributes.class);

        // ------------------------------------------------------------
        // The interpreter should return the NOPAction for the matching path
        // ------------------------------------------------------------
        Action result = interpreter.getApplicableAction(matchingPath, attrs);
        assertSame(
                "The action returned for a matching pattern should be the one that was registered",
                nopAction,
                result
        );

        // ------------------------------------------------------------
        // Build an ElementPath that does NOT match any registered pattern
        // ------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("root");
        nonMatchingPath.addElement("other");

        // ------------------------------------------------------------
        // The interpreter should return null for a non‑matching path
        // ------------------------------------------------------------
        Action result2 = interpreter.getApplicableAction(nonMatchingPath, attrs);
        assertNull("No action should be applicable for a non‑matching pattern", result2);
    }
}
