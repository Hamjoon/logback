package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic addition of a {@link Status} and retrieval via {@link #getStatusList()}.</li>
 *   <li>Preservation of insertion order when multiple statuses are added.</li>
 *   <li>The fact that {@code getStatusList()} returns a live reference to the internal list.</li>
 *   <li>Behaviour when {@code null} is added (the method does not guard against it).</li>
 *   <li>Initial state of a newly created listener.</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided as a private static class
 * inside the test file because the library supplies only the interface.
 */
public class StatusListenerAsListTest {

    /** Simple concrete {@link Status} implementation used in the tests. */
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

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; } // default implementation not needed for tests
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public void add(Status child) { children.add(child); }
        @Override public boolean remove(Status child) { return children.remove(child); }
        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // equals / hashCode are overridden to make assertions easier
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
            return "SimpleStatus{" +
                    "level=" + level +
                    ", origin=" + origin +
                    ", message='" + message + '\'' +
                    ", throwable=" + throwable +
                    ", timestamp=" + timestamp +
                    '}';
        }
    }

    @Test
    public void testInitialStateIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("The status list should never be null", list);
        assertTrue("A newly created listener must contain no statuses", list.isEmpty());
    }

    @Test
    public void testAddAndRetrieveSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(1, this, "single", null, System.currentTimeMillis());

        listener.addStatusEvent(status);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding a status", 1, list.size());
        assertSame("The stored status should be the exact instance that was added", status, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreserveOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = new SimpleStatus(0, "origin1", "first", null, 1000L);
        SimpleStatus s2 = new SimpleStatus(2, "origin2", "second", new IllegalArgumentException(), 2000L);
        SimpleStatus s3 = new SimpleStatus(1, null, "third", null, 3000L);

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
        SimpleStatus status = new SimpleStatus(0, "origin", "live", null, 123L);

        List<Status> externalReference = listener.getStatusList();
        assertTrue("External reference should initially be empty", externalReference.isEmpty());

        externalReference.add(status); // modify the returned list directly

        // The listener must see the change because the same list instance is used internally.
        List<Status> internalList = listener.getStatusList();
        assertEquals("Internal list should reflect the external modification", 1, internalList.size());
        assertSame("The status added via external reference must be visible internally", status, internalList.get(0));
    }

    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();

        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }
}
