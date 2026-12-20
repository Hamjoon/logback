package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventPlayer_play_2_SBTest {

    @Test
    public void testPlay() throws Exception {
        // Create a mock interpreter that will receive callbacks from EventPlayer
        Interpreter mockInterpreter = Mockito.mock(Interpreter.class);

        // Create mock SaxEvent instances
        StartEvent startEvent = Mockito.mock(StartEvent.class);
        BodyEvent bodyEvent = Mockito.mock(BodyEvent.class);
        EndEvent endEvent = Mockito.mock(EndEvent.class);

        // Assemble the event list in the order that play() should process them
        List<SaxEvent> events = new ArrayList<>();
        events.add(startEvent);
        events.add(bodyEvent);
        events.add(endEvent);

        // Instantiate EventPlayer and inject the mock interpreter and event list via reflection
        EventPlayer player = new EventPlayer();

        // set interpreter (public setter exists in Logback's EventPlayer)
        player.setInterpreter(mockInterpreter);

        // The saxEvents field is package‑private in the real source; use reflection to be safe
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        saxEventsField.set(player, events);

        // Execute the method under test
        player.play();

        // Verify that the interpreter was called with the correct events in the correct order
        InOrder inOrder = Mockito.inOrder(mockInterpreter);
        inOrder.verify(mockInterpreter).startElement(startEvent);
        inOrder.verify(mockInterpreter).characters(bodyEvent);
        inOrder.verify(mockInterpreter).endElement(endEvent);
        // No other interactions should have occurred
        inOrder.verifyNoMoreInteractions();
    }
}
