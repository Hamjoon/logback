package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Basic functionality (adding statuses, retrieving the list)</li>
 *   <li>Edge cases such as adding {@code null}</li>
 *   <li>Reference semantics of {@code getStatusList()}</li>
 * </ul>
 */
public class StatusListenerAsListTest {

    /** Simple concrete implementation of {@link Status} for testing purposes. */
    private static class TestStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        TestStatus(int level, String message) {
            this(level, message, null);
        }

        TestStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int INFO = 0;
        @Override public int WARN = 1;
        @Override public int ERROR = 2;

        @Override public int getLevel() {
            return level;
        }

        @Override public int getEffectiveLevel() {
            return level;
        }

        @Override public Object getOrigin() {
            return this;
        }

        @Override public String getMessage() {
            return message;
        }

        @Override public Throwable getThrowable() {
            return throwable;
        }

        @Override public Long getDate() {
            return null;
        }

        @Override public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override public boolean hasChildren() {
            return false;
        }

        @Override public void add(Status child) {
            // No‑op for simple test implementation
        }

        @Override public boolean remove(Status child) {
            return false;
        }

        @Override public Iterator<Status> iterator() {
            return java.util.Collections.emptyIterator();
        }
    }

    /** 1. Verify that the class initially holds an empty list. */
    @Test
    public void testInitialListIsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();

        assertNotNull("The status list should never be null", list);
        assertTrue("The status list should be empty initially", list.isEmpty());
    }

    /** 2. Adding a single {@link Status} should store it in the internal list. */
    @Test
    public void testAddSingleStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s = new TestStatus(Status.INFO, "single event");

        listener.addStatusEvent(s);
        List<Status> list = listener.getStatusList();

        assertEquals("List size should be 1 after one addition", 1, list.size());
        assertSame("The stored status should be the same instance that was added", s, list.get(0));
    }

    /** 3. Adding multiple statuses preserves insertion order. */
    @Test
    public void testAddMultipleStatusesOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s1 = new TestStatus(Status.INFO, "first");
        Status s2 = new TestStatus(Status.WARN, "second");
        Status s3 = new TestStatus(Status.ERROR, "third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 3 after three additions", 3, list.size());
        assertSame(s1, list.get(0));
        assertSame(s2, list.get(1));
        assertSame(s3, list.get(2));
    }

    /** 4. Adding {@code null} is allowed (the underlying list accepts null values). */
    @Test
    public void testAddNullStatus() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // No exception should be thrown
        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    /** 5. The list returned by {@code getStatusList()} is the actual internal list,
     *    therefore external modifications affect the listener's state. */
    @Test
    public void testGetStatusListReferenceMutability() {
        StatusListenerAsList listener = new StatusListenerAsList();
        Status s = new TestStatus(Status.WARN, "mutable test");

        List<Status> externalRef = listener.getStatusList();
        externalRef.add(s); // modify via the reference

        // The listener should now reflect the added status
        List<Status> internalList = listener.getStatusList();
        assertEquals("Internal list should reflect external modifications", 1, internalList.size());
        assertSame(s, internalList.get(0));
    }

    /** 6. Verify that the class implements the {@link StatusListener} interface correctly. */
    @Test
    public void testImplementsStatusListener() {
        StatusListenerAsList listener = new StatusListenerAsList();
        assertTrue("StatusListenerAsList should be an instance of StatusListener",
                listener instanceof StatusListener);
    }

    /** 7. Ensure that the default method {@code isResetResistant()} from the interface
     *     behaves as defined (it returns false by default). */
    @Test
    public void testDefaultIsResetResistant() {
        StatusListenerAsList listener = new StatusListenerAsList();
        assertFalse("Default isResetResistant() should return false", listener.isResetResistant());
    }
}
