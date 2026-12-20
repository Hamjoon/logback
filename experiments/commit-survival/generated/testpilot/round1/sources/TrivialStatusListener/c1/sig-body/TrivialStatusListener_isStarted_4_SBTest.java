package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TrivialStatusListener_isStarted_4_SBTest {

    @Test
    public void testIsStarted() {
        // Create a new listener – it should not be started yet.
        TrivialStatusListener listener = new TrivialStatusListener();
        assertThat("Listener should be initially not started", listener.isStarted(),
                Matchers.is(false));

        // Start the listener via the LifeCycle contract and verify the state.
        ((LifeCycle) listener).start();
        assertThat("Listener should be started after calling start()", listener.isStarted(),
                Matchers.is(true));

        // Stop the listener and verify that it reports not started again.
        ((LifeCycle) listener).stop();
        assertThat("Listener should be not started after calling stop()", listener.isStarted(),
                Matchers.is(false));
    }
}
