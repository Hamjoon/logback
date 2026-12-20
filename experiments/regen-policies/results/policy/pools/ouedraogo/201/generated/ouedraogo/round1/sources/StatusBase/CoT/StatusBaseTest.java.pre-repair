package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Test suite for {@link StatusBase}.
 * The abstract class is exercised through a simple concrete subclass defined
 * inside this test file.
 */
public class StatusBaseTest {

    /** Simple concrete implementation of the abstract {@link StatusBase}. */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }

        /** Constructor used only for equality tests where we want to control the timestamp. */
        SimpleStatus(int level, String msg, Object origin, long timestamp) {
            super(level, msg, origin);
            this.timestamp = timestamp;
        }

        // No additional behaviour – all methods are inherited from StatusBase.
    }

    /**
     * ----------------------------------------------------------------------
     * List of public methods (including signatures) extracted from StatusBase
     * ----------------------------------------------------------------------
     *
     * public synchronized void add(Status child)
     * public synchronized boolean hasChildren()
     * public synchronized Iterator<Status> iterator()
     * public synchronized boolean remove(Status statusToRemove)
     * public int getLevel()
     * public synchronized int getEffectiveLevel()
     * public String getMessage()
     * public Object getOrigin()
     * public Throwable getThrowable()
     * public long getTimestamp()
     * public String toString()
     * public boolean equals(Object o)
     * public int hashCode()
     *
     */

    /* --------------------------------------------------------------------
     * Basic functional tests for each public method
     * -------------------------------------------------------------------- */

    @Test
    public void testAddAndHasChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        assertFalse(parent.hasChildren());

        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);

        assertTrue(parent.hasChildren());
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        parent.add(null); // should throw NPE
    }

    @Test
    public void testIteratorWhenEmpty() {
        SimpleStatus status = new SimpleStatus(Status.INFO, "no children", null);
        Iterator<Status> it = status.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    public void testRemoveWhenNoChildrenReturnsFalse() {
        SimpleStatus status = new SimpleStatus(Status.INFO, "no children", null);
        SimpleStatus dummy = new SimpleStatus(Status.WARN, "dummy", null);
        assertFalse(status.remove(dummy));
    }

    @Test
    public void testRemoveExistingChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);
        assertTrue(parent.hasChildren());

        boolean removed = parent.remove(child);
        assertTrue(removed);
        assertFalse(parent.hasChildren());
    }

    @Test
    public void testGetLevel() {
        SimpleStatus s = new SimpleStatus(Status.ERROR, "error status", null);
        assertEquals(Status.ERROR, s.getLevel());
    }

    @Test
    public void testGetEffectiveLevel_NoChildren() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "warn status", null);
        assertEquals(Status.WARN, s.getEffectiveLevel());
    }

    @Test
    public void testGetEffectiveLevel_WithHigherChild() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "child1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "child2", null);
        parent.add(child1);
        parent.add(child2);
        // The effective level should be the maximum among parent and its children
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void testGetMessageOriginThrowable() {
        Throwable t = new IllegalArgumentException("bad");
        SimpleStatus s = new SimpleStatus(Status.ERROR, "msg", "originObj", t);
        assertEquals("msg", s.getMessage());
        assertEquals("originObj", s.getOrigin());
        assertSame(t, s.getThrowable());
    }

    @Test
    public void testGetTimestampIsSet() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        long now = System.currentTimeMillis();
        assertTrue(Math.abs(now - s.getTimestamp()) < 100); // within 100ms
    }

    @Test
    public void testToStringFormatting() {
        // case 1: INFO level, null origin, no throwable
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "info message", null);
        assertThat(s1.toString(), containsString("INFO"));
        assertThat(s1.toString(), containsString("info message"));
        assertFalse(s1.toString().contains("in"));

        // case 2: WARN level, non‑null origin, with throwable
        Throwable t = new RuntimeException("boom");
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "warn message", "MyOrigin", t);
        String str2 = s2.toString();
        assertThat(str2, containsString("WARN"));
        assertThat(str2, containsString("in MyOrigin"));
        assertThat(str2, containsString("warn message"));
        assertThat(str2, containsString(t.toString()));
    }

    @Test
    public void testEqualsAndHashCode_SameInstance() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        assertTrue(s.equals(s));
        assertEquals(s.hashCode(), s.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_DifferentClass() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        assertFalse(s.equals("a string"));
    }

    @Test
    public void testEqualsAndHashCode_SameContentSameTimestamp() {
        long fixedTs = 123456789L;
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "same", null, fixedTs);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "same", null, fixedTs);
        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testEquals_DifferentLevel() {
        long ts = 111L;
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", null, ts);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "msg", null, ts);
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testEquals_DifferentMessage() {
        long ts = 222L;
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg1", null, ts);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg2", null, ts);
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testEquals_DifferentTimestamp() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", null, 1000L);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg", null, 2000L);
        assertFalse(s1.equals(s2));
    }

    /* --------------------------------------------------------------------
     * Edge‑case and exception handling tests
     * -------------------------------------------------------------------- */

    @Test
    public void testAddMultipleChildrenAndIterationOrder() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus childA = new SimpleStatus(Status.WARN, "A", null);
        SimpleStatus childB = new SimpleStatus(Status.ERROR, "B", null);
        SimpleStatus childC = new SimpleStatus(Status.INFO, "C", null);

        parent.add(childA);
        parent.add(childB);
        parent.add(childC);

        List<Status> iterated = new ArrayList<>();
        for (Iterator<Status> it = parent.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }
        assertEquals(3, iterated.size());
        assertEquals(childA, iterated.get(0));
        assertEquals(childB, iterated.get(1));
        assertEquals(childC, iterated.get(2));
    }

    @Test
    public void testEffectiveLevel_RecursiveChildren() {
        // parent -> child1 -> grandChild
        SimpleStatus grandChild = new SimpleStatus(Status.ERROR, "grand", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "child1", null);
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);

        child1.add(grandChild);
        parent.add(child1);

        // The effective level should propagate up the hierarchy
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
        assertEquals(Status.ERROR, child1.getEffectiveLevel());
        assertEquals(Status.ERROR, grandChild.getEffectiveLevel());
    }

    @Test
    public void testRemoveChildNotPresentReturnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        // No child added yet
        assertFalse(parent.remove(child));
    }

    @Test
    public void testToString_WithNullMessage() {
        // Although the constructor does not prevent null messages, we test the behaviour.
        SimpleStatus s = new SimpleStatus(Status.INFO, null, null);
        String result = s.toString();
        // Expected to contain the level and the literal "null" string for the message.
        assertThat(result, containsString("INFO"));
        assertThat(result, containsString("null"));
    }

    @Test
    public void testHashCodeConsistency() {
        long ts = 5555L;
        SimpleStatus s1 = new SimpleStatus(Status.WARN, "consistent", null, ts);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "consistent", null, ts);
        assertEquals(s1.hashCode(), s2.hashCode());

        // Changing a field that participates in hashCode should change the hash.
        SimpleStatus s3 = new SimpleStatus(Status.ERROR, "consistent", null, ts);
        assertNotEquals(s1.hashCode(), s3.hashCode());
    }
}
