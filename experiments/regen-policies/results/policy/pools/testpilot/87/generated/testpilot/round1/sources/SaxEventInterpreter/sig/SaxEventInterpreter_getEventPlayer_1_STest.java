package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_STest {

    @Test
    public void testGetEventPlayer() throws Exception {
        // Create the interpreter (no context needed for this test)
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Add a couple of events so that the EventPlayer has something to hold
        StartEvent start = new StartEvent("testElement", new NOPAction());
        EndEvent end = new EndEvent("testElement");
        interpreter.addEvent(start);
        interpreter.addEvent(end);

        // Retrieve the EventPlayer
        SaxEventInterpreter.EventPlayer player = interpreter.getEventPlayer();

        // Basic sanity checks
        assertNotNull("EventPlayer should not be null", player);
        assertTrue("Returned object must be an instance of SaxEventInterpreter.EventPlayer",
                player instanceof SaxEventInterpreter.EventPlayer);

        // Use reflection to inspect the internal event list of the EventPlayer
        Field eventListField = player.getClass().getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(player);

        // Verify that the EventPlayer captured the same events that were added to the interpreter
        assertEquals("EventPlayer should contain the same number of events as added to the interpreter",
                2, eventList.size());
        assertSame("First event should be the StartEvent added earlier", start, eventList.get(0));
        assertSame("Second event should be the EndEvent added earlier", end, eventList.get(1));
    }
}
