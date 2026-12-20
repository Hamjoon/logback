package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SaxEventInterpreter#endElement(EndEvent)}.
 */
public class SaxEventInterpreter_endElement_7_STest {

    @Test
    public void testEndElement() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the collaborators required by the SaxEventInterpreter constructor
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // Create the interpreter instance using the proper constructor
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Mock the InterpretationContext that the interpreter will use when invoking actions
        InterpretationContext mockInterpretationContext = Mockito.mock(InterpretationContext.class);
        java.lang.reflect.Field icField = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        icField.set(interpreter, mockInterpretationContext);

        // Prepare the object stack – the interpreter expects an object to be present
        // when endElement is called.
        Stack<Object> objectStack = new Stack<>();
        objectStack.push(new Object()); // dummy object representing the model object
        java.lang.reflect.Field objStackField = SaxEventInterpreter.class.getDeclaredField("objectStack");
        objStackField.setAccessible(true);
        objStackField.set(interpreter, objectStack);

        // Prepare the action stack with a mock Action
        Stack<Action> actionStack = new Stack<>();
        Action mockAction = Mockito.mock(Action.class);
        actionStack.push(mockAction);
        java.lang.reflect.Field actStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actStackField.setAccessible(true);
        actStackField.set(interpreter, actionStack);

        // Mock EndEvent that will be passed to endElement
        EndEvent endEvent = Mockito.mock(EndEvent.class);
        Mockito.when(endEvent.getName()).thenReturn("testElement");

        // ----- Act -----------------------------------------------------------
        interpreter.endElement(endEvent);

        // ----- Assert --------------------------------------------------------
        // Verify that the Action's end method was invoked with the correct arguments
        Mockito.verify(mockAction).end(mockInterpretationContext, "testElement");

        // Both stacks should be empty after processing the end element
        assertTrue("objectStack should be empty after endElement", objectStack.isEmpty());
        assertTrue("actionStack should be empty after endElement", actionStack.isEmpty());
    }
}
