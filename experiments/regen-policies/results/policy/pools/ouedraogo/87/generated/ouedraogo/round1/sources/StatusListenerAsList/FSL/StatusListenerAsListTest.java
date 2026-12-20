package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests verify that the listener correctly records {@link Status}
 * objects, preserves insertion order, returns a live reference to the
 * internal list, and behaves as expected when {@code null} is added.
 *
 * A minimal concrete {@link Status} implementation is provided inside
 * the test class because the library only defines the {@code Status}
 * interface.  This implementation supplies just enough behaviour for the
 * tests without relying on any external Logback classes.
 */
public class StatusListenerAsListTest {

    /** Simple concrete implementation of {@link Status} used only for testing. */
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
            return children.iterator();
        }

        // The interface provides default implementations for INFO, WARN, ERROR constants,
        // but to keep the compiler happy we expose them as fields.
        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
    }

    @Test
    public void testInitialListIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("Returned list should never be null", list);
        assertTrue("New listener should start with an empty list", list.isEmpty());
    }

    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(0, "single");
        listener.addStatusEvent(status);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding a status", 1, list.size());
        assertSame("The stored status should be the exact instance added", status, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreservesOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus first = new SimpleStatus(0, "first");
        SimpleStatus second = new SimpleStatus(1, "second");
        SimpleStatus third = new SimpleStatus(2, "third");

        listener.addStatusEvent(first);
        listener.addStatusEvent(second);
        listener.addStatusEvent(third);

        List<Status> list = listener.getStatusList();
        assertEquals("List should contain three elements", 3, list.size());
        assertSame(first, list.get(0));
        assertSame(second, list.get(1));
        assertSame(third, list.get(2));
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
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> externalRef = listener.getStatusList();

        SimpleStatus status = new SimpleStatus(0, "live");
        externalRef.add(status); // manipulate the list directly

        // The listener must reflect the change because it returns the internal list itself.
        List<Status> internal = listener.getStatusList();
        assertEquals("Internal list should reflect external modifications", 1, internal.size());
        assertSame(status, internal.get(0));
    }

    @Test
    public void testIsResetResistantDefaultIsFalse() {
        StatusListenerAsList listener = new StatusListenerAsList();
        // The default method in the interface returns false; verify that the listener inherits it.
        assertFalse("Default isResetResistant should be false", ((StatusListener) listener).isResetResistant());
    }
}
