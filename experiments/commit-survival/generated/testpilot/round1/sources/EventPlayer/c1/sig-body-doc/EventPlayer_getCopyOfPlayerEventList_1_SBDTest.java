package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create an EventPlayer and populate it with a few events
        EventPlayer player = new EventPlayer();

        // Use real event objects (they are simple data holders) – null attributes are acceptable for the test
        StartEvent start = new StartEvent("root", null);
        BodyEvent body = new BodyEvent("some text");
        EndEvent end = new EndEvent("root");

        player.addEvent(start);
        player.addEvent(body);
        player.addEvent(end);

        // Act – obtain a copy of the internal list
        List<SaxEvent> copy1 = player.getCopyOfPlayerEventList();

        // Assert – the copy contains the same elements in the same order
        assertEquals("Copy should contain three events", 3, copy1.size());
        assertSame("First element should be the start event", start, copy1.get(0));
        assertSame("Second element should be the body event", body, copy1.get(1));
        assertSame("Third element should be the end event", end, copy1.get(2));

        // Modify the returned list and ensure the player's internal list is unaffected
        SaxEvent extra = Mockito.mock(SaxEvent.class);
        copy1.add(extra); // this mutates only the copy

        // Retrieve a fresh copy from the player
        List<SaxEvent> copy2 = player.getCopyOfPlayerEventList();

        // The internal list should still have exactly the original three events
        assertEquals("Internal list should remain unchanged after mutating the copy", 3, copy2.size());
        assertSame(start, copy2.get(0));
        assertSame(body, copy2.get(1));
        assertSame(end, copy2.get(2));
    }
}
