package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BasicStatusManager#add(StatusListener)}.
 */
public class BasicStatusManager_add_6_STest {

    @Test
    public void testAdd() {
        // Arrange: create a manager and pre‑populate it with a status
        BasicStatusManager manager = new BasicStatusManager();
        Status preExisting = new InfoStatus("pre‑existing message", this);
        manager.add(preExisting);

        // Create a mock listener
        StatusListener listener = Mockito.mock(StatusListener.class);

        // Act: add the listener for the first time
        boolean firstAddResult = manager.add(listener);

        // Assert: the listener was added successfully
        assertTrue("First add should return true", firstAddResult);
        // The listener must have received the pre‑existing status exactly once
        Mockito.verify(listener, Mockito.times(1)).addStatus(preExisting);

        // Act: attempt to add the same listener again
        boolean secondAddResult = manager.add(listener);

        // Assert: the second add should return false (listener already present)
        assertFalse("Second add should return false because listener is already registered", secondAddResult);
        // No additional calls to addStatus should have been made
        Mockito.verifyNoMoreInteractions(listener);
    }
}
