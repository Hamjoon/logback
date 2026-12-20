package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests verify that:
 * <ul>
 *   <li>{@code addStatusEvent} stores the supplied {@link Status} instance.</li>
 *   <li>{@code getStatusList} returns the internal mutable list.</li>
 *   <li>Insertion order is preserved.</li>
 *   <li>The list can be cleared or modified through the reference returned by {@code getStatusList}.</li>
 *   <li>Adding {@code null} is allowed (the class does not guard against it).</li>
 * </ul>
 *
 * A minimal concrete {@link Status} implementation is provided locally because the
 * library only supplies the {@code Status} interface. This implementation returns
 * deterministic stub values for all methods, which is sufficient for the
 * behavioural checks performed here.
 */
public class StatusListenerAsListTest {

    /**
     * Very small {@link Status} implementation used only for testing.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return new java.util.Collections.emptyIterator(); }
    }

    @Test
    public void testAddStatusEventStoresStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus status = new SimpleStatus(0, "test message");

        // pre‑condition: list is empty
        assertTrue(listener.getStatusList().isEmpty());

        listener.addStatusEvent(status);

        // post‑condition: list contains exactly the added status
        assertEquals(1, listener.getStatusList().size());
        assertSame("The stored status should be the exact instance that was added",
                status, listener.getStatusList().get(0));
    }

    @Test
    public void testGetStatusListReturnsMutableList() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = new SimpleStatus(1, "first");
        SimpleStatus s2 = new SimpleStatus(2, "second");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);

        // Obtain the list reference
        java.util.List<Status> listRef = listener.getStatusList();

        // Mutate the list directly
        listRef.clear();

        // The listener should now reflect the cleared state because the same list is exposed
        assertTrue("Clearing the returned list must affect the listener's internal state",
                listener.getStatusList().isEmpty());
    }

    @Test
    public void testInsertionOrderIsPreserved() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus first = new SimpleStatus(0, "first");
        SimpleStatus second = new SimpleStatus(0, "second");
        SimpleStatus third = new SimpleStatus(0, "third");

        listener.addStatusEvent(first);
        listener.addStatusEvent(second);
        listener.addStatusEvent(third);

        java.util.List<Status> list = listener.getStatusList();
        assertEquals(3, list.size());
        assertSame(first, list.get(0));
        assertSame(second, list.get(1));
        assertSame(third, list.get(2));
    }

    @Test
    public void testAddNullStatusIsAccepted() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // The implementation does not guard against null, so this should succeed
        listener.addStatusEvent(null);

        assertEquals(1, listener.getStatusList().size());
        assertNull("The stored element should be null", listener.getStatusList().get(0));
    }

    @Test
    public void testMultipleAddsAndClearViaReturnedList() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus a = new SimpleStatus(0, "A");
        SimpleStatus b = new SimpleStatus(0, "B");

        listener.addStatusEvent(a);
        listener.addStatusEvent(b);

        // Verify initial state
        assertEquals(2, listener.getStatusList().size());

        // Remove the first element via the list reference
        listener.getStatusList().remove(0);

        // Now only 'b' should remain
        assertEquals(1, listener.getStatusList().size());
        assertSame(b, listener.getStatusList().get(0));
    }
}
