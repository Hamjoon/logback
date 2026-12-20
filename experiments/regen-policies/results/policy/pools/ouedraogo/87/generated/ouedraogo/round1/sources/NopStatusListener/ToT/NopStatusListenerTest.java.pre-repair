package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link NopStatusListener}.
 *
 * <p>The {@code NopStatusListener} is a no‑operation implementation of {@link StatusListener}.
 * Its {@code addStatusEvent} method deliberately does nothing, and the default
 * {@code isResetResistant} method defined in {@link StatusListener} should return {@code false}
 * (the contract of the default method in the library).</p>
 *
 * <p>These tests cover the following scenarios:</p>
 * <ul>
 *   <li>Calling {@code addStatusEvent(null)} does not throw any exception.</li>
 *   <li>Calling {@code addStatusEvent} with a concrete {@link Status} implementation does not affect the listener
 *       (the method is a no‑op).</li>
 *   <li>The {@code isResetResistant} default method returns {@code false}.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used because the listener does not interact with the {@link Status}
 * instance; the tests rely solely on the contract that the method is a no‑op.</p>
 */
public class NopStatusListenerTest {

    /**
     * Simple concrete {@link Status} implementation used only to verify that
     * {@code NopStatusListener#addStatusEvent(Status)} does not throw or
     * modify state when a non‑null status is supplied.
     *
     * The implementation provides minimal, deterministic behaviour for all
     * interface methods.
     */
    private static final class DummyStatus implements Status {
        private static final long serialVersionUID = 1L;

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return INFO(); }
        @Override public int getEffectiveLevel() { return INFO(); }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return "dummy"; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
    }

    @Test
    public void testAddStatusEvent_WithNull_DoesNotThrow() {
        NopStatusListener listener = new NopStatusListener();
        // The method should accept null without throwing any exception.
        listener.addStatusEvent(null);
        // No state to verify – the absence of an exception is the success criterion.
    }

    @Test
    public void testAddStatusEvent_WithConcreteStatus_DoesNotThrow() {
        NopStatusListener listener = new NopStatusListener();
        Status dummy = new DummyStatus();

        // The listener should simply ignore the status; we only verify that no exception occurs.
        listener.addStatusEvent(dummy);
    }

    @Test
    public void testIsResetResistant_ReturnsFalseByDefault() {
        NopStatusListener listener = new NopStatusListener();

        // The default implementation in StatusListener is expected to return false.
        assertFalse("NopStatusListener should not be reset‑resistant by default",
                listener.isResetResistant());
    }
}
