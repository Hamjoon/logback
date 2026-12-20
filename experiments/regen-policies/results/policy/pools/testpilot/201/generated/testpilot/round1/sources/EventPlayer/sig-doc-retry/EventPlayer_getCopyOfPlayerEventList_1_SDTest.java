package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link EventPlayer#getCopyOfPlayerEventList()}.
 */
public class EventPlayer_getCopyOfPlayerEventList_1_SDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange: create an EventPlayer with a mock interpreter and an empty backing list,
        // then add a couple of mock events
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        List<SaxEvent> backingList = new ArrayList<>();
        EventPlayer player = new EventPlayer(interpreter, backingList);

        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);

        player.addEvent(e1);
        player.addEvent(e2);

        // Act: obtain a copy of the internal event list
        List<SaxEvent> copy1 = player.getCopyOfPlayerEventList();

        // Assert: the copy contains exactly the events that were added, in order
        assertEquals(2, copy1.size());
        assertThat(copy1, contains(e1, e2));

        // Act: add another event to the player and obtain a new copy
        player.addEvent(e3);
        List<SaxEvent> copy2 = player.getCopyOfPlayerEventList();

        // Assert: the new copy reflects the additional event
        assertEquals(3, copy2.size());
        assertThat(copy2, contains(e1, e2, e3));

        // Verify that the first copy has not changed (i.e., it is a true copy, not a reference)
        assertEquals(2, copy1.size());
        assertThat(copy1, contains(e1, e2));
    }
}
