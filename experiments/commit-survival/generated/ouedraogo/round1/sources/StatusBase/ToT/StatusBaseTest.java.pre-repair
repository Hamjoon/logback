package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Iterator;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>add, hasChildren, iterator, remove</li>
 *   <li>getLevel, getEffectiveLevel</li>
 *   <li>getMessage, getOrigin, getThrowable, getTimestamp</li>
 *   <li>toString, equals, hashCode</li>
 * </ul>
 *
 * A minimal concrete implementation {@code SimpleStatus} is defined inside the test
 * because {@code StatusBase} is abstract.
 */
public class StatusBaseTest {

    /** Simple concrete subclass used only for testing. */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    /** Helper to force a given timestamp via reflection (used for equals / hashCode tests). */
    private static void setTimestamp(StatusBase status, long ts) {
        try {
            Field f = StatusBase.class.getDeclaredField("timestamp");
            f.setAccessible(true);
            f.setLong(status, ts);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -------------------------------------------------------------------------
    // add / hasChildren / iterator / remove
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndHasChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);

        assertFalse(parent.hasChildren());

        parent.add(child);
        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        parent.add(null); // should throw
    }

    @Test
    public void testRemoveExistingChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);

        boolean removed = parent.remove(child);
        assertTrue("Child should have been removed", removed);
        assertFalse(parent.hasChildren());
    }

    @Test
    public void testRemoveNonExistingChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        // never added
        assertFalse(parent.remove(child));
    }

    @Test
    public void testIteratorEmpty() {
        SimpleStatus status = new SimpleStatus(Status.INFO, "solo", null);
        Iterator<Status> it = status.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    // getLevel / getEffectiveLevel
    // -------------------------------------------------------------------------

    @Test
    public void testGetLevel() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "msg", null);
        assertEquals(Status.WARN, s.getLevel());
    }

    @Test
    public void testEffectiveLevel_NoChildren() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        assertEquals(Status.INFO, s.getEffectiveLevel());
    }

    @Test
    public void testEffectiveLevel_WithChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "c1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "c2", null);
        parent.add(child1);
        parent.add(child2);
        // max level among INFO, WARN, ERROR => ERROR
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void testEffectiveLevel_RecursiveChildren() {
        SimpleStatus root = new SimpleStatus(Status.INFO, "root", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        SimpleStatus grandChild = new SimpleStatus(Status.ERROR, "grand", null);
        child.add(grandChild);
        root.add(child);
        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }

    // -------------------------------------------------------------------------
    // getters
    // -------------------------------------------------------------------------

    @Test
    public void testGetters() {
        Throwable t = new IllegalArgumentException("bad");
        SimpleStatus s = new SimpleStatus(Status.WARN, "testMessage", "originObject", t);

        assertEquals(Status.WARN, s.getLevel());
        assertEquals("testMessage", s.getMessage());
        assertEquals("originObject", s.getOrigin());
        assertSame(t, s.getThrowable());
        assertTrue("Timestamp should be > 0", s.getTimestamp() > 0);
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    public void testToString_InfoWithoutOriginOrThrowable() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "all good", null);
        String str = s.toString();
        assertThat(str, startsWith("INFO"));
        assertThat(str, containsString("all good"));
        assertThat(str, not(containsString("in")));
        assertThat(str, not(containsString("java.lang.")));
    }

    @Test
    public void testToString_WarnWithOrigin() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "be careful", "MyClass");
        String str = s.toString();
        assertThat(str, startsWith("WARN"));
        assertThat(str, containsString("in MyClass -"));
        assertThat(str, containsString("be careful"));
    }

    @Test
    public void testToString_ErrorWithThrowable() {
        Throwable ex = new RuntimeException("boom");
        SimpleStatus s = new SimpleStatus(Status.ERROR, "failed", null, ex);
        String str = s.toString();
        assertThat(str, startsWith("ERROR"));
        assertThat(str, containsString("failed"));
        assertThat(str, containsString(ex.toString()));
    }

    // -------------------------------------------------------------------------
    // equals & hashCode
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCode_SameValues() throws Exception {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "same", null);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "same", null);

        // force identical timestamps
        long fixedTs = 123456789L;
        setTimestamp(s1, fixedTs);
        setTimestamp(s2, fixedTs);

        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testEquals_DifferentLevel() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", null);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "msg", null);
        setTimestamp(s1, 1000L);
        setTimestamp(s2, 1000L);
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testEquals_DifferentMessage() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg1", null);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg2", null);
        setTimestamp(s1, 2000L);
        setTimestamp(s2, 2000L);
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testEquals_DifferentTimestamp() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", null);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg", null);
        setTimestamp(s1, 1L);
        setTimestamp(s2, 2L);
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        assertFalse(s.equals(null));
        assertFalse(s.equals("some string"));
    }

    // -------------------------------------------------------------------------
    // Additional edge cases
    // -------------------------------------------------------------------------

    @Test
    public void testAddMultipleChildrenOrderPreserved() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "p", null);
        SimpleStatus c1 = new SimpleStatus(Status.WARN, "c1", null);
        SimpleStatus c2 = new SimpleStatus(Status.ERROR, "c2", null);
        parent.add(c1);
        parent.add(c2);

        Iterator<Status> it = parent.iterator();
        assertSame(c1, it.next());
        assertSame(c2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testHasChildrenAfterRemoveAll() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "p", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "c", null);
        parent.add(child);
        assertTrue(parent.hasChildren());
        parent.remove(child);
        assertFalse(parent.hasChildren());
    }
}
