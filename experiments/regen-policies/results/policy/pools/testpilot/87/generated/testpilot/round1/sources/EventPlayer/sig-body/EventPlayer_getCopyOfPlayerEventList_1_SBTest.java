package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create a player and record a few events
        EventPlayer player = new EventPlayer();

        StartEvent start = new StartEvent("root", null, null);
        BodyEvent body = new BodyEvent("some text");
        EndEvent end = new EndEvent("root", null);

        player.addEvent(start);
        player.addEvent(body);
        player.addEvent(end);

        // Act – obtain a copy of the internal event list
        List<SaxEvent> copy1 = player.getCopyOfPlayerEventList();

        // Assert – the copy is not null and contains the expected events in order
        assertNotNull("The returned list must not be null", copy1);
        assertEquals("The list should contain three events", 3, copy1.size());
        assertSame("First element must be the start event", start, copy1.get(0));
        assertSame("Second element must be the body event", body, copy1.get(1));
        assertSame("Third element must be the end event", end, copy1.get(2));

        // The method must return a new list each time (i.e., a copy, not the original)
        List<SaxEvent> copy2 = player.getCopyOfPlayerEventList();
        assertNotSame("Two calls must return different list instances", copy1, copy2);

        // Modifying the returned list must not affect the player's internal list
        copy1.clear();
        assertEquals("Cleared copy should be empty", 0, copy1.size());

        List<SaxEvent> afterModification = player.getCopyOfPlayerEventList();
        assertEquals("Player's internal list must remain unchanged", 3, afterModification.size());
        assertSame("First element after modification must still be the start event", start, afterModification.get(0));
        assertSame("Second element after modification must still be the body event", body, afterModification.get(1));
        assertSame("Third element after modification must still be the end event", end, afterModification.get(2));
    }
}
