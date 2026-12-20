package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#endElement(EndEvent)}.
 */
public class SaxEventInterpreter_endElement_7_STest {

    @Test
    public void testEndElement() {
        // Arrange ------------------------------------------------------------
        // Create a real context and interpreter
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(context);

        // Create a mock Action and push it onto the interpreter's object stack
        Action mockAction = Mockito.mock(Action.class);
        // The object stack is package‑private; being in the same package we can access it directly
        interpreter.getObjectStack().push(mockAction);

        // Create an EndEvent with a known element name
        String elementName = "sampleElement";
        EndEvent endEvent = new EndEvent(elementName);

        // Act ----------------------------------------------------------------
        interpreter.endElement(endEvent);

        // Assert -------------------------------------------------------------
        // Verify that the Action's end method was invoked with the correct arguments
        Mockito.verify(mockAction).end(context, elementName);

        // The action should have been removed from the stack
        assertThat("Object stack should be empty after endElement", interpreter.getObjectStack(), is(empty()));

        // No error should have been added to the interpreter's status list
        // (a non‑null status list indicates an error was recorded)
        assertNull("Interpreter should not have recorded an error", interpreter.getStatusManager());
    }
}
