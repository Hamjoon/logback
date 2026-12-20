package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#add(StatusListener)}.
 */
public class BasicStatusManager_add_6_STest {

    @Test
    public void testAdd() {
        // Arrange: create a manager and pre‑populate it with a status
        BasicStatusManager manager = new BasicStatusManager();
        Status preExistingStatus = new InfoStatus("pre‑existing status", manager);
        manager.add(preExistingStatus);

        // Create a mock listener
        StatusListener listener = Mockito.mock(StatusListener.class);

        // Act: add the listener for the first time
        boolean firstAddResult = manager.add(listener);

        // Assert: the listener was added and received the pre‑existing status
        assertTrue("First add should return true", firstAddResult);
        Mockito.verify(listener, Mockito.times(1)).add(preExistingStatus);

        // Act: attempt to add the same listener again
        boolean secondAddResult = manager.add(listener);

        // Assert: the second add should return false and no extra notifications should occur
        assertFalse("Second add of the same listener should return false", secondAddResult);
        Mockito.verify(listener, Mockito.times(1)).add(preExistingStatus);
    }
}
