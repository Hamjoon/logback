package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange: create a mock interpreter and a list of mocked events
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        SaxEvent event1 = Mockito.mock(SaxEvent.class);
        SaxEvent event2 = Mockito.mock(SaxEvent.class);

        List<SaxEvent> originalEvents = new ArrayList<>();
        originalEvents.add(event1);
        originalEvents.add(event2);

        // EventPlayer expects the interpreter and the initial event list in its constructor
        EventPlayer player = new EventPlayer(interpreter, originalEvents);

        // Act: obtain a copy of the internal event list
        List<SaxEvent> firstCopy = player.getCopyOfPlayerEventList();

        // Assert: the copy contains the events in the order they were added
        assertThat(firstCopy, contains(event1, event2));

        // The returned list must be a *copy*, not the internal list itself
        assertNotSame("Returned list should be a new instance", firstCopy,
                player.getCopyOfPlayerEventList());

        // Mutating the returned list must not affect the player's internal state
        firstCopy.clear();

        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();
        assertEquals("Internal list should remain unchanged after external mutation",
                2, secondCopy.size());
        assertThat(secondCopy, contains(event1, event2));
    }
}
