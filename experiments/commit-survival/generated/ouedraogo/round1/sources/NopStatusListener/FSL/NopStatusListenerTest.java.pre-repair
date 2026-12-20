package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link NopStatusListener}.
 * The listener is a no‑operation implementation; the tests verify that
 * invoking {@code addStatusEvent} does not alter the supplied {@link Status}
 * instance, does not throw, and handles {@code null} gracefully.
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used for testing.
     * It stores the values passed via the constructor and provides a mutable
     * list of children to satisfy the collection‑related methods.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Object origin;
        private final Throwable throwable;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, null, null);
        }

        SimpleStatus(int level, String message, Object origin, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.throwable = throwable;
        }

        @Override
        public int INFO() { return 0; }

        @Override
        public int WARN() { return 1; }

        @Override
        public int ERROR() { return 2; }

        @Override
        public int getLevel() { return level; }

        @Override
        public int getEffectiveLevel() { return level; }

        @Override
        public Object getOrigin() { return origin; }

        @Override
        public String getMessage() { return message; }

        @Override
        public Throwable getThrowable() { return throwable; }

        @Override
        public Long getDate() { return null; }

        @Override
        public long getTimestamp() { return System.currentTimeMillis(); }

        @Override
        public boolean hasChildren() { return !children.isEmpty(); }

        @Override
        public void add(Status child) { children.add(child); }

        @Override
        public boolean remove(Status child) { return children.remove(child); }

        @Override
        public Iterator<Status> iterator() { return Collections.unmodifiableList(children).iterator(); }
    }

    /**
     * Verifies that calling {@code addStatusEvent} with a non‑null {@link Status}
     * does not modify the status object's observable state.
     */
    @Test
    public void testAddStatusEventDoesNotAlterStatus() {
        // Arrange
        SimpleStatus status = new SimpleStatus(1, "initial message");
        NopStatusListener listener = new NopStatusListener();

        // Act
        listener.addStatusEvent(status);

        // Assert – the status must remain unchanged
        assertEquals("initial message", status.getMessage());
        assertEquals(1, status.getLevel());
        assertFalse(status.hasChildren());
    }

    /**
     * Ensures that invoking {@code addStatusEvent} multiple times
     * still leaves the {@link Status} untouched.
     */
    @Test
    public void testAddStatusEventMultipleInvocations() {
        // Arrange
        SimpleStatus status = new SimpleStatus(0, "multi‑call");
        NopStatusListener listener = new NopStatusListener();

        // Act
        for (int i = 0; i < 5; i++) {
            listener.addStatusEvent(status);
        }

        // Assert
        assertEquals("multi‑call", status.getMessage());
        assertEquals(0, status.getLevel());
        assertFalse(status.hasChildren());
    }

    /**
     * The implementation should safely accept {@code null} without throwing.
     */
    @Test
    public void testAddStatusEventWithNull() {
        NopStatusListener listener = new NopStatusListener();
        // No exception should be thrown
        listener.addStatusEvent(null);
    }

    /**
     * The default method {@code isResetResistant} defined in {@link StatusListener}
     * should return {@code false} (the default implementation in the library).
     * This test confirms the default contract.
     */
    @Test
    public void testIsResetResistantDefault() {
        StatusListener listener = new NopStatusListener();
        // The default implementation is expected to be false.
        assertFalse("NopStatusListener should not be reset‑resistant by default",
                listener.isResetResistant());
    }
}
