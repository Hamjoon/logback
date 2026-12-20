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

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link EventPlayer#getCopyOfPlayerEventList()}.
 */
public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange: create mocks for the interpreter and the events.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        SaxEvent startEvent = Mockito.mock(StartEvent.class);
        SaxEvent bodyEvent = Mockito.mock(BodyEvent.class);
        SaxEvent endEvent = Mockito.mock(EndEvent.class);

        // Build the list that will be supplied to the EventPlayer constructor.
        List<SaxEvent> internalList = new ArrayList<>();
        internalList.add(startEvent);
        internalList.add(bodyEvent);
        internalList.add(endEvent);

        // Create the EventPlayer with the mocked interpreter and the prepared list.
        EventPlayer player = new EventPlayer(interpreter, internalList);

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
