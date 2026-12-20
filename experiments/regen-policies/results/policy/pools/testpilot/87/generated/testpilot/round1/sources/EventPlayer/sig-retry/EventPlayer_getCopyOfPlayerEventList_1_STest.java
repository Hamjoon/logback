package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create a mock interpreter and a backing list that the player will use
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        List<SaxEvent> backingList = new ArrayList<>();

        // Create mock SaxEvents and add them to the backing list (the list the player will see)
        SaxEvent e1 = mock(SaxEvent.class);
        SaxEvent e2 = mock(SaxEvent.class);
        SaxEvent e3 = mock(SaxEvent.class);
        backingList.add(e1);
        backingList.add(e2);
        backingList.add(e3);

        // Construct the EventPlayer with the interpreter and the backing list
        EventPlayer player = new EventPlayer(interpreter, backingList);

        // Act – obtain a copy of the internal event list
        List<SaxEvent> firstCopy = player.getCopyOfPlayerEventList();

        // Assert – the copy contains exactly the events we added, in order
        assertThat(firstCopy, hasSize(3));
        assertThat(firstCopy, contains(e1, e2, e3));

        // Modify the returned list and ensure it does not affect the player's internal state
        firstCopy.clear();

        // Obtain a second copy after the external modification
        List<SaxEvent> secondCopy = player.getCopyOfPlayerEventList();

        // The second copy must still contain the three original events
        assertThat(secondCopy, hasSize(3));
        assertThat(secondCopy, contains(e1, e2, e3));

        // Additionally, verify that the two copies are distinct objects
        assertNotSame(firstCopy, secondCopy);
    }
}
