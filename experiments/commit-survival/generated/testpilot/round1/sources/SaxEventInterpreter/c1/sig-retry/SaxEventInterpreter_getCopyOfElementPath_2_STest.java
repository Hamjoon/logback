package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_STest {

    @Test
    public void testGetCopyOfElementPath() {
        // Arrange – create a SaxEventInterpreter with a dummy context and a NOP action
        Context context = new ContextBase();

        // SaxEventInterpreter now requires a RuleStore, an initial ElementPath and a list of SaxEvents
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, eventList);
        interpreter.setAction(new NOPAction()); // the interpreter needs an Action; NOPAction is fine

        // Act – feed a couple of start events so the internal element path becomes ["a", "b"]
        interpreter.interpret(new StartEvent(new ElementPath(), "", "a", "a", null, null));
        interpreter.interpret(new StartEvent(new ElementPath(), "", "b", "b", null, null));

        // Capture a copy of the element path at this point
        ElementPath copyBefore = interpreter.getCopyOfElementPath();

        // Verify that the copy reflects the current path
        assertEquals(Arrays.asList("a", "b"), copyBefore.getElementPath());

        // Act – interpret an end event that should pop "b" from the internal path
        interpreter.interpret(new EndEvent("", "b", "b", null));

        // Capture a second copy after the pop
        ElementPath copyAfter = interpreter.getCopyOfElementPath();

        // Verify that the second copy reflects the updated path
        assertEquals(Arrays.asList("a"), copyAfter.getElementPath());

        // Verify that the first copy is unchanged (i.e., getCopyOfElementPath returns a true copy)
        assertEquals(Arrays.asList("a", "b"), copyBefore.getElementPath());
    }
}
