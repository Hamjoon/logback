package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The class under test simply collects {@link Status} objects into an internal list.
 * These tests verify that:
 *
 * <ul>
 *   <li>Added statuses are stored in insertion order.</li>
 *   <li>The internal list reference returned by {@code getStatusList()} is the same
 *       instance used internally (i.e., modifications to the returned list affect the listener).</li>
 *   <li>Adding {@code null} is permitted (the implementation does not guard against it).</li>
 *   <li>The listener works correctly when no statuses have been added.</li>
 * </ul>
 */
public class StatusListenerAsListTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing.
     * It provides simple getters and a stub implementation for the methods that are
     * not exercised by {@link StatusListenerAsList}.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;

        SimpleStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op for test */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleStatus)) return false;
            SimpleStatus that = (SimpleStatus) o;
            return level == that.level &&
                   timestamp == that.timestamp &&
                   (origin == null ? that.origin == null : origin.equals(that.origin)) &&
                   (message == null ? that.message == null : message.equals(that.message)) &&
                   (throwable == null ? that.throwable == null : throwable.equals(that.throwable));
        }

        @Override public int hashCode() {
            int result = Integer.hashCode(level);
            result = 31 * result + (origin != null ? origin.hashCode() : 0);
            result = 31 * result + (message != null ? message.hashCode() : 0);
            result = 31 * result + (throwable != null ? throwable.hashCode() : 0);
            result = 31 * result + Long.hashCode(timestamp);
            return result;
        }

        @Override public String toString() {
            return "SimpleStatus{level=" + level + ", message='" + message + "'}";
        }
    }

    @Test
    public void testEmptyListenerHasEmptyList() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("List should never be null", list);
        assertTrue("New listener should contain no statuses", list.isEmpty());
    }

    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(0, this, "first", null, System.currentTimeMillis());

        listener.addStatusEvent(status);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after adding one status", 1, list.size());
        assertSame("The stored status should be the exact instance added", status, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreservesOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();

        SimpleStatus s1 = new SimpleStatus(0, this, "one", null, 1000L);
        SimpleStatus s2 = new SimpleStatus(1, this, "two", null, 2000L);
        SimpleStatus s3 = new SimpleStatus(2, this, "three", null, 3000L);

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> list = listener.getStatusList();
        assertEquals("List should contain three elements", 3, list.size());
        assertSame("First element should be s1", s1, list.get(0));
        assertSame("Second element should be s2", s2, list.get(1));
        assertSame("Third element should be s3", s3, list.get(2));
    }

    @Test
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();

        SimpleStatus s = new SimpleStatus(0, this, "live", null, 1234L);
        listener.addStatusEvent(s);

        List<Status> externalReference = listener.getStatusList();
        assertEquals("External reference should see the added status", 1, externalReference.size());

        // Remove via external reference and verify listener sees the change
        externalReference.remove(s);
        assertTrue("Listener's internal list should reflect removal", listener.getStatusList().isEmpty());
    }

    @Test
    public void testAddNullStatusIsAccepted() {
        StatusListenerAsList listener = new StatusListenerAsList();

        listener.addStatusEvent(null);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    @Test
    public void testMultipleModificationsThroughReturnedList() {
        StatusListenerAsList listener = new StatusListenerAsList();

        SimpleStatus s1 = new SimpleStatus(0, this, "a", null, 10L);
        SimpleStatus s2 = new SimpleStatus(0, this, "b", null, 20L);

        // Directly add via returned list
        listener.getStatusList().add(s1);
        listener.getStatusList().add(s2);

        // Verify listener sees both
        List<Status> list = listener.getStatusList();
        assertEquals(2, list.size());
        assertSame(s1, list.get(0));
        assertSame(s2, list.get(1));

        // Clear via returned list
        list.clear();
        assertTrue("After clear, listener should have empty list", listener.getStatusList().isEmpty());
    }
}
