package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link NopStatusListener}.
 *
 * The class under test implements {@link StatusListener} with a no‑operation
 * {@code addStatusEvent} method.  The tests therefore focus on
 *
 * <ul>
 *   <li>ensuring the method accepts any {@link Status} implementation without throwing,</li>
 *   <li>verifying that calling the method does not mutate the supplied {@code Status},</li>
 *   <li>checking edge cases such as a {@code null} argument, and</li>
 *   <li>exercising the default method {@code isResetResistant()} defined in the interface.</li>
 * </ul>
 *
 * A lightweight concrete {@code Status} implementation is provided inside the test
 * file because the library supplies only the {@code Status} interface.
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete implementation of the {@link Status} interface.
     * It stores a level, origin, message, throwable, timestamp and a list of child
     * {@code Status} objects.  All methods are straightforward getters/setters
     * required to satisfy the interface contract.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, Object origin, String message,
                     Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        // ---------------------------------------------------------------------
        // Interface method implementations
        // ---------------------------------------------------------------------

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For this simple implementation the effective level equals the raw level.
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
        public Long getDate() {
            // The default implementation in the library returns null; we follow suit.
            return null;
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
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    /**
     * Typical use case: a regular {@link Status} instance is passed to the listener.
     * The method should complete without throwing and must not modify the status.
     */
    @Test
    public void testAddStatusEventWithRegularStatus() {
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status = new SimpleStatus(
                1,               // arbitrary level
                this,            // origin
                "normal status",// message
                null,            // no throwable
                System.currentTimeMillis());

        // The call must not throw any exception.
        listener.addStatusEvent(status);

        // Verify that the status remained unchanged.
        assertEquals(1, status.getLevel());
        assertEquals("normal status", status.getMessage());
        assertNull(status.getThrowable());
        assertFalse(status.hasChildren());
    }

    /**
     * Edge case: the supplied {@link Status} already contains children.
     * The listener must still do nothing and must not alter the child collection.
     */
    @Test
    public void testAddStatusEventWithStatusHavingChildren() {
        NopStatusListener listener = new NopStatusListener();

        SimpleStatus parent = new SimpleStatus(
                2, this, "parent", null, System.currentTimeMillis());
        SimpleStatus child1 = new SimpleStatus(
                3, this, "child1", null, System.currentTimeMillis());
        SimpleStatus child2 = new SimpleStatus(
                3, this, "child2", null, System.currentTimeMillis());

        parent.add(child1);
        parent.add(child2);

        assertTrue("Parent should report having children before the call", parent.hasChildren());
        assertEquals("Parent should have exactly 2 children before the call",
                2, ((Collection<?>) Collections.list(parent.iterator())).size());

        // Invoke the no‑op method.
        listener.addStatusEvent(parent);

        // After the call the children collection must be unchanged.
        assertTrue(parent.hasChildren());
        assertEquals(2, ((Collection<?>) Collections.list(parent.iterator())).size());
    }

    /**
     * Edge case: {@code null} is passed as the {@link Status}.
     * The implementation does not dereference the argument, therefore
     * no {@link NullPointerException} should be thrown.
     */
    @Test
    public void testAddStatusEventAcceptsNull() {
        NopStatusListener listener = new NopStatusListener();

        // The method should simply ignore the null argument.
        listener.addStatusEvent(null);
    }

    /**
     * Verify the default method {@code isResetResistant()} defined in
     * {@link StatusListener}.  The default implementation in the library returns
     * {@code false}; the test asserts this expected behaviour.
     */
    @Test
    public void testIsResetResistantDefaultImplementation() {
        NopStatusListener listener = new NopStatusListener();

        boolean resetResistant = listener.isResetResistant();

        // The contract of the default method is to return false unless overridden.
        assertFalse("Default isResetResistant should be false", resetResistant);
    }
}
