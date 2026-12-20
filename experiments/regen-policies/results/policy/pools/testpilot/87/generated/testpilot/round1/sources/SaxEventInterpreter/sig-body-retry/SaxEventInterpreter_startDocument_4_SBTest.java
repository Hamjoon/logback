package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Create interpreter with the constructor that requires all arguments
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        // Act: invoke startDocument()
        interpreter.startDocument();

        // Assert: the internal action stack should contain exactly one element,
        // which must be a NOPAction (the root action inserted by startDocument).
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);

        assertNotNull("Action stack should not be null", actionStack);
        assertEquals("Action stack should contain exactly one element after startDocument",
                1, actionStack.size());

        Action topAction = actionStack.peek();
        assertTrue("Top action on the stack should be an instance of NOPAction",
                topAction instanceof NOPAction);
    }
}
