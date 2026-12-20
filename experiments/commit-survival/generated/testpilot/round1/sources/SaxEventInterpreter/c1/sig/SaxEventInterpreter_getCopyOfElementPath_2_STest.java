package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_STest {

    @Test
    public void testGetCopyOfElementPath() {
        // Arrange – create a SaxEventInterpreter with a dummy context and a NOP action
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, new NOPAction());

        // Act – feed a couple of start events so the internal element path becomes ["a", "b"]
        interpreter.interpret(new StartEvent("a", null, null));
        interpreter.interpret(new StartEvent("b", null, null));

        // Capture a copy of the element path at this point
        ElementPath copyBefore = interpreter.getCopyOfElementPath();

        // Verify that the copy reflects the current path
        assertEquals(Arrays.asList("a", "b"), copyBefore.getElementPath());

        // Act – interpret an end event that should pop "b" from the internal path
        interpreter.interpret(new EndEvent("b", null, null));

        // Capture a second copy after the pop
        ElementPath copyAfter = interpreter.getCopyOfElementPath();

        // Verify that the second copy reflects the updated path
        assertEquals(Arrays.asList("a"), copyAfter.getElementPath());

        // Verify that the first copy is unchanged (i.e., getCopyOfElementPath returns a true copy)
        assertEquals(Arrays.asList("a", "b"), copyBefore.getElementPath());
    }
}
