package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBDTest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create a mock interpreter and a list with three mock SaxEvent instances
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        SaxEvent event1 = Mockito.mock(SaxEvent.class);
        SaxEvent event2 = Mockito.mock(SaxEvent.class);
        SaxEvent event3 = Mockito.mock(SaxEvent.class);

        List<SaxEvent> initialEvents = new ArrayList<>();
        initialEvents.add(event1);
        initialEvents.add(event2);
        initialEvents.add(event3);

        // The EventPlayer constructor requires the interpreter and the initial event list
        EventPlayer player = new EventPlayer(interpreter, initialEvents);

        // Retrieve a copy of the internal list
        List<SaxEvent> firstCopy = player.getCopyOfPlayerEventList();

        // Assert – the copy contains exactly the events in the order they were added
        assertThat(firstCopy, contains(event1, event2, event3));

        // The returned list must be a new object (not the internal list itself)
        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();
        assertNotSame("Each call should return a new list instance", firstCopy, secondCopy);

        // Modify the first copy and verify that the player's internal list is unaffected
        firstCopy.remove(0); // remove event1 from the copy

        List<SaxEvent> afterModificationCopy = player.getCopyOfPlayerEventList();
        // The internal list should still contain all three events
        assertThat(afterModificationCopy, contains(event1, event2, event3));
    }
}
