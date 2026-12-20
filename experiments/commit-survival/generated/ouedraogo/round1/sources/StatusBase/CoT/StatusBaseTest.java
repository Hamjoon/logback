package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;

/**
 * Test suite for {@link StatusBase}.
 * Uses a minimal concrete implementation defined inside the test class.
 */
public class StatusBaseTest {

    /**
     * Minimal concrete subclass of the abstract {@link StatusBase}
     * so that we can instantiate objects for testing.
     */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    // -----------------------------------------------------------------
    // 1. Public method signatures (extracted from StatusBase)
    // -----------------------------------------------------------------
    // public synchronized void add(Status child)
    // public synchronized boolean hasChildren()
    // public synchronized Iterator<Status> iterator()
    // public synchronized boolean remove(Status statusToRemove)
    // public int getLevel()
    // public synchronized int getEffectiveLevel()
    // public String getMessage()
    // public Object getOrigin()
    // public Throwable getThrowable()
    // public long getTimestamp()
    // public String toString()
    // public boolean equals(Object o)
    // public int hashCode()

    // -----------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testAddAndHasChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        assertFalse("Initially has no children", parent.hasChildren());

        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);
        assertTrue("After adding a child, hasChildren() should be true", parent.hasChildren());
    }

    @Test
    public void testIteratorWhenEmpty() {
        SimpleStatus status = new SimpleStatus(Status.ERROR, "empty", null);
        Iterator<Status> it = status.iterator();
        assertNotNull(it);
        assertFalse("Iterator should have no elements for empty children list", it.hasNext());
    }

    @Test
    public void testIteratorWithChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "child1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "child2", null);
        parent.add(child1);
        parent.add(child2);

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child1, it.next());
        assertTrue(it.hasNext());
        assertSame(child2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testRemoveExistingChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);
        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());
    }

    @Test
    public void testRemoveNonExistingChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        assertFalse(parent.remove(child));
    }

    @Test
    public void testGetters() {
        Throwable t = new IllegalArgumentException("boom");
        SimpleStatus status = new SimpleStatus(Status.WARN, "msg", "originObj", t);

        assertEquals(Status.WARN, status.getLevel());
        assertEquals("msg", status.getMessage());
        assertEquals("originObj", status.getOrigin());
        assertSame(t, status.getThrowable());
        assertTrue(status.getTimestamp() > 0L);
    }

    @Test
    public void testEffectiveLevelWithoutChildren() {
        SimpleStatus status = new SimpleStatus(Status.WARN, "msg", null);
        assertEquals(Status.WARN, status.getEffectiveLevel());
    }

    @Test
    public void testEffectiveLevelWithHigherChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.ERROR, "child", null);
        parent.add(child);
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void testToStringVariations() {
        // case 1: only level and message
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "simple", null);
        assertThat(s1.toString(), containsString("INFO"));
        assertThat(s1.toString(), containsString("simple"));
        assertThat(s1.toString(), not(containsString("in")));

        // case 2: with origin
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "with origin", "MyOrigin");
        String str2 = s2.toString();
        assertThat(str2, containsString("WARN"));
        assertThat(str2, containsString("in MyOrigin"));
        assertThat(str2, containsString("with origin"));

        // case 3: with throwable
        Throwable t = new RuntimeException("failure");
        SimpleStatus s3 = new SimpleStatus(Status.ERROR, "with throwable", null, t);
        String str3 = s3.toString();
        assertThat(str3, containsString("ERROR"));
        assertThat(str3, containsString("with throwable"));
        assertThat(str3, containsString(t.toString()));
    }

    @Test
    public void testEqualsAndHashCode() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "same", null);
        // same reference -> true
        assertTrue(s1.equals(s1));

        // null -> false
        assertFalse(s1.equals(null));

        // different class -> false
        assertFalse(s1.equals("some string"));

        // different instance, same data but different timestamp -> false
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "same", null);
        assertFalse("Instances created at different times should not be equal", s1.equals(s2));

        // force same timestamp via reflection to test logical equality
        try {
            java.lang.reflect.Field tsField = StatusBase.class.getDeclaredField("timestamp");
            tsField.setAccessible(true);
            long commonTs = 123456789L;
            tsField.setLong(s1, commonTs);
            tsField.setLong(s2, commonTs);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // now they should be equal
        assertTrue("Instances with same level, message and timestamp should be equal", s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsException() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        parent.add(null); // should throw NPE
    }

    @Test
    public void testRemoveWhenChildrenListNeverCreated() {
        SimpleStatus status = new SimpleStatus(Status.WARN, "noChildren", null);
        // childrenList is null internally; remove should simply return false
        assertFalse(status.remove(new SimpleStatus(Status.INFO, "dummy", null)));
    }

    @Test
    public void testEffectiveLevelWithMultipleChildrenDifferentLevels() {
        SimpleStatus root = new SimpleStatus(Status.INFO, "root", null);
        SimpleStatus childA = new SimpleStatus(Status.WARN, "childA", null);
        SimpleStatus childB = new SimpleStatus(Status.ERROR, "childB", null);
        SimpleStatus childC = new SimpleStatus(Status.INFO, "childC", null);
        root.add(childA);
        root.add(childB);
        root.add(childC);
        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }

    @Test
    public void testToStringWhenOriginAndThrowableBothPresent() {
        Throwable t = new IllegalStateException("bad state");
        SimpleStatus status = new SimpleStatus(Status.WARN, "msg", "OriginObj", t);
        String txt = status.toString();

        assertThat(txt, containsString("WARN"));
        assertThat(txt, containsString("in OriginObj"));
        assertThat(txt, containsString("msg"));
        assertThat(txt, containsString(t.toString()));
    }

    @Test
    public void testHashCodeConsistency() {
        SimpleStatus s = new SimpleStatus(Status.ERROR, "hash", null);
        int first = s.hashCode();
        int second = s.hashCode();
        assertEquals(first, second);
    }
}
