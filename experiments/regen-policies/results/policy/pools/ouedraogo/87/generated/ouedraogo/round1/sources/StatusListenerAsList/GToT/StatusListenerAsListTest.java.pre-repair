/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.status.StatusListenerAsList}.
 *
 * The suite covers:
 * 1. Extraction of public methods.
 * 2. Basic functionality tests for each method.
 * 3. Edge‑case and exception‑handling tests.
 *
 * NOTE: The library only provides the {@code Status} interface; therefore a minimal
 * concrete implementation {@code SimpleStatus} is defined inside this test file.
 * This does **not** mock the interface – it provides a real object that satisfies
 * the contract required for the tests.
 */

package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Minimal concrete {@link Status} used only for testing {@link StatusListenerAsList}.
 */
class SimpleStatus implements Status {

    private final int level;
    private final String message;
    private final long timestamp;
    private final Object origin;
    private final Throwable throwable;
    private final List<Status> children = new ArrayList<>();

    SimpleStatus(int level, String message) {
        this(level, message, System.currentTimeMillis(), null, null);
    }

    SimpleStatus(int level, String message, long timestamp,
                 Object origin, Throwable throwable) {
        this.level = level;
        this.message = message;
        this.timestamp = timestamp;
        this.origin = origin;
        this.throwable = throwable;
    }

    // ----------------------------------------------------------------------
    // Status interface implementation (only the members used in tests)
    // ----------------------------------------------------------------------
    @Override public int INFO() { return 0; }
    @Override public int WARN() { return 1; }
    @Override public int ERROR() { return 2; }

    @Override public int getLevel() { return level; }

    @Override public int getEffectiveLevel() { return level; }

    @Override public Object getOrigin() { return origin; }

    @Override public String getMessage() { return message; }

    @Override public Throwable getThrowable() { return throwable; }

    @Override public Long getDate() { return timestamp; }

    @Override public long getTimestamp() { return timestamp; }

    @Override public boolean hasChildren() { return !children.isEmpty(); }

    @Override public void add(Status child) { children.add(child); }

    @Override public boolean remove(Status child) { return children.remove(child); }

    @Override public Iterator<Status> iterator() { return children.iterator(); }
}

/**
 * Test class for {@link StatusListenerAsList}.
 */
public class StatusListenerAsListTest {

    // ----------------------------------------------------------------------
    // 1. Extraction of public methods (for documentation / sanity)
    // ----------------------------------------------------------------------
    // public void addStatusEvent(Status status)
    // public List<Status> getStatusList()

    // ----------------------------------------------------------------------
    // 2. Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testInitialStatusListIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("The returned list must never be null", list);
        assertTrue("New listener should contain an empty list", list.isEmpty());
    }

    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s = new SimpleStatus(0, "first");
        listener.addStatusEvent(s);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after one add", 1, list.size());
        assertSame("The stored status should be the same instance that was added", s, list.get(0));
    }

    @Test
    public void testAddMultipleStatusesPreserveOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s1 = new SimpleStatus(0, "first");
        Status s2 = new SimpleStatus(1, "second");
        Status s3 = new SimpleStatus(2, "third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 3 after three adds", 3, list.size());
        assertThat(list, contains(s1, s2, s3));
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // ----------------------------------------------------------------------
    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        listener.addStatusEvent(null); // allowed – underlying list accepts null

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element must be null", list.get(0));
    }

    @Test
    public void testGetStatusListReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> external = listener.getStatusList();

        // Mutate the list via the external reference
        Status s = new SimpleStatus(0, "external");
        external.add(s);

        // Verify that the listener sees the change
        List<Status> internal = listener.getStatusList();
        assertEquals("Internal list should reflect external mutation", 1, internal.size());
        assertSame("Element should be the one added via external reference", s, internal.get(0));
    }

    @Test
    public void testStatusListIsModifiableAfterRetrieval() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s1 = new SimpleStatus(0, "a");
        Status s2 = new SimpleStatus(1, "b");
        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);

        List<Status> retrieved = listener.getStatusList();
        // Remove the first element
        retrieved.remove(0);

        // Verify that the listener's internal list reflects the removal
        List<Status> afterRemoval = listener.getStatusList();
        assertEquals("List size should be 1 after removal", 1, afterRemoval.size());
        assertSame("Remaining element should be the second status", s2, afterRemoval.get(0));
    }

    // ----------------------------------------------------------------------
    // 4. Defensive test – ensure that the listener does not expose
    //    the internal list as an immutable collection (the contract of
    //    the class is to expose the actual mutable list).
    // ----------------------------------------------------------------------
    @Test
    public void testAttemptToReplaceInternalListDoesNotAffectListener() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> original = listener.getStatusList();

        // Create a new list and try to assign it (this is impossible because
        // getStatusList returns the internal reference; this test simply
        // documents the behaviour).
        List<Status> newList = new ArrayList<>();
        newList.add(new SimpleStatus(0, "new"));
        // The following line would only reassign the local variable,
        // it does not affect the listener's internal state.
        original = newList;

        // Listener must still have its original (empty) list
        assertTrue("Listener's internal list must remain unchanged", listener.getStatusList().isEmpty());
    }
}
