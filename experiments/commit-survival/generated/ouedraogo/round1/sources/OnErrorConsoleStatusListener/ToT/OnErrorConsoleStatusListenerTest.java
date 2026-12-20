package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class OnErrorConsoleStatusListenerTest {

    /**
     * Verify that the protected {@code getPrintStream()} method returns the
     * exact {@code System.err} instance that the listener is supposed to use.
     * The test class lives in the same package, therefore the protected method
     * is accessible.
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        // Direct call to the protected method (allowed because test is in the same package)
        PrintStream ps = listener.getPrintStream();
        assertSame("The listener must use System.err as its print stream", System.err, ps);
    }

    /**
     * The {@code LifeCycle} contract requires {@code start()} to set the
     * {@code started} flag to {@code true} and {@code stop()} to reset it.
     */
    @Test
    public void testLifeCycleStartStop() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        assertFalse("Listener should not be started initially", listener.isStarted());

        listener.start();
        assertTrue("Listener must be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener must not be started after stop()", listener.isStarted());
    }

    /**
     * The prefix is a simple mutable property used when printing status
     * messages. Verify the getter / setter pair works correctly.
     */
    @Test
    public void testPrefixGetterSetter() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        String prefix = "TEST-PREFIX";

        listener.setPrefix(prefix);
        assertEquals("Prefix getter must return the value set via setter", prefix, listener.getPrefix());
    }

    /**
     * The retrospective period (in milliseconds) tells the listener how far
     * back it should look for already‑recorded status events when it starts.
     * Verify that the value can be set and retrieved.
     */
    @Test
    public void testRetrospectiveGetterSetter() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        long retrospective = 42_000L; // 42 seconds

        listener.setRetrospective(retrospective);
        assertEquals("Retrospective getter must return the value set via setter",
                retrospective, listener.getRetrospective());
    }

    /**
     * {@code resetResistant} determines whether the listener survives a
     * {@code StatusManager#reset()} call. The default implementation is
     * provided by {@code OnPrintStreamStatusListenerBase}.  This test makes
     * sure the flag can be toggled and the state is reported correctly.
     */
    @Test
    public void testResetResistantFlag() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default is false (as per the base class implementation)
        assertFalse("Listener should not be reset‑resistant by default", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Listener must report reset‑resistant after being set to true",
                listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Listener must report not reset‑resistant after being set back to false",
                listener.isResetResistant());
    }

    /**
     * Edge‑case: invoking {@code addStatusEvent} with {@code null} must not
     * throw an exception. The concrete implementation in the base class simply
     * prints the status (if non‑null) and otherwise does nothing.
     */
    @Test
    public void testAddStatusEventWithNullDoesNotThrow() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // No exception should be propagated
        listener.addStatusEvent(null);
    }

    /**
     * Verify that {@code addStatusEvent} does not affect the lifecycle state.
     * It should be safe to call before, during, or after {@code start()}.
     */
    @Test
    public void testAddStatusEventDoesNotChangeStartedFlag() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // before start
        listener.addStatusEvent(null);
        assertFalse(listener.isStarted());

        // after start
        listener.start();
        listener.addStatusEvent(null);
        assertTrue(listener.isStarted());

        // after stop
        listener.stop();
        listener.addStatusEvent(null);
        assertFalse(listener.isStarted());
    }
}
