package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>Initial state of the listener (empty list).</li>
 *   <li>Adding a single {@link Status} instance.</li>
 *   <li>Adding multiple {@link Status} instances and verifying order.</li>
 *   <li>That {@code getStatusList()} returns the live internal list (no defensive copy).</li>
 *   <li>Behaviour when {@code null} is added (the list accepts null values).</li>
 * </ul>
 *
 * A minimal concrete implementation of {@link Status} is provided as a private static
 * inner class because {@link Status} is an interface and the test must not use mocks.
 */
public class StatusListenerAsListTest {

    /**
     * Simple concrete {@link Status} implementation used only for testing.
     */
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
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public void add(Status child) { children.add(child); }
        @Override public boolean remove(Status child) { return children.remove(child); }
        @Override public java.util.Iterator<Status> iterator() { return children.iterator(); }
    }

    @Test
    public void testInitialStateIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("The status list should never be null", list);
        assertTrue("The status list should be empty initially", list.isEmpty());
    }

    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(1, this, "single", null, System.currentTimeMillis());

        listener.addStatusEvent(status);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after adding one status", 1, list.size());
        assertSame("The stored status should be the same instance that was added", status, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreservesOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();

        SimpleStatus first = new SimpleStatus(Status.INFO, this, "first", null, 1000L);
        SimpleStatus second = new SimpleStatus(Status.WARN, this, "second", null, 2000L);
        SimpleStatus third = new SimpleStatus(Status.ERROR, this, "third", null, 3000L);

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
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(Status.WARN, this, "live", null, System.currentTimeMillis());

        listener.addStatusEvent(status);
        List<Status> externalReference = listener.getStatusList();

        // Modify the list via the external reference
        externalReference.clear();

        // The internal list inside the listener should reflect the change
        assertTrue("Internal list should be empty after clearing the external reference",
                listener.getStatusList().isEmpty());
    }

    @Test
    public void testAddNullStatusIsAccepted() {
        StatusListenerAsList listener = new StatusListenerAsList();
        listener.addStatusEvent(null);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The element stored should be null", list.get(0));
    }

    @Test
    public void testIsResetResistantDefaultImplementation() {
        // The interface provides a default implementation; we just verify it returns false
        StatusListener listener = new StatusListenerAsList();
        // Using reflection to call the default method (available directly)
        boolean resetResistant = listener.isResetResistant();
        assertFalse("Default isResetResistant should be false", resetResistant);
    }
}
