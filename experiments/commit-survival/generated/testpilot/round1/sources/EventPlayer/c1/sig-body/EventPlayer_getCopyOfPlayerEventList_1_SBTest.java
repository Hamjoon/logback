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
        // Arrange – create an EventPlayer and populate it with a few events
        EventPlayer player = new EventPlayer();

        StartEvent start = new StartEvent("root");
        BodyEvent body = new BodyEvent("some text");
        EndEvent end = new EndEvent("root");

        player.addEvent(start);
        player.addEvent(body);
        player.addEvent(end);

        // Act – obtain a copy of the internal event list
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Assert – the copy contains the same elements in the same order
        assertEquals("Copy should contain three events", 3, copy.size());
        assertSame("First element should be the same object added", start, copy.get(0));
        assertSame("Second element should be the same object added", body, copy.get(1));
        assertSame("Third element should be the same object added", end, copy.get(2));

        // Assert – the returned list is a new list, not the internal list
        assertNotSame("Returned list must be a new instance", copy, player.getCopyOfPlayerEventList());

        // Modify the copy and verify that the original list inside EventPlayer is unchanged
        copy.remove(0);
        List<SaxEvent> afterModification = player.getCopyOfPlayerEventList();
        assertEquals("Original list inside EventPlayer must remain unchanged after modifying the copy",
                3, afterModification.size());
        assertSame("First element of original list must still be the start event",
                start, afterModification.get(0));
    }
}
