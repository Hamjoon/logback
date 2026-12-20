package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpreter_callBeginAction_13_STest {

    @Test
    public void testCallBeginAction() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock Context and the interpreter under test
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // ------------------------------------------------------------
        // Arrange – a mock Action and mock Attributes for the first call
        // ------------------------------------------------------------
        Action mockAction = Mockito.mock(Action.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        String tagName = "testTag";

        // ------------------------------------------------------------
        // Act – invoke callBeginAction with a real Action
        // ------------------------------------------------------------
        interpreter.callBeginAction(mockAction, tagName, mockAttrs);

        // ------------------------------------------------------------
        // Assert – the Action's begin method must have been called once
        // ------------------------------------------------------------
        Mockito.verify(mockAction, Mockito.times(1)).begin(tagName, mockAttrs);

        // ------------------------------------------------------------
        // Assert – the interpreter must have pushed the Action onto its
        //          internal action stack.
        // ------------------------------------------------------------
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);
        assertEquals("Action stack should contain exactly one element after first call", 1, actionStack.size());
        assertSame("The action on top of the stack must be the mockAction", mockAction, actionStack.peek());

        // ------------------------------------------------------------
        // Arrange – second call with a null Action (should use NOPAction)
        // ------------------------------------------------------------
        String nullTag = "nullTag";

        // Act – invoke callBeginAction with null Action
        interpreter.callBeginAction(null, nullTag, mockAttrs);

        // ------------------------------------------------------------
        // Assert – a NOPAction must have been created and pushed
        // ------------------------------------------------------------
        assertEquals("Action stack should contain two elements after second call", 2, actionStack.size());
        Action topAction = actionStack.peek();
        assertTrue("Top of stack must be a NOPAction when null Action is supplied",
                topAction instanceof NOPAction);

        // ------------------------------------------------------------
        // Verify that the NOPAction's begin method was invoked with the
        // supplied tag name and attributes. Since NOPAction does nothing,
        // we use a spy to capture the call.
        // ------------------------------------------------------------
        NOPAction nopSpy = Mockito.spy((NOPAction) topAction);
        // replace the top of the stack with the spy (so we can verify the call)
        actionStack.pop();
        actionStack.push(nopSpy);
        // invoke again to trigger the begin on the spy
        interpreter.callBeginAction(null, "anotherTag", mockAttrs);
        Mockito.verify(nopSpy, Mockito.times(1)).begin("anotherTag", mockAttrs);
    }
}
