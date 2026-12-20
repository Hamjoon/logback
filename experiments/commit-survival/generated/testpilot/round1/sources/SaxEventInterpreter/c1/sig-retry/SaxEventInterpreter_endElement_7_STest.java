package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_endElement_7_STest {

    @Test
    public void testEndElement() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock collaborators
        Action mockAction = mock(Action.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath mockElementPath = mock(ElementPath.class);

        // Simple context
        Context context = new ContextBase();

        // Interpreter – use the constructor that matches the current API
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                mockRuleStore,
                mockElementPath,
                new ArrayList<>()); // empty list of SaxEvent

        // Access the private stacks via reflection
        Field objectStackField = SaxEventInterpreter.class.getDeclaredField("objectStack");
        objectStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> objectStack = (Stack<Object>) objectStackField.get(interpreter);

        Field actionStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actionStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) actionStackField.get(interpreter);

        // Simulate a started element by pushing the mock action onto both stacks
        objectStack.push(mockAction);
        actionStack.push(mockAction);

        // Create an EndEvent – the constructor now requires four arguments
        EndEvent endEvent = new EndEvent("test-element", null, null, (Locator) null);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        interpreter.endElement(endEvent);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that Action.end was called once with the expected arguments
        ArgumentCaptor<SaxEventInterpretationContext> ctxCaptor = ArgumentCaptor.forClass(SaxEventInterpretationContext.class);
        verify(mockAction, times(1)).end(ctxCaptor.capture(), eq("test-element"));

        // The captured context should not be null (basic sanity check)
        assertNotNull("SaxEventInterpretationContext passed to Action.end should not be null",
                ctxCaptor.getValue());

        // After processing, both internal stacks must be empty
        assertTrue("objectStack should be empty after endElement", objectStack.isEmpty());
        assertTrue("actionStack should be empty after endElement", actionStack.isEmpty());
    }
}
