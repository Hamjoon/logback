package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (including getters, mutators and utility methods)</li>
 *   <li>Typical use cases</li>
 *   <li>Edge‑case handling (null arguments, empty collections, recursion)</li>
 *   <li>Exception scenarios (NullPointerException from {@code add(null)})</li>
 *   <li>Correctness of {@code equals()}, {@code hashCode()} and {@code toString()}</li>
 * </ul>
 *
 * A minimal concrete subclass {@code SimpleStatus} is defined inside the test class
 * because {@code StatusBase} is abstract.
 */
public class StatusBaseTest {

    /** Simple concrete implementation of {@link StatusBase} used only for testing. */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    /** Helper to force a given timestamp on a {@link StatusBase} instance (used for equals / hashCode). */
    private static void setTimestamp(StatusBase sb, long ts) {
        try {
            Field f = StatusBase.class.getDeclaredField("timestamp");
            f.setAccessible(true);
            f.setLong(sb, ts);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -------------------------------------------------------------------------
    //  Tests for add(Status)
    // -------------------------------------------------------------------------

    @Test
    public void add_ShouldAddChildAndMakeHasChildrenTrue() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", "origin");
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        assertFalse(parent.hasChildren());

        parent.add(child);
        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
    }

    @Test(expected = NullPointerException.class)
    public void add_NullChild_ShouldThrowNPE() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        parent.add(null); // must throw
    }

    // -------------------------------------------------------------------------
    //  Tests for hasChildren()
    // -------------------------------------------------------------------------

    @Test
    public void hasChildren_WhenNoChildren_ReturnsFalse() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        assertFalse(s.hasChildren());
    }

    @Test
    public void hasChildren_WhenChildrenExist_ReturnsTrue() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        parent.add(new SimpleStatus(Status.WARN, "child", null));
        assertTrue(parent.hasChildren());
    }

    // -------------------------------------------------------------------------
    //  Tests for iterator()
    // -------------------------------------------------------------------------

    @Test
    public void iterator_NoChildren_ReturnsEmptyIterator() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", null);
        Iterator<Status> it = s.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    @Test
    public void iterator_WithChildren_ReturnsAllChildrenInInsertionOrder() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus c1 = new SimpleStatus(Status.WARN, "c1", null);
        SimpleStatus c2 = new SimpleStatus(Status.ERROR, "c2", null);
        parent.add(c1);
        parent.add(c2);

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(c1, it.next());
        assertTrue(it.hasNext());
        assertSame(c2, it.next());
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    //  Tests for remove(Status)
    // -------------------------------------------------------------------------

    @Test
    public void remove_WhenNoChildren_ReturnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        assertFalse(parent.remove(child));
    }

    @Test
    public void remove_ExistingChild_ReturnsTrueAndRemovesIt() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);
        assertTrue(parent.hasChildren());

        boolean removed = parent.remove(child);
        assertTrue(removed);
        assertFalse(parent.hasChildren());
        assertFalse(parent.iterator().hasNext());
    }

    @Test
    public void remove_NonExistingChild_ReturnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "c1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "c2", null);
        parent.add(child1);
        assertFalse(parent.remove(child2));
        // child1 should still be present
        assertTrue(parent.hasChildren());
        assertSame(child1, parent.iterator().next());
    }

    // -------------------------------------------------------------------------
    //  Tests for getters (getLevel, getMessage, getOrigin, getThrowable, getTimestamp)
    // -------------------------------------------------------------------------

    @Test
    public void getters_ShouldReturnValuesProvidedInConstructor() {
        Throwable t = new IllegalArgumentException("boom");
        SimpleStatus s = new SimpleStatus(Status.ERROR, "msg", "originObj", t);

        assertEquals(Status.ERROR, s.getLevel());
        assertEquals("msg", s.getMessage());
        assertEquals("originObj", s.getOrigin());
        assertSame(t, s.getThrowable());
        // timestamp is set at construction time – just check that it is a recent value
        long now = System.currentTimeMillis();
        assertTrue(Math.abs(now - s.getTimestamp()) < 1000);
    }

    // -------------------------------------------------------------------------
    //  Tests for getEffectiveLevel()
    // -------------------------------------------------------------------------

    @Test
    public void getEffectiveLevel_NoChildren_ReturnsOwnLevel() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "msg", null);
        assertEquals(Status.WARN, s.getEffectiveLevel());
    }

    @Test
    public void getEffectiveLevel_WithChildren_ReturnsMaximumLevelRecursively() {
        // Build hierarchy:
        // root (INFO)
        //   ├─ child1 (WARN)
        //   │    └─ grandChild (ERROR)
        //   └─ child2 (INFO)
        SimpleStatus root = new SimpleStatus(Status.INFO, "root", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "c1", null);
        SimpleStatus child2 = new SimpleStatus(Status.INFO, "c2", null);
        SimpleStatus grandChild = new SimpleStatus(Status.ERROR, "gc", null);

        child1.add(grandChild);
        root.add(child1);
        root.add(child2);

        // Expected effective level is ERROR (the highest among all)
        assertEquals(Status.ERROR, root.getEffectiveLevel());
        // child1's effective level should also be ERROR because of its grand‑child
        assertEquals(Status.ERROR, child1.getEffectiveLevel());
        // child2 has no children, so remains INFO
        assertEquals(Status.INFO, child2.getEffectiveLevel());
    }

    // -------------------------------------------------------------------------
    //  Tests for toString()
    // -------------------------------------------------------------------------

    @Test
    public void toString_IncludesLevelMessageOriginAndThrowableWhenPresent() {
        Throwable t = new RuntimeException("failure");
        SimpleStatus s = new SimpleStatus(Status.ERROR, "something went wrong", "MyOrigin", t);
        String txt = s.toString();

        // Level part
        assertThat(txt, startsWith("ERROR"));
        // Origin part
        assertThat(txt, containsString(" in MyOrigin -"));
        // Message part
        assertThat(txt, containsString("something went wrong"));
        // Throwable part
        assertThat(txt, containsString(t.toString()));
    }

    @Test
    public void toString_WithoutOriginAndThrowable_OmitsThoseSections() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "just info", null);
        String txt = s.toString();

        assertThat(txt, startsWith("INFO"));
        assertThat(txt, not(containsString("in")));
        assertThat(txt, not(containsString("null")));
        assertThat(txt, containsString("just info"));
    }

    // -------------------------------------------------------------------------
    //  Tests for equals() and hashCode()
    // -------------------------------------------------------------------------

    @Test
    public void equals_SameInstance_ReturnsTrue() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "msg", null);
        assertTrue(s.equals(s));
    }

    @Test
    public void equals_DifferentClass_ReturnsFalse() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "msg", null);
        assertFalse(s.equals("some string"));
    }

    @Test
    public void equals_EqualContent_ReturnsTrue() throws Exception {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "same", null);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "same", null);

        // Force identical timestamps to satisfy the timestamp check in equals()
        long fixedTs = 123456789L;
        setTimestamp(s1, fixedTs);
        setTimestamp(s2, fixedTs);

        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void equals_DifferentLevel_ReturnsFalse() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", null);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "msg", null);
        // Align timestamps so that only level differs
        setTimestamp(s2, s1.getTimestamp());

        assertFalse(s1.equals(s2));
    }

    @Test
    public void equals_DifferentMessage_ReturnsFalse() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg1", null);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg2", null);
        setTimestamp(s2, s1.getTimestamp());

        assertFalse(s1.equals(s2));
    }

    @Test
    public void equals_DifferentTimestamp_ReturnsFalse() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", null);
        // Create a second object a few ms later
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg", null);
        // Ensure timestamps differ
        assertNotEquals(s1.getTimestamp(), s2.getTimestamp());
        assertFalse(s1.equals(s2));
    }

    @Test
    public void hashCode_ConsistentWithEquals() {
        SimpleStatus a = new SimpleStatus(Status.WARN, "hash", null);
        SimpleStatus b = new SimpleStatus(Status.WARN, "hash", null);
        setTimestamp(a, 42L);
        setTimestamp(b, 42L);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    // -------------------------------------------------------------------------
    //  Additional edge‑case: deep recursion in getEffectiveLevel()
    // -------------------------------------------------------------------------

    @Test
    public void getEffectiveLevel_DeepHierarchy_ShouldNotStackOverflow() {
        // Build a chain 1000 levels deep, each level INFO except the leaf ERROR
        SimpleStatus root = new SimpleStatus(Status.INFO, "root", null);
        SimpleStatus current = root;
        for (int i = 0; i < 999; i++) {
            SimpleStatus next = new SimpleStatus(Status.INFO, "node" + i, null);
            current.add(next);
            current = next;
        }
        // leaf with highest level
        SimpleStatus leaf = new SimpleStatus(Status.ERROR, "leaf", null);
        current.add(leaf);

        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }
}
