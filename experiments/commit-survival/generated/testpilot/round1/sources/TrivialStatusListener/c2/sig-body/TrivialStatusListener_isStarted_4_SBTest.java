package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TrivialStatusListener#isStarted()}.
 */
public class TrivialStatusListener_isStarted_4_SBTest {

    @Test
    public void testIsStarted() {
        // Arrange: create a new listener (it should be not started initially)
        TrivialStatusListener listener = new TrivialStatusListener();

        // Act & Assert: verify initial state
        assertFalse("Listener should not be started before start() is called", listener.isStarted());

        // Act: start the listener
        listener.start();

        // Assert: verify that it reports started
        assertTrue("Listener should be started after start() is called", listener.isStarted());

        // Act: stop the listener
        listener.stop();

        // Assert: verify that it reports not started again
        assertFalse("Listener should not be started after stop() is called", listener.isStarted());
    }
}
