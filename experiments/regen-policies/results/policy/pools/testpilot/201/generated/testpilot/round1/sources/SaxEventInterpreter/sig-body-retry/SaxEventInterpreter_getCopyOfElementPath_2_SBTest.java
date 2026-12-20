package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a minimal interpreter with a dummy context
        // and register NOP actions for the element names we will use.
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // SaxEventInterpreter has a constructor that only needs a Context.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // Register dummy actions directly via the interpreter's ActionMap.
        interpreter.getActionMap().put("parent", new NOPAction());
        interpreter.getActionMap().put("child", new NOPAction());

        // ------------------------------------------------------------
        // Act – feed a single start event ("parent") to the interpreter.
        // ------------------------------------------------------------
        interpreter.addEvent(new StartEvent(new ElementPath(),
                                            "parent",
                                            null,
                                            null,
                                            null,
                                            null));

        // ------------------------------------------------------------
        // Capture the first copy of the element path.
        // ------------------------------------------------------------
        ElementPath copyAfterParent = interpreter.getCopyOfElementPath();

        // Verify that the copy reflects exactly one element: "parent".
        assertEquals("Path should contain a single element after first start event",
                     "parent", copyAfterParent.toString());

        // ------------------------------------------------------------
        // Act – feed a second start event ("child") to the interpreter.
        // ------------------------------------------------------------
        interpreter.addEvent(new StartEvent(new ElementPath(),
                                            "child",
                                            null,
                                            null,
                                            null,
                                            null));

        // ------------------------------------------------------------
        // Capture the second copy of the element path.
        // ------------------------------------------------------------
        ElementPath copyAfterChild = interpreter.getCopyOfElementPath();

        // Verify that the second copy now contains both elements.
        assertEquals("Path should contain two elements after second start event",
                     "parent/child", copyAfterChild.toString());

        // ------------------------------------------------------------
        // Assert – the first copy must remain unchanged, proving that
        // getCopyOfElementPath() returns a true duplicate, not a reference.
        // ------------------------------------------------------------
        assertEquals("First copy must stay unchanged after interpreter state changes",
                     "parent", copyAfterParent.toString());

        // Also ensure the two copies are distinct objects.
        assertNotSame("Returned copies must be different instances",
                      copyAfterParent, copyAfterChild);
    }
}
