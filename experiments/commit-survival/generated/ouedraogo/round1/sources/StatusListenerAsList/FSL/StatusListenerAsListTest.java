package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>Adding a single {@link Status} event.</li>
 *   <li>Adding multiple events and preserving insertion order.</li>
 *   <li>Behaviour of the list returned by {@link StatusListenerAsList#getStatusList()} (live view).</li>
 *   <li>Handling of {@code null} status objects.</li>
 *   <li>Default implementation of {@link StatusListener#isResetResistant()}.</li>
 * </ul>
 */
public class StatusListenerAsListTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing.
     * It implements the required methods with simple in‑memory behaviour.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Object origin;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Object origin, long timestamp) {
            this.level = level;
            this.message = message;
            this.origin = origin;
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

        // The constants defined in the interface are implicitly public static final,
        // but we expose them here for readability in the test code.
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;
    }

    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(SimpleStatus.INFO, "single event");

        listener.addStatusEvent(status);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding a single status", 1, list.size());
        assertSame("The stored status should be the exact instance that was added", status, list.get(0));
        assertEquals("Message should be preserved", "single event", list.get(0).getMessage());
        assertEquals("Level should be preserved", SimpleStatus.INFO, list.get(0).getLevel());
    }

    @Test
    public void testAddMultipleStatusesPreserveOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();

        SimpleStatus status1 = new SimpleStatus(SimpleStatus.INFO, "first");
        SimpleStatus status2 = new SimpleStatus(SimpleStatus.WARN, "second");
        SimpleStatus status3 = new SimpleStatus(SimpleStatus.ERROR, "third");

        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        listener.addStatusEvent(status3);

        List<Status> list = listener.getStatusList();
        assertEquals("List should contain three elements", 3, list.size());
        assertSame("First element should be the first added status", status1, list.get(0));
        assertSame("Second element should be the second added status", status2, list.get(1));
        assertSame("Third element should be the third added status", status3, list.get(2));
    }

    @Test
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // Obtain the list reference before any events are added.
        List<Status> externalRef = listener.getStatusList();
        assertTrue("Initially the list should be empty", externalRef.isEmpty());

        // Add a status via the listener.
        SimpleStatus s1 = new SimpleStatus(SimpleStatus.INFO, "event");
        listener.addStatusEvent(s1);

        // The external reference must reflect the change.
        assertEquals("External reference should see one element after addition", 1, externalRef.size());
        assertSame("Element in external reference must be the added status", s1, externalRef.get(0));

        // Mutate the returned list directly.
        SimpleStatus s2 = new SimpleStatus(SimpleStatus.WARN, "direct add");
        externalRef.add(s2);

        // The internal state of the listener must also reflect this direct modification.
        List<Status> internal = listener.getStatusList();
        assertEquals("Internal list should now contain two elements", 2, internal.size());
        assertSame("Second element should be the one added directly to the external list", s2, internal.get(1));
    }

    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();

        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    @Test
    public void testIsResetResistantDefault() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // The interface provides a default implementation that returns false.
        assertFalse("Default isResetResistant should be false", listener.isResetResistant());
    }

    @Test
    public void testGetStatusListReturnsSameInstance() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> firstCall = listener.getStatusList();
        List<Status> secondCall = listener.getStatusList();

        assertSame("Multiple calls to getStatusList() must return the same List instance", firstCall, secondCall);
    }
}
