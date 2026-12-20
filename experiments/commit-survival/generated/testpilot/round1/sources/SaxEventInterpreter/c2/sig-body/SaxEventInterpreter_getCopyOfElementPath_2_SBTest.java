package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getCopyOfElementPath()}.
 */
public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() {
        // Arrange – create a mock Context and a fresh interpreter
        Context context = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // The path should be empty initially
        assertEquals(0, interpreter.getCopyOfElementPath().size());

        // Act – push a root element onto the path
        interpreter.addEvent(new StartEvent("root", null, null, new NOPAction()));
        // Verify the copy reflects the current path
        ElementPath copyAfterRoot = interpreter.getCopyOfElementPath();
        assertEquals(1, copyAfterRoot.size());
        assertEquals("root", copyAfterRoot.get(0));

        // Act – push a child element onto the path
        interpreter.addEvent(new StartEvent("child", null, null, new NOPAction()));
        ElementPath copyAfterChild = interpreter.getCopyOfElementPath();
        assertEquals(2, copyAfterChild.size());
        assertEquals("root", copyAfterChild.get(0));
        assertEquals("child", copyAfterChild.get(1));

        // The earlier copy must remain unchanged (prove it is a true copy)
        assertEquals(1, copyAfterRoot.size());
        assertEquals("root", copyAfterRoot.get(0));

        // Each call must return a distinct object
        assertNotSame(copyAfterRoot, copyAfterChild);
        assertNotSame(copyAfterChild, interpreter.getCopyOfElementPath());

        // Act – pop the elements off the stack
        interpreter.addEvent(new EndEvent("child"));
        interpreter.addEvent(new EndEvent("root"));
        ElementPath copyAfterPop = interpreter.getCopyOfElementPath();
        assertEquals(0, copyAfterPop.size());

        // Ensure previously obtained copies are still intact
        assertEquals(2, copyAfterChild.size());
        assertEquals("root", copyAfterChild.get(0));
        assertEquals("child", copyAfterChild.get(1));
    }
}
