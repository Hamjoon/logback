package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 * The tests cover construction, child handling, effective level calculation,
 * string representation, equality, hash code and the iterator contract.
 */
public class StatusBaseTest {

    /**
     * Simple concrete implementation of the abstract {@link StatusBase}
     * used only for testing purposes.
     */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        TestStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    @Test
    public void constructor_initialisesAllFields() {
        int level = Status.WARN;
        String msg = "test message";
        Object origin = new Object();
        Throwable t = new IllegalArgumentException("bad arg");

        TestStatus status = new TestStatus(level, msg, origin, t);

        assertEquals(level, status.getLevel());
        assertEquals(msg, status.getMessage());
        assertSame(origin, status.getOrigin());
        assertSame(t, status.getThrowable());
        // timestamp must be set to a value close to now
        long now = System.currentTimeMillis();
        assertTrue("timestamp should be recent", status.getTimestamp() >= now - 1000 && status.getTimestamp() <= now + 1000);
        assertFalse(status.hasChildren());
    }

    @Test(expected = NullPointerException.class)
    public void add_nullChild_throwsNPE() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        parent.add(null); // should throw
    }

    @Test
    public void add_child_isStoredAndIterated() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus child = new TestStatus(Status.ERROR, "child", null);

        assertFalse(parent.hasChildren());
        parent.add(child);
        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void remove_child_behaviour() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus child1 = new TestStatus(Status.WARN, "c1", null);
        TestStatus child2 = new TestStatus(Status.ERROR, "c2", null);

        // remove when list is null -> false
        assertFalse(parent.remove(child1));

        parent.add(child1);
        parent.add(child2);
        assertTrue(parent.hasChildren());

        // remove existing
        assertTrue(parent.remove(child1));
        // child2 should still be present
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child2, it.next());
        assertFalse(it.hasNext());

        // remove non‑existing
        assertFalse(parent.remove(child1));
    }

    @Test
    public void getEffectiveLevel_returnsMaximumLevelRecursively() {
        TestStatus root = new TestStatus(Status.INFO, "root", null);
        TestStatus child = new TestStatus(Status.WARN, "child", null);
        TestStatus grandChild = new TestStatus(Status.ERROR, "grand", null);

        root.add(child);
        child.add(grandChild);

        // root level INFO, child WARN, grandChild ERROR => max = ERROR
        assertEquals(Status.ERROR, root.getEffectiveLevel());
        // child's effective level should also be ERROR because of its child
        assertEquals(Status.ERROR, child.getEffectiveLevel());
        // leaf's effective level is its own level
        assertEquals(Status.ERROR, grandChild.getEffectiveLevel());
    }

    @Test
    public void toString_includesLevelOriginMessageAndThrowable() {
        String originStr = "MyOrigin";
        String msg = "Something happened";
        Throwable t = new RuntimeException("boom");
        TestStatus status = new TestStatus(Status.WARN, msg, originStr, t);

        String s = status.toString();

        // Expected pattern: "WARN in MyOrigin - Something happened java.lang.RuntimeException: boom"
        assertThat(s, startsWith("WARN"));
        assertThat(s, containsString("in " + originStr));
        assertThat(s, containsString("- " + msg));
        assertThat(s, containsString(t.toString()));
    }

    @Test
    public void toString_withoutOriginOrThrowable() {
        TestStatus status = new TestStatus(Status.INFO, "msg", null);
        String s = status.toString();

        // Should be "INFO msg"
        assertEquals("INFO msg", s);
    }

    @Test
    public void equals_and_hashCode_behaviour() {
        int level = Status.WARN;
        String msg = "same message";
        Object origin = new Object();

        TestStatus s1 = new TestStatus(level, msg, origin);
        TestStatus s2 = new TestStatus(level, msg, origin);

        // Normal objects have different timestamps, so they are NOT equal
        assertNotEquals(s1, s2);
        assertNotEquals(s1.hashCode(), s2.hashCode());

        // Align timestamps to make them equal
        long fixedTs = System.currentTimeMillis();
        s1.timestamp = fixedTs;
        s2.timestamp = fixedTs;

        // Now they should be equal (origin is not part of equals)
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        // Different level
        TestStatus s3 = new TestStatus(Status.ERROR, msg, origin);
        s3.timestamp = fixedTs;
        assertNotEquals(s1, s3);

        // Different message
        TestStatus s4 = new TestStatus(level, "different", origin);
        s4.timestamp = fixedTs;
        assertNotEquals(s1, s4);
    }

    @Test
    public void iterator_returnsEmpty_whenNoChildren() {
        TestStatus status = new TestStatus(Status.INFO, "no kids", null);
        Iterator<Status> it = status.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    public void getters_returnExpectedValues() {
        int level = Status.ERROR;
        String msg = "msg";
        String origin = "origin";
        Throwable t = new IllegalStateException("state");

        TestStatus status = new TestStatus(level, msg, origin, t);

        assertEquals(level, status.getLevel());
        assertEquals(msg, status.getMessage());
        assertEquals(origin, status.getOrigin());
        assertEquals(t, status.getThrowable());
        assertEquals(status.timestamp, status.getTimestamp());
    }
}
