package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link NopStatusListener}.
 *
 * The class under test is deliberately a no‑operation implementation.
 * The tests therefore focus on verifying that:
 * <ul>
 *   <li>Calling {@code addStatusEvent} never mutates the supplied {@link Status} instance.</li>
 *   <li>The method tolerates {@code null} arguments without throwing.</li>
 *   <li>The default method {@code isResetResistant()} behaves as defined by the interface
 *       (the current implementation returns {@code false}).</li>
 * </ul>
 */
public class NopStatusListenerTest {

    /**
     * A lightweight concrete implementation of {@link Status} used only for testing.
     */
    private static class SimpleStatus implements Status {
        // Constants required by the interface
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;

        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, null, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Object origin,
                     Throwable throwable, long timestamp) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For this simple implementation the effective level is the same as the level.
            return level;
        }

        @Override
        public Object getOrigin() {
            return origin;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public boolean hasChildren() {
            return !children.isEmpty();
        }

        @Override
        public void add(Status child) {
            children.add(child);
        }

        @Override
        public boolean remove(Status child) {
            return children.remove(child);
        }

        @Override
        public Iterator<Status> iterator() {
            return children.iterator();
        }

        // The default implementation of getDate() (from the interface) returns a Long
        // based on the timestamp; we rely on that default behaviour, so no override needed.
    }

    @Test
    public void testAddStatusEventDoesNothing() {
        // Arrange
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status = new SimpleStatus(SimpleStatus.INFO, "Test message", this, new RuntimeException("boom"), 123456789L);

        // Capture the initial state
        int initialLevel = status.getLevel();
        String initialMessage = status.getMessage();
        Object initialOrigin = status.getOrigin();
        Throwable initialThrowable = status.getThrowable();
        long initialTimestamp = status.getTimestamp();
        boolean initiallyHasChildren = status.hasChildren();

        // Act
        listener.addStatusEvent(status);

        // Assert – all getters must return the same values as before the call
        assertEquals("Level must remain unchanged", initialLevel, status.getLevel());
        assertEquals("Message must remain unchanged", initialMessage, status.getMessage());
        assertEquals("Origin must remain unchanged", initialOrigin, status.getOrigin());
        assertEquals("Throwable must remain unchanged", initialThrowable, status.getThrowable());
        assertEquals("Timestamp must remain unchanged", initialTimestamp, status.getTimestamp());
        assertEquals("Children collection must remain unchanged", initiallyHasChildren, status.hasChildren());
    }

    @Test
    public void testAddStatusEventMultipleCallsDoNotMutate() {
        // Arrange
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status = new SimpleStatus(SimpleStatus.WARN, "Another test");

        // Act & Assert
        for (int i = 0; i < 5; i++) {
            listener.addStatusEvent(status);
        }

        // The status should still be pristine
        assertEquals(SimpleStatus.WARN, status.getLevel());
        assertEquals("Another test", status.getMessage());
        assertNull("Origin should be null", status.getOrigin());
        assertNull("Throwable should be null", status.getThrowable());
        assertFalse("Status should have no children", status.hasChildren());
    }

    @Test
    public void testAddStatusEventAcceptsNullWithoutException() {
        // Arrange
        NopStatusListener listener = new NopStatusListener();

        // Act & Assert – no exception should be thrown
        try {
            listener.addStatusEvent(null);
        } catch (Exception e) {
            fail("addStatusEvent(null) should not throw, but threw: " + e);
        }
    }

    @Test
    public void testIsResetResistantDefaultBehaviour() {
        // The default method is defined in the interface; the current implementation
        // returns false. The test documents this expectation.
        StatusListener listener = new NopStatusListener();
        assertFalse("Default isResetResistant() should be false", listener.isResetResistant());
    }
}
