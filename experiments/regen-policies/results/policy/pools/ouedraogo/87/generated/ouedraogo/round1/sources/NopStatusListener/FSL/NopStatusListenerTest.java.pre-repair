package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link NopStatusListener}.
 *
 * The tests verify that:
 * <ul>
 *   <li>The {@code addStatusEvent} method does not modify the supplied {@link Status}
 *       instance (it is a true no‑op).</li>
 *   <li>Calling {@code addStatusEvent} with {@code null} does not throw an exception.</li>
 *   <li>The default {@code isResetResistant()} implementation returns {@code false}.</li>
 *   <li>The listener can be reused without side effects.</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided as a nested
 * static class because the library only defines the interface.
 */
public class NopStatusListenerTest {

    /**
     * Simple concrete {@link Status} implementation used only for testing.
     */
    static class SimpleStatus implements Status {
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

        SimpleStatus(int level, String message) {
            this(level, null, message, null, System.currentTimeMillis());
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
    }

    @Test
    public void testAddStatusEventIsNoOp() {
        NopStatusListener listener = new NopStatusListener();

        // Create a status with one child.
        SimpleStatus child = new SimpleStatus(Status.INFO, "child message");
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent message");
        parent.add(child);

        // Capture state before invoking the listener.
        int originalChildCount = parent.iterator().hasNext() ? 1 : 0;
        long originalTimestamp = parent.getTimestamp();

        // Invoke the no‑op method.
        listener.addStatusEvent(parent);

        // Verify that nothing changed.
        assertEquals("Child count must remain unchanged after no‑op call", originalChildCount, parent.iterator().hasNext() ? 1 : 0);
        assertEquals("Timestamp must remain unchanged after no‑op call", originalTimestamp, parent.getTimestamp());

        // Verify that the child object is still present.
        assertTrue("Parent must still have its child after no‑op", parent.hasChildren());
        Iterator<Status> it = parent.iterator();
        assertTrue("Iterator must contain the original child", it.hasNext());
        assertSame("The child instance must be the same as before", child, it.next());
    }

    @Test
    public void testAddStatusEventWithNullDoesNotThrow() {
        NopStatusListener listener = new NopStatusListener();
        // The method should safely ignore a null argument.
        listener.addStatusEvent(null);
        // No exception means the test passes.
    }

    @Test
    public void testIsResetResistantDefaultIsFalse() {
        NopStatusListener listener = new NopStatusListener();
        // The default implementation in the interface is expected to return false.
        assertFalse("Default isResetResistant should be false for NopStatusListener", listener.isResetResistant());
    }

    @Test
    public void testListenerCanBeReusedMultipleTimes() {
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status1 = new SimpleStatus(Status.ERROR, "first");
        SimpleStatus status2 = new SimpleStatus(Status.INFO, "second");

        // Call the method several times with different status objects.
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        listener.addStatusEvent(null);

        // Re‑invoke again to ensure idempotence.
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);

        // If no exception was thrown, the listener is safely reusable.
        assertTrue(true);
    }
}
