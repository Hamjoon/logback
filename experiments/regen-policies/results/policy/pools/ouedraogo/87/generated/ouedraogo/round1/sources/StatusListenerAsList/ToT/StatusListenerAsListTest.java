package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>initial state of the listener</li>
 *   <li>adding a single {@link Status}</li>
 *   <li>adding multiple {@link Status} objects and preserving order</li>
 *   <li>handling of {@code null} status events</li>
 *   <li>the fact that {@link #getStatusList()} returns a live reference to the internal list</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided as a private static class
 * {@code SimpleStatus}.  It implements only the methods required for the tests; children handling
 * is deliberately kept simple (empty list) because the class under test does not interact with it.
 */
public class StatusListenerAsListTest {

    /** Simple concrete {@link Status} implementation used in the tests. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Object origin;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, null, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Object origin, Throwable throwable, long timestamp) {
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
            // For the purpose of these tests the effective level is the same as the level.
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
            return Collections.unmodifiableList(children).iterator();
        }
    }

    /** Helper to create a status with the INFO level (the constant defined in the interface). */
    private static Status infoStatus(String message) {
        // The constants INFO, WARN, ERROR are defined in the Status interface.
        // They are static final fields, thus we can reference them via the interface name.
        return new SimpleStatus(Status.INFO, message);
    }

    /** Helper to create a status with the WARN level. */
    private static Status warnStatus(String message) {
        return new SimpleStatus(Status.WARN, message);
    }

    /** Helper to create a status with the ERROR level. */
    private static Status errorStatus(String message) {
        return new SimpleStatus(Status.ERROR, message);
    }

    @Test
    public void testInitialListIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("Status list should never be null", list);
        assertTrue("New listener must start with an empty list", list.isEmpty());
    }

    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s = infoStatus("single event");

        listener.addStatusEvent(s);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding one status", 1, list.size());
        assertSame("The stored status must be the exact instance added", s, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreserveOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();

        Status s1 = infoStatus("first");
        Status s2 = warnStatus("second");
        Status s3 = errorStatus("third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 3 after adding three statuses", 3, list.size());

        // Verify order is exactly the order of insertion
        assertThat(list, contains(s1, s2, s3));
    }

    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // The contract of the interface does not forbid null, so we test the actual behaviour.
        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    @Test
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // Obtain the internal list reference
        List<Status> exposedList = listener.getStatusList();

        // Directly modify the list
        Status externalStatus = infoStatus("external");
        exposedList.add(externalStatus);

        // The listener must see the change because the list is not a defensive copy
        List<Status> internalList = listener.getStatusList();
        assertEquals("Internal list should reflect external modification", 1, internalList.size());
        assertSame("The element should be the one added externally", externalStatus, internalList.get(0));
    }
}
