package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}.
 */
public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    @Test
    public void testGetApplicableAction() {
        // -----------------------------------------------------------------
        // 1. Build a SaxEventInterpreter and register a concrete Action for a
        //    known pattern.
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        // the ElementPath that will be used as the “current” path inside the interpreter
        ElementPath currentPath = new ElementPath();
        // (the interpreter does not use this instance directly for the lookup,
        //  it only needs a non‑null value for the constructor)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                currentPath,
                new ArrayList<>()); // empty event list

        Action dummyAction = new NOPAction();               // any concrete Action
        interpreter.addElementAction("configuration/appender", dummyAction);

        // -----------------------------------------------------------------
        // 2. Build an ElementPath that represents the XML element hierarchy
        //    "configuration" -> "appender".
        // -----------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");

        // -----------------------------------------------------------------
        // 3. Mock an Attributes instance (the interpreter does not inspect it
        //    for this simple pattern, so an empty mock is sufficient).
        // -----------------------------------------------------------------
        Attributes attributes = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        Action result = interpreter.getApplicableAction(matchingPath, attributes);

        // -----------------------------------------------------------------
        // 5. Verify that the registered Action is returned.
        // -----------------------------------------------------------------
        assertSame("The interpreter should return the Action registered for the matching pattern",
                dummyAction, result);

        // -----------------------------------------------------------------
        // 6. Verify the fallback behaviour – when the path does not match any
        //    pattern the interpreter must return a NOPAction.
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("unknown");

        Action fallbackResult = interpreter.getApplicableAction(nonMatchingPath, attributes);
        assertSame("When no pattern matches, a NOPAction must be returned",
                NOPAction.class, fallbackResult.getClass());
    }
}
