package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrivialStatusListener_isStarted_4_STest {

    @Test
    public void testIsStarted() {
        // Create a new listener – it should not be started yet.
        TrivialStatusListener listener = new TrivialStatusListener();
        assertThat("Initially the listener must not be started", listener.isStarted(), is(false));

        // Start the listener and verify the state changes to started.
        listener.start();
        assertThat("After start() the listener must be started", listener.isStarted(), is(true));

        // Stop the listener and verify the state reverts to not started.
        listener.stop();
        assertThat("After stop() the listener must not be started", listener.isStarted(), is(false));
    }
}
