package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionList;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getCopyOfElementPath()}.
 */
public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() {
        // -----------------------------------------------------------------
        // Arrange – create a SaxEventInterpreter with mocked dependencies
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ActionList mockActionList = Mockito.mock(ActionList.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockActionList);

        // -----------------------------------------------------------------
        // Act – feed a couple of start events so the internal elementPath
        //       contains two elements: "root" and "child"
        // -----------------------------------------------------------------
        interpreter.startElement(new StartEvent("root", null));
        interpreter.startElement(new StartEvent("child", null));

        // Obtain a copy of the current element path
        ElementPath copyBeforePop = interpreter.getCopyOfElementPath();

        // -----------------------------------------------------------------
        // Assert – the copy reflects the two‑element path and is a distinct
        //          object from the interpreter's internal path
        // -----------------------------------------------------------------
        assertNotNull(copyBeforePop);
        // toString of ElementPath yields a slash‑separated path, e.g. "root/child"
        assertThat(copyBeforePop.toString(), is("root/child"));
        // The copy must be a different instance than the interpreter's internal one
        ElementPath copyAfterSecondCall = interpreter.getCopyOfElementPath();
        assertNotSame(copyBeforePop, copyAfterSecondCall);

        // -----------------------------------------------------------------
        // Act – now pop the last element by sending an end event
        // -----------------------------------------------------------------
        interpreter.endElement(new EndEvent("child"));

        // Obtain another copy after the pop
        ElementPath copyAfterPop = interpreter.getCopyOfElementPath();

        // -----------------------------------------------------------------
        // Assert – the new copy reflects the shortened path, while the
        //          earlier copy remains unchanged
        // -----------------------------------------------------------------
        assertThat(copyAfterPop.toString(), is("root"));
        // earlier copy still contains both elements
        assertThat(copyBeforePop.toString(), is("root/child"));
        // the two copies are distinct objects
        assertNotSame(copyBeforePop, copyAfterPop);
    }
}
