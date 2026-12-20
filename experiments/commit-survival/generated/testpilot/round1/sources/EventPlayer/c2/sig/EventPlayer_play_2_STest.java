package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.mockito.Mockito.*;

public class EventPlayer_play_2_STest {

    @Test
    public void testPlay() {
        // Arrange: create a mock interpreter and three mock events
        JoranInterpreter interpreter = mock(JoranInterpreter.class);
        SaxEvent startEvent = mock(SaxEvent.class);
        SaxEvent bodyEvent = mock(SaxEvent.class);
        SaxEvent endEvent   = mock(SaxEvent.class);

        // The EventPlayer expects a list of events in the order they should be played
        List<SaxEvent> events = Arrays.asList(startEvent, bodyEvent, endEvent);
        EventPlayer player = new EventPlayer(events, interpreter);

        // Act: invoke the method under test
        player.play();

        // Assert: each event's play method must have been called exactly once with the interpreter
        verify(startEvent, times(1)).play(interpreter);
        verify(bodyEvent,  times(1)).play(interpreter);
        verify(endEvent,   times(1)).play(interpreter);

        // No other interactions should have occurred
        verifyNoMoreInteractions(startEvent, bodyEvent, endEvent, interpreter);
    }
}
