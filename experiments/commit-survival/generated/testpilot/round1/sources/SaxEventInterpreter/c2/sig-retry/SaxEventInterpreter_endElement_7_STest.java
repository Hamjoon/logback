package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SaxEventInterpreter_endElement_7_STest {

    @Test
    public void testEndElement() {
        // ------------------------------------------------------------
        // Arrange – create the interpreter with the required constructor args
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // The interpreter needs a RuleStore, an ElementPath and an event list.
        // For this test simple mock / empty instances are sufficient.
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = new ElementPath();               // default (empty) path
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, elementPath, eventList);

        // ------------------------------------------------------------
        // Arrange – push a mock Action onto the interpreter's object stack
        // ------------------------------------------------------------
        Action mockAction = Mockito.mock(Action.class);
        // The object stack lives inside the InterpretationContext.
        interpreter.getInterpretationContext().getObjectStack().push(mockAction);

        // ------------------------------------------------------------
        // Arrange – create an EndEvent (the constructor requires 4 args)
        // ------------------------------------------------------------
        String elementName = "sampleElement";
        EndEvent endEvent = new EndEvent(elementName, null, null, null);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        interpreter.endElement(endEvent);

        // ------------------------------------------------------------
        // Assert – the Action's end method was called with the correct arguments
        // ------------------------------------------------------------
        ArgumentCaptor<InterpretationContext> icCaptor = ArgumentCaptor.forClass(InterpretationContext.class);
        Mockito.verify(mockAction).end(icCaptor.capture(), Mockito.eq(elementName));

        // The InterpretationContext passed to the Action should be the same one
        // that the interpreter uses.
        assertSame("InterpretationContext passed to Action should be the interpreter's context",
                interpreter.getInterpretationContext(), icCaptor.getValue());

        // ------------------------------------------------------------
        // Assert – the object stack should be empty after endElement
        // ------------------------------------------------------------
        assertThat("Object stack should be empty after endElement",
                interpreter.getInterpretationContext().getObjectStack(),
                is(empty()));

        // ------------------------------------------------------------
        // Assert – no error/status should have been recorded
        // ------------------------------------------------------------
        StatusManager sm = interpreter.getInterpretationContext().getStatusManager();
        assertThat("Interpreter should not have recorded any status messages",
                sm.getCopyOfStatusList(),
                is(empty()));
    }
}
