// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_isStarted_4_STest {

    @Test
    public void testIsStarted() {
        // Create a new listener – it should be not started initially.
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should not be started before start()", listener.isStarted());

        // Start the listener via the LifeCycle contract and verify the state.
        ((LifeCycle) listener).start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Stop the listener and verify that it reports not started again.
        ((LifeCycle) listener).stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }
}
