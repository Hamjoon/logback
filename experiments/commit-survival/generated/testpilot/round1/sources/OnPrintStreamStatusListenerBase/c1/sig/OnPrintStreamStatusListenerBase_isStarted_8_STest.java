package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#isStarted()}.
 */
public class OnPrintStreamStatusListenerBase_isStarted_8_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected java.io.PrintStream getPrintStream() {
                // Simple implementation returning System.out; the actual stream is irrelevant for this test.
                return System.out;
            }
        };

        // Initially the listener must not be started.
        assertFalse("Listener should be not started before start()", listener.isStarted());
        assertThat(listener.isStarted(), Matchers.is(false));

        // After start() it must report started.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());
        assertThat(listener.isStarted(), Matchers.is(true));

        // Starting again must leave the state unchanged (still started).
        listener.start();
        assertTrue("Listener should remain started after a second start()", listener.isStarted());

        // After stop() it must report not started.
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());
        assertThat(listener.isStarted(), Matchers.is(false));

        // Stopping again must keep the state as not started.
        listener.stop();
        assertFalse("Listener should remain not started after a second stop()", listener.isStarted());
    }
}
