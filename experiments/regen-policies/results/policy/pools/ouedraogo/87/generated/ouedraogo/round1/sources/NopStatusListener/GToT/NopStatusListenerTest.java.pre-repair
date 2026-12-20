package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Iterator;

/**
 * Unit tests for {@link NopStatusListener}.
 *
 * The tests cover:
 * 1. Normal usage of {@code addStatusEvent}.
 * 2. Edge cases such as passing {@code null} or a {@code Status}
 *    implementation that throws exceptions from its methods.
 * 3. The default {@code isResetResistant()} contract.
 */
public class NopStatusListenerTest {

    /** Simple, well‑behaved {@link Status} implementation used in the tests. */
    private static class DummyStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        DummyStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int INFO()  { return 0; }
        @Override public int WARN()  { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** A {@link Status} that throws an exception when {@code getMessage()} is called. */
    private static class ExplodingStatus implements Status {
        @Override public int INFO()  { return 0; }
        @Override public int WARN()  { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return INFO(); }
        @Override public int getEffectiveLevel() { return INFO(); }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { throw new RuntimeException("boom!"); }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** 1️⃣ Basic test – the listener accepts a normal Status without side effects. */
    @Test
    public void testAddStatusEvent_WithNormalStatus_DoesNothing() {
        NopStatusListener listener = new NopStatusListener();
        Status status = new DummyStatus(Status.INFO, "All good", null);

        // The call must complete without throwing any exception.
        listener.addStatusEvent(status);
    }

    /** 2️⃣ Edge case – passing {@code null} should be ignored, not cause NPE. */
    @Test
    public void testAddStatusEvent_WithNull_DoesNotThrow() {
        NopStatusListener listener = new NopStatusListener();

        // No exception expected.
        listener.addStatusEvent(null);
    }

    /** 3️⃣ Edge case – the listener must not invoke any method on the supplied Status.
     *  We verify this by giving a Status whose getMessage() throws. */
    @Test
    public void testAddStatusEvent_WithExplodingStatus_DoesNotPropagateException() {
        NopStatusListener listener = new NopStatusListener();
        Status exploding = new ExplodingStatus();

        // If the listener tried to read the message, the RuntimeException would surface.
        // The test passes when no exception is thrown.
        listener.addStatusEvent(exploding);
    }

    /** 4️⃣ Verify the default implementation of isResetResistant(). */
    @Test
    public void testIsResetResistant_ReturnsFalseByDefault() {
        NopStatusListener listener = new NopStatusListener();

        assertThat("NopStatusListener should not be reset‑resistant",
                listener.isResetResistant(), is(false));
    }

    /** 5️⃣ Re‑entrancy – calling addStatusEvent many times must stay a no‑op. */
    @Test
    public void testAddStatusEvent_MultipleCalls_StillDoesNothing() {
        NopStatusListener listener = new NopStatusListener();
        Status status = new DummyStatus(Status.WARN, "warning", null);

        for (int i = 0; i < 10; i++) {
            listener.addStatusEvent(status);
        }
        // If we reach this point, all calls succeeded without side effects.
    }
}
