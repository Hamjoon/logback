package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.Interpreter;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.InOrder;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@link EventPlayer#play()} method. The test builds a small
 * {@code List<SaxEvent>} containing a {@code StartEvent}, a {@code BodyEvent}
 * and an {@code EndEvent}. A mock {@link Interpreter} is supplied so that we
 * can verify that the correct interpreter callbacks are invoked in the proper
 * order.
 */
public class EventPlayer_play_2_SBTest {

    @Test
    public void testPlay() {
        // Arrange – create a mock interpreter and mock events
        Interpreter interpreter = Mockito.mock(Interpreter.class);
        StartEvent startEvent = Mockito.mock(StartEvent.class);
        BodyEvent bodyEvent = Mockito.mock(BodyEvent.class);
        EndEvent endEvent = Mockito.mock(EndEvent.class);

        // Build the event list in the order we expect them to be processed
        List<SaxEvent> events = new ArrayList<>();
        events.add(startEvent);
        events.add(bodyEvent);
        events.add(endEvent);

        // Create the EventPlayer with the mocked interpreter and event list
        EventPlayer player = new EventPlayer(events, interpreter);

        // Act – invoke the method under test
        player.play();

        // Assert – verify that interpreter callbacks were invoked in the correct order
        InOrder inOrder = Mockito.inOrder(interpreter);
        inOrder.verify(interpreter).startElement(startEvent);
        inOrder.verify(interpreter).characters(bodyEvent);
        inOrder.verify(interpreter).endElement(endEvent);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(interpreter);
    }
}
