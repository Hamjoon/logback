package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 * The tests use a minimal concrete subclass created via an anonymous class
 * because {@code StatusBase} is abstract.
 */
public class StatusBaseTest {

    /** Helper to create a concrete {@code StatusBase} instance. */
    private StatusBase newStatus(int level, String msg, Object origin) {
        return new StatusBase(level, msg, origin) { };
    }

    /** Helper to create a concrete {@code StatusBase} instance with a throwable. */
    private StatusBase newStatus(int level, String msg, Object origin, Throwable t) {
        return new StatusBase(level, msg, origin, t) { };
    }

    // -------------------------------------------------------------------------
    // Constructor & basic getters
    // -------------------------------------------------------------------------

    @Test
    public void constructorInitialisesAllFields() {
        int level = Status.ERROR;
        String msg = "something went wrong";
        Object origin = this;
        Throwable t = new IllegalArgumentException("bad arg");

        StatusBase s = newStatus(level, msg, origin, t);

        assertEquals(level, s.getLevel());
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(t, s.getThrowable());
        assertTrue("timestamp should be set to a recent time",
                s.getTimestamp() <= System.currentTimeMillis());
        assertFalse(s.hasChildren());
    }

    // -------------------------------------------------------------------------
    // add(Status) – normal and error cases
    // -------------------------------------------------------------------------

    @Test
    public void addChildMakesHasChildrenTrueAndIteratorReturnsIt() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child = newStatus(Status.WARN, "child", null);

        parent.add(child);

        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void addNullChildThrowsNPE() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        parent.add(null);
    }

    // -------------------------------------------------------------------------
    // remove(Status) – normal and edge cases
    // -------------------------------------------------------------------------

    @Test
    public void removeExistingChildReturnsTrueAndActuallyRemovesIt() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child = newStatus(Status.WARN, "child", null);
        parent.add(child);

        boolean removed = parent.remove(child);
        assertTrue(removed);
        assertFalse(parent.hasChildren());
        assertFalse(parent.iterator().hasNext());
    }

    @Test
    public void removeNonExistingChildReturnsFalse() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child1 = newStatus(Status.WARN, "child1", null);
        StatusBase child2 = newStatus(Status.ERROR, "child2", null);
        parent.add(child1);

        assertFalse(parent.remove(child2));
        // still has the original child
        assertTrue(parent.hasChildren());
    }

    @Test
    public void removeWhenNoChildrenReturnsFalse() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase orphan = newStatus(Status.WARN, "orphan", null);
        assertFalse(parent.remove(orphan));
    }

    // -------------------------------------------------------------------------
    // getEffectiveLevel – propagation and recursion
    // -------------------------------------------------------------------------

    @Test
    public void effectiveLevelIsMaximumOfSelfAndChildren() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase childLow = newStatus(Status.WARN, "childLow", null);
        StatusBase childHigh = newStatus(Status.ERROR, "childHigh", null);
        parent.add(childLow);
        parent.add(childHigh);

        // ERROR > WARN > INFO, so effective level should be ERROR
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void effectiveLevelRecursesIntoGrandChildren() {
        StatusBase root = newStatus(Status.INFO, "root", null);
        StatusBase intermediate = newStatus(Status.WARN, "intermediate", null);
        StatusBase leaf = newStatus(Status.ERROR, "leaf", null);

        root.add(intermediate);
        intermediate.add(leaf);

        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }

    // -------------------------------------------------------------------------
    // toString – format variations
    // -------------------------------------------------------------------------

    @Test
    public void toStringIncludesLevelAndMessageOnlyWhenNoOriginOrThrowable() {
        StatusBase s = newStatus(Status.WARN, "just a warning", null);
        String str = s.toString();

        assertThat(str, startsWith("WARN"));
        assertThat(str, not(containsString("in")));
        assertThat(str, containsString("just a warning"));
        assertThat(str, not(containsString("java.lang.")));
    }

    @Test
    public void toStringIncludesOriginWhenProvided() {
        Object origin = "MyOrigin";
        StatusBase s = newStatus(Status.INFO, "info message", origin);
        String str = s.toString();

        assertThat(str, startsWith("INFO"));
        assertThat(str, containsString("in MyOrigin -"));
        assertThat(str, containsString("info message"));
    }

    @Test
    public void toStringIncludesThrowableWhenPresent() {
        Throwable t = new IllegalStateException("boom");
        StatusBase s = newStatus(Status.ERROR, "failure", null, t);
        String str = s.toString();

        assertThat(str, startsWith("ERROR"));
        assertThat(str, containsString("failure"));
        assertThat(str, containsString(t.toString()));
    }

    // -------------------------------------------------------------------------
    // equals & hashCode – contract verification
    // -------------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndHandlesNullAndDifferentClass() {
        StatusBase s = newStatus(Status.INFO, "msg", null);
        assertTrue(s.equals(s)); // reflexive
        assertFalse(s.equals(null));
        assertFalse(s.equals("a string"));
    }

    @Test
    public void equalsConsidersLevelMessageAndTimestamp() throws InterruptedException {
        // Create two objects with identical level and message, but different timestamps
        StatusBase s1 = newStatus(Status.WARN, "same", null);
        // Ensure a different timestamp by sleeping a millisecond
        Thread.sleep(2);
        StatusBase s2 = newStatus(Status.WARN, "same", null);

        assertFalse(s1.equals(s2));
        assertFalse(s2.equals(s1));
    }

    @Test
    public void equalsReturnsTrueForObjectsWithSameStateAndTimestamp() {
        // Force same timestamp by creating objects back‑to‑back and capturing the timestamp manually
        long now = System.currentTimeMillis();
        StatusBase s1 = new StatusBase(Status.INFO, "msg", null) {
            {
                this.timestamp = now;
            }
        };
        StatusBase s2 = new StatusBase(Status.INFO, "msg", null) {
            {
                this.timestamp = now;
            }
        };
        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        StatusBase s1 = newStatus(Status.ERROR, "critical", null);
        StatusBase s2 = new StatusBase(Status.ERROR, "critical", null) {
            {
                this.timestamp = s1.getTimestamp(); // align timestamp
            }
        };
        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    // -------------------------------------------------------------------------
    // iterator – empty list handling
    // -------------------------------------------------------------------------

    @Test
    public void iteratorReturnsEmptyWhenNoChildren() {
        StatusBase s = newStatus(Status.INFO, "lonely", null);
        Iterator<Status> it = s.iterator();
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    // Thread‑safety sanity checks (basic, not exhaustive)
    // -------------------------------------------------------------------------

    @Test
    public void concurrentAddDoesNotThrowAndResultsInChildren() throws Exception {
        final StatusBase parent = newStatus(Status.INFO, "parent", null);
        final StatusBase child = newStatus(Status.WARN, "child", null);

        Thread t1 = new Thread(() -> parent.add(child));
        Thread t2 = new Thread(() -> parent.add(child));

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // Both adds are allowed (duplicates are not prevented by the implementation)
        int count = 0;
        Iterator<Status> it = parent.iterator();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals(2, count);
    }
}
