package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Collections;
import java.util.NoSuchElementException;

/**
 * JUnit 4 test suite for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures and basic behavior</li>
 *   <li>Typical use‑cases (adding statuses, retrieving the list)</li>
 *   <li>Edge‑cases such as adding {@code null}, adding the same instance multiple times,
 *       and mutating the returned list.</li>
 *   <li>Verification that the internal list is live (changes via the returned reference are reflected).</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided as a private static class
 * because the library only defines the {@code Status} interface and we must not use mocks.
 */
public class StatusListenerAsListTest {

    /** Simple concrete {@link Status} implementation used in the tests. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op for test */ }
        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleStatus)) return false;
            SimpleStatus that = (SimpleStatus) o;
            return level == that.level && (message == null ? that.message == null : message.equals(that.message));
        }

        @Override public int hashCode() {
            int result = Integer.hashCode(level);
            result = 31 * result + (message != null ? message.hashCode() : 0);
            return result;
        }
    }

    /** 1. Verify that a newly created listener has an empty status list. */
    @Test
    public void testInitialListIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        assertNotNull("The status list should never be null", listener.getStatusList());
        assertTrue("The initial status list must be empty", listener.getStatusList().isEmpty());
    }

    /** 2. Adding a single non‑null {@link Status} stores it in the internal list. */
    @Test
    public void testAddStatusEventAddsStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(0, "first event");
        listener.addStatusEvent(status);

        assertEquals("List size should be 1 after one addition", 1, listener.getStatusList().size());
        assertSame("The stored status must be the same instance that was added", status, listener.getStatusList().get(0));
    }

    /** 3. Adding multiple statuses preserves insertion order. */
    @Test
    public void testAddMultipleStatuses() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = new SimpleStatus(0, "first");
        SimpleStatus s2 = new SimpleStatus(1, "second");
        SimpleStatus s3 = new SimpleStatus(2, "third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        assertEquals("List size should be 3 after three additions", 3, listener.getStatusList().size());
        assertSame(s1, listener.getStatusList().get(0));
        assertSame(s2, listener.getStatusList().get(1));
        assertSame(s3, listener.getStatusList().get(2));
    }

    /** 4. Adding {@code null} is allowed (the method does not guard against it). */
    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        listener.addStatusEvent(null);
        assertEquals("List size should be 1 after adding null", 1, listener.getStatusList().size());
        assertNull("The stored element must be null", listener.getStatusList().get(0));
    }

    /** 5. The list returned by {@code getStatusList()} is the live internal list. */
    @Test
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(0, "live test");
        listener.addStatusEvent(status);

        // Obtain the list reference and modify it directly
        java.util.List<Status> externalRef = listener.getStatusList();
        externalRef.clear();

        // The internal list must reflect the external modification
        assertTrue("Internal list should be empty after external clear()", listener.getStatusList().isEmpty());
    }

    /** 6. Adding the same {@link Status} instance multiple times stores duplicate references. */
    @Test
    public void testAddDuplicateStatusInstances() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(0, "duplicate");
        listener.addStatusEvent(status);
        listener.addStatusEvent(status); // duplicate addition

        assertEquals("List size should be 2 after adding the same instance twice", 2, listener.getStatusList().size());
        assertSame(status, listener.getStatusList().get(0));
        assertSame(status, listener.getStatusList().get(1));
    }

    /** 7. Verify that the returned list is mutable and that modifications affect the listener. */
    @Test
    public void testReturnedListIsMutable() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = new SimpleStatus(0, "a");
        SimpleStatus s2 = new SimpleStatus(0, "b");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);

        java.util.List<Status> list = listener.getStatusList();
        list.remove(0); // remove first element via the external reference

        assertEquals("After removal, list size should be 1", 1, listener.getStatusList().size());
        assertSame("Remaining element must be the second status", s2, listener.getStatusList().get(0));
    }
}
