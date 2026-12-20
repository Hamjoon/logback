package ch.qos.logback.core.status;

import java.util.List;
import java.util.Collections;
import java.util.Iterator;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerAsListTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for testing
     * the {@link StatusListenerAsList} behaviour.  All methods that are not
     * required for the tests return benign defaults.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Object origin;
        private final long timestamp;

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Object origin, long timestamp) {
            this.level = level;
            this.message = message;
            this.origin = origin;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** The listener should start with an empty list. */
    @Test
    public void testInitialListIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        assertTrue("Status list should be empty initially", listener.getStatusList().isEmpty());
    }

    /** Adding a single {@link Status} stores it and preserves identity. */
    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s = new SimpleStatus(0, "first");
        listener.addStatusEvent(s);
        assertEquals(1, listener.getStatusList().size());
        assertSame(s, listener.getStatusList().get(0));
    }

    /** Multiple adds keep the insertion order. */
    @Test
    public void testAddMultipleStatusesPreserveOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s1 = new SimpleStatus(1, "one");
        Status s2 = new SimpleStatus(2, "two");
        Status s3 = new SimpleStatus(3, "three");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        assertThat(listener.getStatusList(), contains(s1, s2, s3));
    }

    /** Adding {@code null} does not throw and the null element is stored. */
    @Test
    public void testAddNullStatusDoesNotThrowAndIsStored() {
        StatusListenerAsList listener = new StatusListenerAsList();
        listener.addStatusEvent(null);
        assertEquals(1, listener.getStatusList().size());
        assertNull(listener.getStatusList().get(0));
    }

    /** The list returned by {@link #getStatusList()} is the live internal list. */
    @Test
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> listRef = listener.getStatusList();

        Status s = new SimpleStatus(5, "live");
        listRef.add(s); // modify via the reference

        assertEquals(1, listener.getStatusList().size());
        assertSame(s, listener.getStatusList().get(0));
    }

    /** Verify the default implementation of {@link StatusListener#isResetResistant()}. */
    @Test
    public void testIsResetResistantDefaultImplementation() {
        StatusListenerAsList listener = new StatusListenerAsList();
        // The interface default returns false; we assert that contract.
        assertFalse("Default isResetResistant should be false", listener.isResetResistant());
    }
}
