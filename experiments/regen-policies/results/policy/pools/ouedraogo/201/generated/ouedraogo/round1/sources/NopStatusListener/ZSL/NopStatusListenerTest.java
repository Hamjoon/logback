package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class NopStatusListenerTest {

    /**
     * A very small concrete implementation of {@link Status} used only for testing.
     * It stores the constructor‑supplied values and allows mutation of its
     * children list so we can verify that {@link NopStatusListener#addStatusEvent(Status)}
     * does not modify the object.
     */
    private static class TestStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        TestStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For this simple stub the effective level is the same as the level.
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

    /**
     * Verify that {@code NopStatusListener#addStatusEvent(Status)} does not
     * throw any exception when a normal {@link Status} implementation is supplied.
     */
    @Test
    public void testAddStatusEventDoesNotThrow() {
        StatusListener listener = new NopStatusListener();

        TestStatus status = new TestStatus(
                Status.INFO,
                this,
                "test message",
                new RuntimeException("test"),
                System.currentTimeMillis()
        );

        // No exception should be thrown
        listener.addStatusEvent(status);
    }

    /**
     * Verify that the listener does not modify the supplied {@link Status}
     * object – all getters should return the original values after the call.
     */
    @Test
    public void testAddStatusEventLeavesStatusUnchanged() {
        StatusListener listener = new NopStatusListener();

        TestStatus child = new TestStatus(Status.WARN, null, "child", null, 12345L);
        TestStatus status = new TestStatus(
                Status.ERROR,
                "origin",
                "parent message",
                new IllegalStateException("parent"),
                98765L
        );
        status.add(child); // give the status a child to ensure collections are untouched

        // Capture state before the call
        int levelBefore = status.getLevel();
        Object originBefore = status.getOrigin();
        String messageBefore = status.getMessage();
        Throwable throwableBefore = status.getThrowable();
        long timestampBefore = status.getTimestamp();
        boolean hasChildrenBefore = status.hasChildren();

        // Perform the operation
        listener.addStatusEvent(status);

        // Verify state is unchanged
        assertEquals(levelBefore, status.getLevel());
        assertEquals(originBefore, status.getOrigin());
        assertEquals(messageBefore, status.getMessage());
        assertEquals(throwableBefore, status.getThrowable());
        assertEquals(timestampBefore, status.getTimestamp());
        assertEquals(hasChildrenBefore, status.hasChildren());

        // Also verify that the child we added is still present and unchanged
        assertTrue(status.hasChildren());
        Iterator<Status> it = status.iterator();
        assertTrue(it.hasNext());
        Status retrievedChild = it.next();
        assertSame(child, retrievedChild);
    }

    /**
     * The listener should safely accept {@code null} without throwing an exception.
     */
    @Test
    public void testAddStatusEventWithNull() {
        StatusListener listener = new NopStatusListener();
        // No exception expected
        listener.addStatusEvent(null);
    }

    /**
     * The default {@link StatusListener#isResetResistant()} implementation should
     * return {@code false}. This test confirms the default behaviour for the NOP
     * implementation.
     */
    @Test
    public void testIsResetResistantDefault() {
        StatusListener listener = new NopStatusListener();
        assertFalse("NopStatusListener should not be reset resistant by default", listener.isResetResistant());
    }

    /**
     * Ensure that multiple instances of {@link NopStatusListener} behave identically.
     */
    @Test
    public void testMultipleInstancesAreIndependent() {
        StatusListener listener1 = new NopStatusListener();
        StatusListener listener2 = new NopStatusListener();

        TestStatus status1 = new TestStatus(Status.INFO, null, "first", null, 1L);
        TestStatus status2 = new TestStatus(Status.WARN, null, "second", null, 2L);

        // Both listeners should accept their respective status objects without side effects.
        listener1.addStatusEvent(status1);
        listener2.addStatusEvent(status2);

        // Verify that each status remains unchanged.
        assertEquals(Status.INFO, status1.getLevel());
        assertEquals(Status.WARN, status2.getLevel());
    }
}
