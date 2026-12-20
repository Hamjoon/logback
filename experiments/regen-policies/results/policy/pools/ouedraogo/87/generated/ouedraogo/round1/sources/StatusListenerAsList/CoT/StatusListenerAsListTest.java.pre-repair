package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal behaviour (adding statuses, retrieving the list)</li>
 *   <li>Edge cases such as adding {@code null}</li>
 *   <li>Interaction with the default method {@code isResetResistant()}</li>
 *   <li>Mutability of the returned list</li>
 * </ul>
 */
public class StatusListenerAsListTest {

    /**
     * Simple concrete implementation of {@link Status} used for testing.
     * All methods return fixed or trivial values – the only purpose is to have
     * a real object that can be stored in the list.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final int level;

        SimpleStatus(String message, int level) {
            this.message = message;
            this.level = level;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return new Iterator<Status>() {
            @Override public boolean hasNext() { return false; }
            @Override public Status next() { return null; }
        }; }
    }

    // -----------------------------------------------------------------------
    // 1. Public method signatures extracted from StatusListenerAsList
    // -----------------------------------------------------------------------
    // public void addStatusEvent(Status status)
    // public List<Status> getStatusList()

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testAddStatusEventAddsToList() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s = new SimpleStatus("test", 0);
        listener.addStatusEvent(s);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after one add", 1, list.size());
        assertSame("Stored status should be the same instance that was added", s, list.get(0));
    }

    @Test
    public void testGetStatusListReturnsSameInstance() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> firstCall = listener.getStatusList();
        List<Status> secondCall = listener.getStatusList();

        assertSame("Multiple calls to getStatusList() should return the same List instance", firstCall, secondCall);
    }

    @Test
    public void testAddMultipleStatusesPreservesOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = new SimpleStatus("first", 0);
        SimpleStatus s2 = new SimpleStatus("second", 1);
        SimpleStatus s3 = new SimpleStatus("third", 2);

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> list = listener.getStatusList();
        assertThat(list, contains(s1, s2, s3));
    }

    @Test
    public void testIsResetResistantDefaultImplementation() {
        StatusListenerAsList listener = new StatusListenerAsList();
        // The default method in StatusListener returns false.
        assertFalse("Default isResetResistant() should be false", listener.isResetResistant());
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case tests
    // -----------------------------------------------------------------------

    @Test
    public void testAddNullStatusIsAllowed() {
        StatusListenerAsList listener = new StatusListenerAsList();
        listener.addStatusEvent(null);   // ArrayList permits null entries

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    @Test
    public void testReturnedListIsMutableAndAffectsInternalState() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s = new SimpleStatus("mutable", 0);
        listener.addStatusEvent(s);

        List<Status> external = listener.getStatusList();
        external.clear();   // mutate the list obtained from the listener

        assertTrue("Clearing the returned list should also clear the listener's internal list",
                listener.getStatusList().isEmpty());
    }

    @Test
    public void testAddingAfterExternalModificationKeepsConsistency() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = new SimpleStatus("first", 0);
        listener.addStatusEvent(s1);

        // Obtain the list and modify it directly
        List<Status> external = listener.getStatusList();
        external.remove(s1);

        // Now add another status via the listener API
        SimpleStatus s2 = new SimpleStatus("second", 1);
        listener.addStatusEvent(s2);

        List<Status> finalList = listener.getStatusList();
        assertEquals("List should contain exactly one element after removal and new add", 1, finalList.size());
        assertSame("The remaining element should be the second status added", s2, finalList.get(0));
    }

    // -----------------------------------------------------------------------
    // 4. Defensive test – verify that the internal list is never null
    // -----------------------------------------------------------------------

    @Test
    public void testGetStatusListNeverReturnsNull() {
        StatusListenerAsList listener = new StatusListenerAsList();
        assertNotNull("getStatusList() must never return null", listener.getStatusList());
    }
}
