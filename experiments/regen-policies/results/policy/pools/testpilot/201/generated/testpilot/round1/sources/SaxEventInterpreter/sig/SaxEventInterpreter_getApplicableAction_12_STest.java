package ch.qos.logback.core.joran.spi;

// ch.qos.logback.core.joran.spi.SaxEventInterpreter
// Action getApplicableAction(ElementPath elementPath, Attributes attributes)

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SaxEventInterpreter_getApplicableAction_12_STest {

    @Test
    public void testGetApplicableAction() {
        // ------------------------------------------------------------
        // Arrange – create a context and the interpreter under test
        // ------------------------------------------------------------
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // ------------------------------------------------------------
        // Arrange – build an ElementPath that we will register an Action for
        // ------------------------------------------------------------
        ElementPath registeredPath = new ElementPath();
        registeredPath.addElement("configuration");
        registeredPath.addElement("appender");

        // ------------------------------------------------------------
        // Arrange – create a dummy Action (using Mockito) and register it
        // ------------------------------------------------------------
        Action dummyAction = Mockito.mock(Action.class);
        interpreter.addElementAction(registeredPath, dummyAction);

        // ------------------------------------------------------------
        // Arrange – mock the SAX Attributes (the interpreter does not use it
        //           for the simple lookup we are testing)
        // ------------------------------------------------------------
        Attributes attrs = Mockito.mock(Attributes.class);

        // ------------------------------------------------------------
        // Act – request the Action for the exact path we registered
        // ------------------------------------------------------------
        Action foundAction = interpreter.getApplicableAction(registeredPath, attrs);

        // ------------------------------------------------------------
        // Assert – the interpreter must return the same Action instance
        // ------------------------------------------------------------
        assertSame("The interpreter should return the Action that was registered for the exact ElementPath",
                dummyAction, foundAction);

        // ------------------------------------------------------------
        // Act – request an Action for a path that has not been registered
        // ------------------------------------------------------------
        ElementPath unknownPath = new ElementPath();
        unknownPath.addElement("configuration");
        unknownPath.addElement("unknown");

        Action fallbackAction = interpreter.getApplicableAction(unknownPath, attrs);

        // ------------------------------------------------------------
        // Assert – when no Action matches, the interpreter must return a NOPAction
        // ------------------------------------------------------------
        assertThat("When no Action matches the ElementPath, a NOPAction must be returned",
                fallbackAction, instanceOf(NOPAction.class));
    }
}
