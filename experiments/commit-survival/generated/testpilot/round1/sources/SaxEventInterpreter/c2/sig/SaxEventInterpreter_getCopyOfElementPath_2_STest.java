package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_STest {

    @Test
    public void testGetCopyOfElementPath() {
        // -----------------------------------------------------------------
        // Arrange – create a minimal interpreter and feed it a couple of
        // start‑events so that the internal ElementPath contains two elements.
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // first element: <root>
        SaxEvent rootStart = new StartEvent("root", null, null);
        interpreter.addEvent(rootStart);

        // second element: <child>
        SaxEvent childStart = new StartEvent("child", null, null);
        interpreter.addEvent(childStart);

        // -----------------------------------------------------------------
        // Act – obtain a copy of the current element path.
        // -----------------------------------------------------------------
        ElementPath copy1 = interpreter.getCopyOfElementPath();

        // -----------------------------------------------------------------
        // Assert – the copy reflects the interpreter's state.
        // -----------------------------------------------------------------
        assertNotNull("Copy of element path must not be null", copy1);
        assertEquals("Element path should contain two elements", 2, copy1.size());
        assertEquals("First element should be 'root'", "root", copy1.get(0));
        assertEquals("Second element should be 'child'", "child", copy1.get(1));

        // -----------------------------------------------------------------
        // Mutate the returned copy and verify that the interpreter's internal
        // state is *not* affected (i.e. the copy is independent).
        // -----------------------------------------------------------------
        copy1.remove(1); // remove "child" from the copy

        // Obtain a fresh copy from the interpreter.
        ElementPath copy2 = interpreter.getCopyOfElementPath();

        // The interpreter must still report both elements.
        assertEquals("After mutating the first copy, interpreter should still have two elements",
                2, copy2.size());
        assertEquals("First element should still be 'root'", "root", copy2.get(0));
        assertEquals("Second element should still be 'child'", "child", copy2.get(1));
    }
}
