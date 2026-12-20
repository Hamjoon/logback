package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getApplicableAction_12_STest {

    @Test
    public void testGetApplicableAction() {
        // Create interpreter and give it a context
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(new ContextBase());

        // Register a NOPAction for the element name "test"
        Action testAction = new NOPAction();
        interpreter.addInstanceAction("test", testAction);

        // Mock an ElementPath that reports the element name "test"
        ElementPath testPath = Mockito.mock(ElementPath.class);
        Mockito.when(testPath.getElementName()).thenReturn("test");

        // Mock Attributes (contents are irrelevant for this test)
        Attributes attrs = Mockito.mock(Attributes.class);

        // The interpreter should return the registered action
        Action result = interpreter.getApplicableAction(testPath, attrs);
        assertSame("Should return the registered NOPAction for element 'test'", testAction, result);

        // Mock an ElementPath for an unknown element name
        ElementPath unknownPath = Mockito.mock(ElementPath.class);
        Mockito.when(unknownPath.getElementName()).thenReturn("unknown");

        // For unknown elements the interpreter falls back to a default NOPAction
        Action unknownResult = interpreter.getApplicableAction(unknownPath, attrs);
        assertNotNull("Result should never be null", unknownResult);
        assertTrue("Result for unknown element should be a NOPAction", unknownResult instanceof NOPAction);
    }
}
