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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventPlayer_play_2_STest {

    @Test
    public void testPlay() {
        // Arrange – create a list of mock SaxEvent objects
        SaxEvent start = Mockito.mock(StartEvent.class);
        SaxEvent body  = Mockito.mock(BodyEvent.class);
        SaxEvent end   = Mockito.mock(EndEvent.class);

        List<SaxEvent> events = new ArrayList<>();
        events.add(start);
        events.add(body);
        events.add(end);

        // Mock the interpreter that EventPlayer will delegate to
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);

        // Create the EventPlayer with the mocked interpreter and events
        EventPlayer player = new EventPlayer(events, interpreter);

        // Act – invoke the method under test
        player.play();

        // Assert – verify that the interpreter received the events in the correct order
        InOrder inOrder = Mockito.inOrder(interpreter);
        inOrder.verify(interpreter).handleEvent(start);
        inOrder.verify(interpreter).handleEvent(body);
        inOrder.verify(interpreter).handleEvent(end);
        // No further interactions should have occurred
        Mockito.verifyNoMoreInteractions(interpreter);
    }
}
