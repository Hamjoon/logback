package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class EventPlayer_getCopyOfPlayerEventList_1_STest {

    @Test
    public void testGetCopyOfPlayerEventList() {
        // Arrange – create an EventPlayer and populate it with mock SaxEvents
        EventPlayer player = new EventPlayer();

        SaxEvent e1 = mock(SaxEvent.class);
        SaxEvent e2 = mock(SaxEvent.class);
        SaxEvent e3 = mock(SaxEvent.class);

        // The EventPlayer API used by Joran to record events is addEvent(...)
        player.addEvent(e1);
        player.addEvent(e2);
        player.addEvent(e3);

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
