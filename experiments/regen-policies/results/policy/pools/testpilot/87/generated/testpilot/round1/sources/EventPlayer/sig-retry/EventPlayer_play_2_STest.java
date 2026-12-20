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

public class EventPlayer_play_2_STest {

    @Test
    public void testPlay() {
        // Arrange – create a mock interpreter and a sequence of mock events
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);

        SaxEvent startEvent = Mockito.mock(StartEvent.class);
        SaxEvent bodyEvent = Mockito.mock(BodyEvent.class);
        SaxEvent endEvent = Mockito.mock(EndEvent.class);

        List<SaxEvent> eventList = new ArrayList<>();
        eventList.add(startEvent);
        eventList.add(bodyEvent);
        eventList.add(endEvent);

        // EventPlayer has a public constructor that accepts the event list and the interpreter
        EventPlayer player = new EventPlayer(eventList, interpreter);

        // Act – invoke the method under test
        player.play();

        // Assert – each event must have been asked to play with the same interpreter
        Mockito.verify(startEvent).play(interpreter);
        Mockito.verify(bodyEvent).play(interpreter);
        Mockito.verify(endEvent).play(interpreter);

        // Additionally verify that the events were played in the exact order they appear in the list
        InOrder inOrder = Mockito.inOrder(startEvent, bodyEvent, endEvent);
        inOrder.verify(startEvent).play(interpreter);
        inOrder.verify(bodyEvent).play(interpreter);
        inOrder.verify(endEvent).play(interpreter);
    }
}
