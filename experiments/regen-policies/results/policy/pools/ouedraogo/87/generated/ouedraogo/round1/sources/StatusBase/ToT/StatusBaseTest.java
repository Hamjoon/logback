package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>Construction and basic getters</li>
 *   <li>Children management (add, hasChildren, iterator, remove)</li>
 *   <li>Effective level calculation across a hierarchy</li>
 *   <li>String representation (including origin and throwable)</li>
 *   <li>Equality and hash‑code contracts</li>
 * </ul>
 *
 * A tiny concrete subclass {@code SimpleStatus} is used because {@link StatusBase}
 * is abstract. The subclass does not add behaviour – it only exposes the protected
 * constructor.
 */
public class StatusBaseTest {

    /** Simple concrete implementation of {@link StatusBase} for testing. */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }

        // The {@code Status} interface defines the level constants.
        // They are inherited from the interface; we simply expose them for readability.
        static final int INFO = Status.INFO;
        static final int WARN = Status.WARN;
        static final int ERROR = Status.ERROR;
    }

    // -------------------------------------------------------------------------
    //  Constructor & basic getters
    // -------------------------------------------------------------------------

    @Test
    public void constructor_initialisesAllFields() {
        Throwable t = new RuntimeException("boom");
        SimpleStatus s = new SimpleStatus(SimpleStatus.WARN, "msg", this, t);

        assertEquals(SimpleStatus.WARN, s.getLevel());
        assertEquals("msg", s.getMessage());
        assertEquals(this, s.getOrigin());
        assertSame(t, s.getThrowable());
        // timestamp should be set to a value close to “now”
        long now = System.currentTimeMillis();
        assertTrue("timestamp should be recent", now - s.getTimestamp() < 1000);
        assertFalse(s.hasChildren());
    }

    // -------------------------------------------------------------------------
    //  Children management
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void add_nullChild_throwsException() {
        SimpleStatus parent = new SimpleStatus(SimpleStatus.INFO, "parent", null);
        parent.add(null); // should throw NPE
    }

    @Test
    public void add_child_updatesHasChildrenAndIterator() {
        SimpleStatus parent = new SimpleStatus(SimpleStatus.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(SimpleStatus.WARN, "child", null);

        assertFalse(parent.hasChildren());

        parent.add(child);
        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void iterator_whenNoChildren_returnsEmptyIterator() {
        SimpleStatus s = new SimpleStatus(SimpleStatus.INFO, "solo", null);
        Iterator<Status> it = s.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    @Test
    public void remove_nonExistingChild_returnsFalse() {
        SimpleStatus parent = new SimpleStatus(SimpleStatus.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(SimpleStatus.WARN, "child", null);
        assertFalse(parent.remove(child));
    }

    @Test
    public void remove_existingChild_returnsTrueAndUpdatesState() {
        SimpleStatus parent = new SimpleStatus(SimpleStatus.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(SimpleStatus.WARN, "child", null);
        parent.add(child);

        assertTrue(parent.hasChildren());
        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());

        // subsequent removal should be false
        assertFalse(parent.remove(child));
    }

    @Test
    public void add_sameChildMultipleTimes_keepsAllOccurrences() {
        SimpleStatus parent = new SimpleStatus(SimpleStatus.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(SimpleStatus.WARN, "child", null);

        parent.add(child);
        parent.add(child); // duplicate

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    //  Effective level
    // -------------------------------------------------------------------------

    @Test
    public void getEffectiveLevel_returnsOwnLevelWhenNoChildren() {
        SimpleStatus s = new SimpleStatus(SimpleStatus.WARN, "solo", null);
        assertEquals(SimpleStatus.WARN, s.getEffectiveLevel());
    }

    @Test
    public void getEffectiveLevel_propagatesHighestLevelFromChildren() {
        SimpleStatus root = new SimpleStatus(SimpleStatus.INFO, "root", null);
        SimpleStatus child1 = new SimpleStatus(SimpleStatus.WARN, "c1", null);
        SimpleStatus child2 = new SimpleStatus(SimpleStatus.ERROR, "c2", null);
        SimpleStatus grandChild = new SimpleStatus(SimpleStatus.WARN, "gc", null);

        root.add(child1);
        root.add(child2);
        child1.add(grandChild); // grandChild is lower than child1, should not affect root

        // root should report the highest level among itself, child1, child2, and grandChild = ERROR
        assertEquals(SimpleStatus.ERROR, root.getEffectiveLevel());

        // child1's effective level is max(WARN, WARN) = WARN
        assertEquals(SimpleStatus.WARN, child1.getEffectiveLevel());

        // child2 has no children, its effective level is its own level
        assertEquals(SimpleStatus.ERROR, child2.getEffectiveLevel());
    }

    // -------------------------------------------------------------------------
    //  toString representation
    // -------------------------------------------------------------------------

    @Test
    public void toString_includesLevelAndMessageOnly_whenNoOriginOrThrowable() {
        SimpleStatus s = new SimpleStatus(SimpleStatus.INFO, "simple message", null);
        String txt = s.toString();
        assertThat(txt, startsWith("INFO"));
        assertThat(txt, containsString("simple message"));
        assertThat(txt, not(containsString("in")));
        assertThat(txt, not(containsString("java.lang.")));
    }

    @Test
    public void toString_includesOrigin_andThrowable_whenPresent() {
        Throwable t = new IllegalArgumentException("bad arg");
        SimpleStatus s = new SimpleStatus(SimpleStatus.ERROR, "failed", "MyOrigin", t);
        String txt = s.toString();

        // Level part
        assertThat(txt, startsWith("ERROR"));
        // Origin part
        assertThat(txt, containsString("in MyOrigin -"));
        // Message part
        assertThat(txt, containsString("failed"));
        // Throwable part
        assertThat(txt, containsString(t.toString()));
    }

    // -------------------------------------------------------------------------
    //  Equality & hashCode
    // -------------------------------------------------------------------------

    @Test
    public void equals_and_hashCode_considerLevelMessageAndTimestamp() throws InterruptedException {
        SimpleStatus s1 = new SimpleStatus(SimpleStatus.WARN, "same", null);
        // Ensure a different timestamp by sleeping a bit
        Thread.sleep(2);
        SimpleStatus s2 = new SimpleStatus(SimpleStatus.WARN, "same", null);

        // Different timestamps -> not equal
        assertNotEquals(s1, s2);
        assertNotEquals(s1.hashCode(), s2.hashCode());

        // Create a clone with identical fields (including timestamp)
        SimpleStatus s3 = new SimpleStatus(s1.getLevel(), s1.getMessage(), s1.getOrigin()) {
            {
                // force timestamp to be identical to s1 (reflection avoided – we use the same constructor path)
                // Since timestamp is set inside the constructor, we cannot set it directly.
                // Instead we compare only after resetting timestamp via reflection (allowed in test).
                try {
                    java.lang.reflect.Field f = StatusBase.class.getDeclaredField("timestamp");
                    f.setAccessible(true);
                    f.setLong(this, s1.getTimestamp());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        assertEquals(s1, s3);
        assertEquals(s1.hashCode(), s3.hashCode());

        // Different level should break equality
        SimpleStatus s4 = new SimpleStatus(SimpleStatus.ERROR, "same", null);
        // Align timestamp with s1 for a fair comparison
        try {
            java.lang.reflect.Field f = StatusBase.class.getDeclaredField("timestamp");
            f.setAccessible(true);
            f.setLong(s4, s1.getTimestamp());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertNotEquals(s1, s4);
    }

    @Test
    public void equals_isReflexiveSymmetricAndTransitive() {
        SimpleStatus a = new SimpleStatus(SimpleStatus.INFO, "msg", null);
        SimpleStatus b = new SimpleStatus(a.getLevel(), a.getMessage(), a.getOrigin()) {
            {
                // copy timestamp from a
                try {
                    java.lang.reflect.Field f = StatusBase.class.getDeclaredField("timestamp");
                    f.setAccessible(true);
                    f.setLong(this, a.getTimestamp());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        SimpleStatus c = new SimpleStatus(b.getLevel(), b.getMessage(), b.getOrigin()) {
            {
                // copy timestamp from a (same as b)
                try {
                    java.lang.reflect.Field f = StatusBase.class.getDeclaredField("timestamp");
                    f.setAccessible(true);
                    f.setLong(this, a.getTimestamp());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // Reflexive
        assertEquals(a, a);
        // Symmetric
        assertEquals(a, b);
        assertEquals(b, a);
        // Transitive
        assertEquals(a, c);
        assertEquals(b, c);
    }

    @Test
    public void equals_returnsFalseWhenComparedWithNullOrDifferentClass() {
        SimpleStatus s = new SimpleStatus(SimpleStatus.INFO, "msg", null);
        assertNotEquals(s, null);
        assertNotEquals(s, "some string");
    }

    // -------------------------------------------------------------------------
    //  Miscellaneous getters (already exercised indirectly but kept for completeness)
    // -------------------------------------------------------------------------

    @Test
    public void getters_returnValuesProvidedAtConstruction() {
        Throwable t = new IllegalStateException("state");
        SimpleStatus s = new SimpleStatus(SimpleStatus.ERROR, "critical", "originObj", t);

        assertEquals(SimpleStatus.ERROR, s.getLevel());
        assertEquals("critical", s.getMessage());
        assertEquals("originObj", s.getOrigin());
        assertSame(t, s.getThrowable());
        assertTrue(s.getTimestamp() > 0);
    }
}
