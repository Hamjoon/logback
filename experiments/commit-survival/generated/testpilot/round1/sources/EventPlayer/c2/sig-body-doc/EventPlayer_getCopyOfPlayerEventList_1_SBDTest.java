package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBDTest {

    @Test
    public void testGetCopyOfPlayerEventList() throws Exception {
        // Create the player instance
        EventPlayer player = new EventPlayer();

        // Create three distinct SaxEvent instances (using real classes for clarity)
        SaxEvent start = new StartEvent("root", null);
        SaxEvent body  = new BodyEvent("some text");
        SaxEvent end   = new EndEvent("root");

        // Access the internal list via reflection (the field is package‑private in the real source)
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> internalList = (List<SaxEvent>) saxEventsField.get(player);

        // Populate the internal list
        internalList.add(start);
        internalList.add(body);
        internalList.add(end);

        // Obtain a copy from the method under test
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Verify that the copy contains the same elements in the same order
        assertEquals("Copy should contain three events", 3, copy.size());
        assertSame("First element should be the same instance as added", start, copy.get(0));
        assertSame("Second element should be the same instance as added", body, copy.get(1));
        assertSame("Third element should be the same instance as added", end, copy.get(2));

        // Verify that the returned list is a new object (modifying it must not affect the player)
        assertNotSame("Returned list must be a new list, not the internal one", copy, player.getCopyOfPlayerEventList());

        // Mutate the copy and ensure the player's internal list stays unchanged
        copy.remove(0);
        List<SaxEvent> afterMutation = player.getCopyOfPlayerEventList();
        assertEquals("Player's internal list should still have three elements after copy mutation", 3, afterMutation.size());
        assertSame("First element after mutation should still be the original start event", start, afterMutation.get(0));
    }
}
