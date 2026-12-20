package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TrivialStatusListener_isStarted_4_SBTest {

    @Test
    public void testIsStarted() {
        // Arrange: create a new listener (should be not started)
        TrivialStatusListener listener = new TrivialStatusListener();

        // Assert: initially not started
        assertThat("Listener should be not started initially", listener.isStarted(), is(false));

        // Act: start the listener
        listener.start();

        // Assert: now it should be started
        assertThat("Listener should be started after start()", listener.isStarted(), is(true));

        // Act: stop the listener
        listener.stop();

        // Assert: after stop it should be not started again
        assertThat("Listener should be not started after stop()", listener.isStarted(), is(false));
    }
}
