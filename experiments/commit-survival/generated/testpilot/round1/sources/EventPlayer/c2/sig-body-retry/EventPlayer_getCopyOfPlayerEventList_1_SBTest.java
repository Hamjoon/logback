package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link EventPlayer#getCopyOfPlayerEventList()}.
 */
public class EventPlayer_getCopyOfPlayerEventList_1_SBTest {

    @Test
    public void testGetCopyOfPlayerEventList() throws Exception {
        // Arrange: create an EventPlayer with a mock interpreter and an empty internal list.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        List<SaxEvent> initialList = new ArrayList<>();
        EventPlayer player = new EventPlayer(interpreter, initialList);

        // Create two mock SaxEvent instances.
        SaxEvent event1 = Mockito.mock(SaxEvent.class);
        SaxEvent event2 = Mockito.mock(SaxEvent.class);

        // The internal list is private; use reflection to populate it.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> internalList = (List<SaxEvent>) saxEventsField.get(player);
        internalList.add(event1);
        internalList.add(event2);

        // Act: obtain a copy of the internal list.
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Assert: the copy contains exactly the two events in the same order.
        assertEquals(2, copy.size());
        assertThat(copy, contains(event1, event2));

        // Modify the returned copy and verify that the internal list remains unchanged.
        copy.clear();

        List<SaxEvent> copyAfterModification = player.getCopyOfPlayerEventList();
        assertEquals(2, copyAfterModification.size());
        assertThat(copyAfterModification, contains(event1, event2));
    }
}
