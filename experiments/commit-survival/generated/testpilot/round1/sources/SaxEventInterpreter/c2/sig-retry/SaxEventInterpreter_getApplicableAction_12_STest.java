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

public class SaxEventInterpreter_getApplicableAction_12_STest {

    /**
     * A thin wrapper around {@link SaxEventInterpreter} that makes the
     * protected {@code addInstanceAction} and {@code getApplicableAction}
     * methods publicly accessible for testing purposes.
     */
    private static class TestableSaxEventInterpreter extends SaxEventInterpreter {

        TestableSaxEventInterpreter(ContextBase context,
                                    RuleStore ruleStore,
                                    ElementPath elementPath,
                                    List<SaxEvent> saxEventList) {
            super(context, ruleStore, elementPath, saxEventList);
        }

        /** expose the protected method */
        public void addInstanceActionPublic(String elementName, Action action) {
            super.addInstanceAction(elementName, action);
        }

        /** expose the protected method */
        public Action getApplicableActionPublic(ElementPath path, Attributes attrs) {
            return super.getApplicableAction(path, attrs);
        }
    }

    @Test
    public void testGetApplicableAction() {
        // --------------------------------------------------------------------
        // Set up the interpreter with the minimal required collaborators.
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();          // default rule store
        ElementPath dummyPath = new ElementPath();            // not used by the test
        List<SaxEvent> saxEventList = new ArrayList<>();     // empty event list

        TestableSaxEventInterpreter interpreter =
                new TestableSaxEventInterpreter(context, ruleStore, dummyPath, saxEventList);

        // --------------------------------------------------------------------
        // Register a NOPAction for the element name "test".
        // --------------------------------------------------------------------
        Action testAction = new NOPAction();
        interpreter.addInstanceActionPublic("test", testAction);

        // --------------------------------------------------------------------
        // Build an ElementPath that represents the element <test>.
        // --------------------------------------------------------------------
        ElementPath testPath = new ElementPath();
        testPath.push("test");   // the current element name becomes "test"

        // Mock Attributes – its content is irrelevant for this test.
        Attributes attrs = Mockito.mock(Attributes.class);

        // The interpreter should return the registered action.
        Action result = interpreter.getApplicableActionPublic(testPath, attrs);
        assertSame("Should return the registered NOPAction for element 'test'", testAction, result);

        // --------------------------------------------------------------------
        // Build an ElementPath for an unknown element name.
        // --------------------------------------------------------------------
        ElementPath unknownPath = new ElementPath();
        unknownPath.push("unknown");

        // For unknown elements the interpreter falls back to a default NOPAction.
        Action unknownResult = interpreter.getApplicableActionPublic(unknownPath, attrs);
        assertNotNull("Result should never be null", unknownResult);
        assertTrue("Result for unknown element should be a NOPAction",
                unknownResult instanceof NOPAction);
    }
}
