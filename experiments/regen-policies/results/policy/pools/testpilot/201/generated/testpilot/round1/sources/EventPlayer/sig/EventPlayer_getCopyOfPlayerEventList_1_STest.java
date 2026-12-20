package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link EventPlayer#getCopyOfPlayerEventList()}.
 */
public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange: create an EventPlayer and add a few mock SaxEvent instances.
        EventPlayer player = new EventPlayer();

        SaxEvent startEvent = Mockito.mock(StartEvent.class);
        SaxEvent bodyEvent = Mockito.mock(BodyEvent.class);
        SaxEvent endEvent = Mockito.mock(EndEvent.class);

        player.addEvent(startEvent);
        player.addEvent(bodyEvent);
        player.addEvent(endEvent);

        // Act: obtain a copy of the internal event list.
        List<SaxEvent> firstCopy = player.getCopyOfPlayerEventList();

        // Assert: the copy contains exactly the events we added, in order.
        assertThat(firstCopy, Matchers.contains(startEvent, bodyEvent, endEvent));
        assertEquals(3, firstCopy.size());

        // Modify the returned list and ensure it does not affect the player's internal list.
        SaxEvent extraEvent = Mockito.mock(SaxEvent.class);
        firstCopy.add(extraEvent);
        assertEquals(4, firstCopy.size()); // the local copy grew

        // Retrieve a new copy and verify the internal list is unchanged.
        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();
        assertEquals(3, secondCopy.size());
        assertThat(secondCopy, Matchers.contains(startEvent, bodyEvent, endEvent));

        // Ensure that each call returns a new list instance (i.e., not the same object).
        assertNotSame(firstCopy, secondCopy);
    }
}
