package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionMap;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a minimal interpreter with a dummy context and
        // an ActionMap that contains NOP actions for the element names we
        // will use in the test.
        // ------------------------------------------------------------
        Context context = new ContextBase();
        ActionMap actionMap = new ActionMap();
        actionMap.put("parent", new NOPAction());
        actionMap.put("child", new NOPAction());

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, actionMap);

        // ------------------------------------------------------------
        // Act – feed a single start event ("parent") to the interpreter.
        // ------------------------------------------------------------
        interpreter.addEvent(new StartEvent("parent", null, null, null, null));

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
        interpreter.addEvent(new StartEvent("child", null, null, null, null));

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
        assertNotSame("Returned copies must be different instances", copyAfterParent, copyAfterChild);
    }
}
