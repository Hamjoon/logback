package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link TrivialStatusListener#isStarted()}.
 */
public class TrivialStatusListener_isStarted_4_STest {

    @Test
    public void testIsStarted() {
        // Create a new listener – it should not be started yet.
        TrivialStatusListener listener = new TrivialStatusListener();
        assertThat("Listener should be stopped initially", listener.isStarted(), is(false));

        // Start the listener and verify the state changes to started.
        listener.start();
        assertThat("Listener should be started after start()", listener.isStarted(), is(true));

        // Stop the listener and verify the state reverts to stopped.
        listener.stop();
        assertThat("Listener should be stopped after stop()", listener.isStarted(), is(false));
    }
}
