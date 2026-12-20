package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Test suite for {@link NopStatusListener}.
 *
 * The class under test implements {@link StatusListener} but its
 * {@code addStatusEvent} method is a no‑op.  The tests therefore verify
 * that:
 *
 * <ul>
 *   <li>Calling {@code addStatusEvent} never throws an exception.</li>
 *   <li>The supplied {@link Status} instance is left unchanged.</li>
 *   <li>Calling {@code addStatusEvent} with {@code null} is also safe.</li>
 *   <li>The default {@code isResetResistant()} implementation of the
 *       {@link StatusListener} interface returns {@code false} for a
 *       {@link NopStatusListener} instance.</li>
 * </ul>
 *
 * A lightweight concrete implementation of {@link Status} is provided
 * solely for testing purposes – it records all data passed to it
 * without any side‑effects.
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete {@link Status} implementation used in the tests.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        // Constants from the interface (they are static final, so we just expose them)
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // Helper methods for assertions
        boolean containsChild(Status s) { return children.contains(s); }
        int childCount() { return children.size(); }
    }

    @Test
    public void testAddStatusEventDoesNothing() {
        NopStatusListener listener = new NopStatusListener();

        SimpleStatus status = new SimpleStatus(
                Status.INFO,
                this,
                "Test message",
                new RuntimeException("boom"),
                System.currentTimeMillis()
        );

        // Add a child to make sure children are also untouched
        SimpleStatus child = new SimpleStatus(Status.WARN, null, "child", null, System.currentTimeMillis());
        status.add(child);

        // Capture state before invocation
        int beforeLevel = status.getLevel();
        Object beforeOrigin = status.getOrigin();
        String beforeMessage = status.getMessage();
        Throwable beforeThrowable = status.getThrowable();
        long beforeTimestamp = status.getTimestamp();
        int beforeChildCount = status.childCount();

        // Act
        listener.addStatusEvent(status);

        // Assert that nothing changed
        assertEquals("Level must remain unchanged", beforeLevel, status.getLevel());
        assertEquals("Origin must remain unchanged", beforeOrigin, status.getOrigin());
        assertEquals("Message must remain unchanged", beforeMessage, status.getMessage());
        assertEquals("Throwable must remain unchanged", beforeThrowable, status.getThrowable());
        assertEquals("Timestamp must remain unchanged", beforeTimestamp, status.getTimestamp());
        assertEquals("Children collection must remain unchanged", beforeChildCount, status.childCount());
        assertTrue("Child must still be present", status.containsChild(child));
    }

    @Test
    public void testAddStatusEventWithNullIsSafe() {
        NopStatusListener listener = new NopStatusListener();

        // The method should simply ignore null and not throw
        listener.addStatusEvent(null);
    }

    @Test
    public void testMultipleInvocationsLeaveStatusUntouched() {
        NopStatusListener listener = new NopStatusListener();

        SimpleStatus status = new SimpleStatus(
                Status.ERROR,
                "origin",
                "multiple calls",
                null,
                123456789L
        );

        // Call the no‑op method several times
        for (int i = 0; i < 5; i++) {
            listener.addStatusEvent(status);
        }

        // Verify state is exactly as we created it
        assertEquals(Status.ERROR, status.getLevel());
        assertEquals("origin", status.getOrigin());
        assertEquals("multiple calls", status.getMessage());
        assertNull(status.getThrowable());
        assertEquals(123456789L, status.getTimestamp());
        assertFalse(status.hasChildren());
    }

    @Test
    public void testIsResetResistantDefaultImplementation() {
        NopStatusListener listener = new NopStatusListener();

        // The default method defined in StatusListener returns false.
        assertFalse("NopStatusListener should not be reset‑resistant by default", listener.isResetResistant());
    }
}
