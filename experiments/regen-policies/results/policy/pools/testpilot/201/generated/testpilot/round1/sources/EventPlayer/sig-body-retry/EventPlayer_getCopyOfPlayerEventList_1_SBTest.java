package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link EventPlayer#getCopyOfPlayerEventList()}.
 * The test verifies that the returned list is a shallow copy of the internal
 * event list, that it reflects the events added to the player, and that
 * modifications to the returned list do not affect the player's internal state.
 */
public class EventPlayer_getCopyOfPlayerEventList_1_SBTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange: create a mock interpreter and an empty internal list,
        // then construct the EventPlayer with those.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        List<SaxEvent> internalList = new ArrayList<>();
        EventPlayer player = new EventPlayer(interpreter, internalList);

        // Add two mock SaxEvent instances directly to the internal list.
        SaxEvent event1 = Mockito.mock(SaxEvent.class);
        SaxEvent event2 = Mockito.mock(SaxEvent.class);
        internalList.add(event1);
        internalList.add(event2);

        // Act: obtain a copy of the internal event list.
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Assert: the copy contains exactly the events that were added, in order.
        assertThat(copy, Matchers.contains(event1, event2));

        // The copy must be a new list instance (not the internal list itself).
        assertNotSame("Returned list should be a new instance", copy,
                player.getCopyOfPlayerEventList());

        // Mutate the returned list and verify that the player's internal list is unchanged.
        assertTrue("Removal from the copy should succeed", copy.remove(event1));

        // Obtain a fresh copy after mutation.
        List<SaxEvent> copyAfterMutation = player.getCopyOfPlayerEventList();

        // The original list inside the player should still contain both events.
        assertThat(copyAfterMutation, Matchers.contains(event1, event2));
    }
}
