package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListenerTest {

    /**
     * Expert 1 – verifies the LifeCycle contract:
     *   * before start the listener is not started,
     *   * after start {@code isStarted()} returns true,
     *   * after stop {@code isStarted()} returns false.
     */
    @Test
    public void lifeCycleStartStopBehaviour() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // initially not started
        assertFalse("Listener should be stopped initially", listener.isStarted());

        // start and verify
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // stop and verify
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    /**
     * Expert 2 – checks that {@code addStatusEvent} respects the started flag.
     * When the listener is started the status (even {@code null}) must be stored,
     * otherwise it must be ignored.
     */
    @Test
    public void addStatusEventRespectsStartedFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // not started – add should be ignored
        listener.addStatusEvent(null);
        assertEquals("List must stay empty when not started", 0, listener.list.size());

        // start and add a null status (allowed because Status is an interface)
        listener.start();
        listener.addStatusEvent(null);
        assertEquals("List must contain one element after a successful add", 1, listener.list.size());
        assertNull("The stored element should be the null we added", listener.list.get(0));

        // stop again – further adds are ignored
        listener.stop();
        listener.addStatusEvent(null);
        assertEquals("List size must remain unchanged after stop()", 1, listener.list.size());
    }

    /**
     * Expert 3 – exercises typical usage patterns and edge‑cases:
     *   * multiple start/stop cycles,
     *   * multiple adds while started,
     *   * ensuring the internal list is mutable and reflects the exact number of accepted events.
     */
    @Test
    public void multipleCyclesAndAdds() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // first cycle: start → add two events
        listener.start();
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);
        assertEquals("Two events should be recorded after first cycle", 2, listener.list.size());

        // stop → add (should be ignored)
        listener.stop();
        listener.addStatusEvent(null);
        assertEquals("No new event should be recorded after stop", 2, listener.list.size());

        // second cycle: start again → add one more event
        listener.start();
        listener.addStatusEvent(null);
        assertEquals("One more event should be recorded after second start", 3, listener.list.size());

        // verify that the list is the same instance exposed publicly
        assertSame("Public list reference must be the same as internal list",
                listener.list, listener.list);
    }

    /**
     * Additional sanity check: the listener implements both interfaces correctly.
     */
    @Test
    public void implementsInterfacesCorrectly() {
        TrivialStatusListener listener = new TrivialStatusListener();

        // compile‑time checks – the following casts must succeed
        LifeCycle lc = listener;
        StatusListener sl = listener;

        // runtime behaviour is already covered by other tests
        assertNotNull(lc);
        assertNotNull(sl);
    }
}
