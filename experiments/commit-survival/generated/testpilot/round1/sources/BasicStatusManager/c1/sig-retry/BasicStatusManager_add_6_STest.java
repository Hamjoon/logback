package ch.qos.logback.core;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;   // concrete Status implementation
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link BasicStatusManager#add(StatusListener)} and the
 * {@link BasicStatusManager#add(Status)} notification mechanism.
 */
public class BasicStatusManager_add_6_STest {

    @Test
    public void testAdd() {
        // Create the manager under test
        BasicStatusManager manager = new BasicStatusManager();

        // Mock a StatusListener
        StatusListener listener = Mockito.mock(StatusListener.class);

        // First addition should succeed
        boolean firstAddResult = manager.add(listener);
        assertTrue("First addition of listener should return true", firstAddResult);

        // Adding the same listener again should be ignored and return false
        boolean secondAddResult = manager.add(listener);
        assertFalse("Second addition of the same listener should return false", secondAddResult);

        // Create a concrete Status instance (ErrorStatus is a concrete subclass of Status)
        Status status = new ErrorStatus("test message", null);

        // Add the status to the manager – the registered listener should be notified exactly once
        manager.add(status);

        // Verify that the mock listener received the status exactly once via addStatusEvent
        Mockito.verify(listener, Mockito.times(1)).addStatusEvent(status);
    }
}
