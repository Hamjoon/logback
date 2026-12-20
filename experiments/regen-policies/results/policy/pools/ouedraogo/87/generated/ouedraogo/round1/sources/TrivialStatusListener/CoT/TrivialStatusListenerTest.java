package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link TrivialStatusListener}.
 *
 * The public API of {@code TrivialStatusListener} is:
 * <ul>
 *   <li>void {@link #addStatusEvent(Status)} (Status status)</li>
 *   <li>void {@link #start} ()</li>
 *   <li>void {@link #stop} ()</li>
 *   <li>boolean {@link #isStarted} ()</li>
 *   <li>public List&lt;Status&gt; {@link #list}</li>
 * </ul>
 *
 * The tests below cover the basic contract of each method, as well as
 * edge‑case scenarios such as invoking {@code addStatusEvent} when the
 * listener is not started, calling {@code start} or {@code stop} multiple
 * times, and ensuring the internal {@code list} behaves as expected.
 */
public class TrivialStatusListenerTest {

    /**
     * Verify that a newly created listener is not started and the internal list is empty.
     */
    @Test
    public void testInitialState() {
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should not be started initially", listener.isStarted());
        assertNotNull("The internal list should be instantiated", listener.list);
        assertTrue("The internal list should be empty initially", listener.list.isEmpty());
    }

    /**
     * start() should set the started flag to true.
     */
    @Test
    public void testStartSetsFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());
    }

    /**
     * stop() should reset the started flag to false.
     */
    @Test
    public void testStopResetsFlag() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue(listener.isStarted()); // sanity check
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * start() called multiple times must keep the listener in the started state.
     */
    @Test
    public void testMultipleStarts() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.start(); // second call – should be a no‑op
        assertTrue("Listener should stay started after multiple start() calls", listener.isStarted());
    }

    /**
     * stop() called without a prior start() should leave the listener stopped.
     */
    @Test
    public void testStopWithoutStart() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.stop(); // no prior start()
        assertFalse("Listener should remain stopped when stop() is called before start()", listener.isStarted());
    }

    /**
     * When the listener is started, addStatusEvent should add the supplied status
     * (even if it is {@code null}) to the internal list.
     */
    @Test
    public void testAddStatusEventWhenStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        // Using null as the status object – the contract does not forbid it.
        listener.addStatusEvent(null);
        assertEquals("List size should be 1 after adding a status while started", 1, listener.list.size());
        assertNull("The stored element should be null (the exact object passed)", listener.list.get(0));
    }

    /**
     * When the listener is not started, addStatusEvent must NOT modify the list.
     */
    @Test
    public void testAddStatusEventWhenNotStarted() {
        TrivialStatusListener listener = new TrivialStatusListener();
        // Listener is not started by default.
        listener.addStatusEvent(null);
        assertTrue("List must remain empty when addStatusEvent is called while not started", listener.list.isEmpty());

        // Also verify the same after a start/stop cycle.
        listener.start();
        listener.stop();
        listener.addStatusEvent(null);
        assertTrue("List must remain empty after stop() and then addStatusEvent()", listener.list.isEmpty());
    }

    /**
     * Verify that the listener correctly records multiple status events when started.
     */
    @Test
    public void testMultipleAddStatusEvents() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();

        listener.addStatusEvent(null);
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);

        assertEquals("List should contain three elements after three addStatusEvent calls", 3, listener.list.size());
        // All entries are null; we just verify the count.
        for (Status s : listener.list) {
            assertNull(s);
        }
    }

    /**
     * Ensure that after stopping, further addStatusEvent calls are ignored,
     * even if some events were already recorded before stopping.
     */
    @Test
    public void testAddAfterStopIsIgnored() {
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        listener.addStatusEvent(null); // first event
        listener.stop();
        listener.addStatusEvent(null); // should be ignored

        assertEquals("Only the first event should be recorded", 1, listener.list.size());
    }

    /**
     * Verify that the public field {@code list} is the same instance returned by the getter
     * (there is no getter, but the field is directly accessible). This test guards against
     * accidental re‑assignment of the list inside the class.
     */
    @Test
    public void testListReferenceStability() {
        TrivialStatusListener listener = new TrivialStatusListener();
        List<Status> originalReference = listener.list;
        listener.start();
        listener.addStatusEvent(null);
        assertSame("The internal list reference should never change", originalReference, listener.list);
    }
}
