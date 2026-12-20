package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    @Test
    public void testGetApplicableAction() {
        // ------------------------------------------------------------
        // Set up a context and the interpreter
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(context);

        // ------------------------------------------------------------
        // Register a simple NOPAction for the pattern "root/child"
        // ------------------------------------------------------------
        Action nopAction = new NOPAction();
        nopAction.setContext(context);
        interpreter.addInstanceAction("root/child", nopAction);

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
        assertSame("The action returned for a matching pattern should be the one that was registered",
                nopAction, result);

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
