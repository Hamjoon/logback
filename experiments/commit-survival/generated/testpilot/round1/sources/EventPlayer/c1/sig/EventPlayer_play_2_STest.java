package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link EventPlayer#play()}.
 *
 * The test verifies that {@code EventPlayer.play()} iterates over the supplied
 * {@link SaxEvent}s and invokes {@code play(interpreter)} on each of them in
 * the original order.
 */
public class EventPlayer_play_2_STest {

    @Test
    public void testPlay() {
        // Arrange: create a mock interpreter and two mock events
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);
        SaxEvent event1 = Mockito.mock(SaxEvent.class);
        SaxEvent event2 = Mockito.mock(SaxEvent.class);
        SaxEvent event3 = Mockito.mock(SaxEvent.class);

        // Build the event list in a known order
        List<SaxEvent> events = new ArrayList<>();
        events.add(event1);
        events.add(event2);
        events.add(event3);

        // Create the EventPlayer with the mocked interpreter and events
        EventPlayer player = new EventPlayer(events, interpreter);

        // Act: invoke the method under test
        player.play();

        // Assert: each event's play method was called exactly once with the interpreter,
        // and the calls occurred in the same order as the list.
        InOrder inOrder = Mockito.inOrder(event1, event2, event3);
        inOrder.verify(event1).play(interpreter);
        inOrder.verify(event2).play(interpreter);
        inOrder.verify(event3).play(interpreter);

        // No more interactions should have happened
        Mockito.verifyNoMoreInteractions(event1, event2, event3);
        Mockito.verifyNoMoreInteractions(interpreter);
    }
}
