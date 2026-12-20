package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange: create a player and add a couple of mocked events
        EventPlayer player = new EventPlayer();

        SaxEvent event1 = Mockito.mock(SaxEvent.class);
        SaxEvent event2 = Mockito.mock(SaxEvent.class);

        // EventPlayer provides an addEvent method (used by the Joran engine)
        player.addEvent(event1);
        player.addEvent(event2);

        // Act: obtain a copy of the internal event list
        List<SaxEvent> firstCopy = player.getCopyOfPlayerEventList();

        // Assert: the copy contains the events in the order they were added
        assertThat(firstCopy, contains(event1, event2));

        // The returned list must be a *copy*, not the internal list itself
        assertNotSame("Returned list should be a new instance", firstCopy, player.getCopyOfPlayerEventList());

        // Mutating the returned list must not affect the player's internal state
        firstCopy.clear();

        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();
        assertEquals("Internal list should remain unchanged after external mutation", 2, secondCopy.size());
        assertThat(secondCopy, contains(event1, event2));
    }
}
