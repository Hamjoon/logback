package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_play_2_SBTest {

    @Test
    public void testPlay() throws Exception {
        // Mock the interpreter that will receive callbacks from EventPlayer
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Mock the SaxEvent instances
        StartEvent startEvent = Mockito.mock(StartEvent.class);
        BodyEvent bodyEvent = Mockito.mock(BodyEvent.class);
        EndEvent endEvent = Mockito.mock(EndEvent.class);

        // Assemble the event list in the order that play() should process them
        List<SaxEvent> events = new ArrayList<>();
        events.add(startEvent);
        events.add(bodyEvent);
        events.add(endEvent);

        // Create the EventPlayer with the mocked interpreter and event list
        EventPlayer player = new EventPlayer(mockInterpreter, events);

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
