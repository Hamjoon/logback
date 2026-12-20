package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BasicStatusManager_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a manager and two listeners
        BasicStatusManager manager = new BasicStatusManager();
        StatusListener listener1 = Mockito.mock(StatusListener.class);
        StatusListener listener2 = new OnConsoleStatusListener();

        // Act: add both listeners
        manager.add(listener1);
        manager.add(listener2);

        // Verify both listeners are present
        assertEquals(2, manager.getCopyOfStatusListenerList().size());

        // Act: remove the first listener
        manager.remove(listener1);

        // Assert: only the second listener remains
        assertEquals(1, manager.getCopyOfStatusListenerList().size());
        assertThat(manager.getCopyOfStatusListenerList(), Matchers.contains(listener2));

        // Act: remove the second listener
        manager.remove(listener2);

        // Assert: the list is now empty
        assertTrue(manager.getCopyOfStatusListenerList().isEmpty());
    }
}
