package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 *  • basic functionality of {@code addStatusEvent} and {@code getStatusList}
 *  • edge‑case handling such as adding {@code null}
 *  • mutability of the list returned by {@code getStatusList}
 *  • order preservation when multiple {@link Status} objects are added
 *
 * A tiny concrete {@link Status} implementation ( {@code SimpleStatus} ) is
 * provided inside the test file because the library only exposes the {@code Status}
 * interface.  This implementation supplies the minimal behaviour required for
 * the tests and does not depend on any other Logback classes.
 */
public class StatusListenerAsListTest {

    /** Simple concrete implementation of {@link Status} for testing purposes. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return timestamp; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // The constants defined in the interface are public static final,
        // but they are not accessible through an instance.  They are replicated
        // here for readability.
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;
    }

    /** Helper to create a Status with a distinct message for easier assertions. */
    private SimpleStatus makeStatus(String msg) {
        return new SimpleStatus(SimpleStatus.INFO, msg);
    }

    // -------------------------------------------------------------------------
    //  Basic behaviour tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetStatusListInitiallyEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();

        assertNotNull("Returned list should never be null", list);
        assertTrue("List should be empty initially", list.isEmpty());
    }

    @Test
    public void testAddStatusEventAddsToList() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s = makeStatus("first event");

        listener.addStatusEvent(s);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after one add", 1, list.size());
        assertSame("The stored element should be the same instance that was added", s, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreservesOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s1 = makeStatus("event 1");
        SimpleStatus s2 = makeStatus("event 2");
        SimpleStatus s3 = makeStatus("event 3");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 3 after three adds", 3, list.size());
        assertSame("First element should be the first added", s1, list.get(0));
        assertSame("Second element should be the second added", s2, list.get(1));
        assertSame("Third element should be the third added", s3, list.get(2));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // Adding null is legal for ArrayList; we verify that the listener stores it.
        listener.addStatusEvent(null);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    @Test
    public void testGetStatusListReturnsMutableReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        SimpleStatus s = makeStatus("direct add");

        List<Status> list = listener.getStatusList();
        // Directly modify the returned list
        list.add(s);

        // The listener's internal list should reflect the change because the
        // getter returns the actual mutable list, not a copy.
        List<Status> internal = listener.getStatusList();
        assertEquals("Internal list should contain the element added via the exposed reference", 1, internal.size());
        assertSame("Element should be the one added directly", s, internal.get(0));
    }

    @Test
    public void testGetStatusListIsSameInstance() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> firstCall = listener.getStatusList();
        List<Status> secondCall = listener.getStatusList();

        assertSame("Multiple calls to getStatusList should return the same List instance", firstCall, secondCall);
    }

    // -------------------------------------------------------------------------
    //  Verification of default interface method (optional sanity check)
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultIsResetResistantIsFalse() {
        StatusListenerAsList listener = new StatusListenerAsList();
        // The default implementation in the interface returns false.
        assertFalse("Default isResetResistant should be false", listener.isResetResistant());
    }
}
