package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ContextPropertyAction_end_2_SBTest {

    @Test
    public void testEnd() throws ActionException {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context and its collaborators
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Context ctx = mock(Context.class);
        when(ec.getContext()).thenReturn(ctx);

        // Provide a real object stack that the action can interact with
        Stack<Object> objectStack = new Stack<>();
        when(ec.getObjectStack()).thenReturn(objectStack);

        // Mock the SAX Attributes to supply the property name
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myProp");

        // ----- Act -----------------------------------------------------------
        ContextPropertyAction action = new ContextPropertyAction();

        // Simulate the <property> start tag – this stores the property name inside the action
        action.begin(ec, "property", attrs);

        // Simulate the body text of the element by pushing a String onto the stack
        objectStack.push("myValue");

        // Now invoke the end method which should read the value from the stack
        // and store it in the Context
        action.end(ec, "property");

        // ----- Assert ---------------------------------------------------------
        // Verify that the context received the correct property/value pair
        verify(ctx, times(1)).putProperty("myProp", "myValue");

        // Ensure that no error was reported to the interpretation context
        verify(ec, never()).addError(anyString());

        // The stack should be empty after the end method (pop was performed)
        assertTrue("Object stack should be empty after end()", objectStack.isEmpty());
    }
}
