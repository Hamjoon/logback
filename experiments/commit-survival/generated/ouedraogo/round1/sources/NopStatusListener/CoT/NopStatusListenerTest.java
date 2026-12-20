package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Iterator;

/**
 * JUnit 4 test cases for {@link NopStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Verification that the public method {@code addStatusEvent(Status)}</li>
 *   <li>Verification of the default method {@code isResetResistant()}</li>
 *   <li>Edge‑case handling such as passing {@code null}</li>
 *   <li>Ensuring that the listener does not modify the supplied {@link Status} instance</li>
 * </ul>
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing.
     * It records whether any mutating operation (add/remove) has been invoked.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private boolean childAdded = false;
        private boolean childRemoved = false;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return this; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return null; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return System.currentTimeMillis(); }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) {
            childAdded = true;
        }

        @Override public boolean remove(Status child) {
            childRemoved = true;
            return true;
        }

        @Override public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

        // Helper methods for assertions
        boolean isChildAdded() { return childAdded; }
        boolean isChildRemoved() { return childRemoved; }
    }

    /** The class under test – a no‑operation listener. */
    private final NopStatusListener listener = new NopStatusListener();

    /* --------------------------------------------------------------------- */
    /*  Basic functional tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusEventDoesNothing() {
        SimpleStatus status = new SimpleStatus(Status.INFO, "test message");
        // The call must not throw and must not alter the status instance.
        listener.addStatusEvent(status);
        assertFalse("Listener should not add children", status.isChildAdded());
        assertFalse("Listener should not remove children", status.isChildRemoved());
    }

    @Test
    public void testAddStatusEventMultipleCalls() {
        SimpleStatus status1 = new SimpleStatus(Status.WARN, "first");
        SimpleStatus status2 = new SimpleStatus(Status.ERROR, "second");

        // Call the listener repeatedly with different status objects.
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        listener.addStatusEvent(status1);
        listener.addStatusEvent(null); // also test a null in the sequence

        // Verify that none of the status objects were modified.
        assertFalse(status1.isChildAdded());
        assertFalse(status1.isChildRemoved());
        assertFalse(status2.isChildAdded());
        assertFalse(status2.isChildRemoved());
    }

    @Test
    public void testAddStatusEventWithNull() {
        // Passing null should be a no‑op and must not throw an exception.
        listener.addStatusEvent(null);
        // No further assertions – the absence of an exception is the success condition.
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the default method defined in StatusListener                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsResetResistantDefault() {
        // The default implementation is expected to return false (the typical default).
        // If the library changes this contract, the test will highlight the regression.
        boolean result = listener.isResetResistant();
        assertFalse("Default isResetResistant() should return false for NopStatusListener", result);
    }

    @Test
    public void testIsResetResistantIdempotent() {
        // Re‑invoke to ensure consistent result.
        assertEquals(listener.isResetResistant(), listener.isResetResistant());
    }
}
