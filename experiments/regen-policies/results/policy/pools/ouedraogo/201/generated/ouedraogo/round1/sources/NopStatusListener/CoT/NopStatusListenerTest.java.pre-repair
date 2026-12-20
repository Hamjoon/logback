package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit 4 test cases for {@link NopStatusListener}.
 *
 * The class under test implements {@link StatusListener} but its
 * {@code addStatusEvent} method is a no‑operation (nop). The tests
 * therefore verify that:
 *
 * <ul>
 *   <li>Calling {@code addStatusEvent} never throws an exception,
 *       even when {@code null} is passed.</li>
 *   <li>The method can be invoked repeatedly without side effects.</li>
 *   <li>The default {@code isResetResistant} implementation inherited
 *       from {@link StatusListener} returns {@code false} (the
 *       documented default for Logback listeners).</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided
 * inside the test file to avoid using mocks, as required by the
 * instructions.
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete {@link Status} implementation used for testing.
     * All methods return simple deterministic values; collection‑related
     * methods are unsupported because they are not needed for the
     * {@code NopStatusListener} tests.
     */
    private static class SimpleStatus implements Status {
        @Override public int getLevel() { return INFO; }
        @Override public int getEffectiveLevel() { return INFO; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return "simple status"; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { throw new UnsupportedOperationException(); }
        @Override public boolean remove(Status child) { throw new UnsupportedOperationException(); }
        @Override public java.util.Iterator<Status> iterator() { throw new UnsupportedOperationException(); }
    }

    /**
     * Verify that {@code addStatusEvent} accepts a normal {@link Status}
     * instance and completes without throwing any exception.
     */
    @Test
    public void testAddStatusEventWithNormalStatus() {
        StatusListener listener = new NopStatusListener();
        Status status = new SimpleStatus();

        // The method is void; the test passes if no exception is thrown.
        listener.addStatusEvent(status);
    }

    /**
     * Verify that {@code addStatusEvent} tolerates a {@code null}
     * argument. The implementation does nothing, so a {@code NullPointerException}
     * must not be thrown.
     */
    @Test
    public void testAddStatusEventWithNull() {
        StatusListener listener = new NopStatusListener();

        // Should not throw NPE
        listener.addStatusEvent(null);
    }

    /**
     * Invoke {@code addStatusEvent} multiple times to ensure repeated calls
     * remain harmless.
     */
    @Test
    public void testAddStatusEventMultipleCalls() {
        StatusListener listener = new NopStatusListener();
        Status status = new SimpleStatus();

        for (int i = 0; i < 10; i++) {
            listener.addStatusEvent(status);
        }
        // No assertions needed – the absence of exceptions confirms the behavior.
    }

    /**
     * The {@link StatusListener} interface provides a default implementation
     * of {@code isResetResistant}. For a plain {@code NopStatusListener}
     * the expected default is {@code false}.
     */
    @Test
    public void testIsResetResistantDefault() {
        StatusListener listener = new NopStatusListener();
        assertThat("NopStatusListener should not be reset‑resistant by default",
                listener.isResetResistant(), Matchers.is(false));
    }
}
