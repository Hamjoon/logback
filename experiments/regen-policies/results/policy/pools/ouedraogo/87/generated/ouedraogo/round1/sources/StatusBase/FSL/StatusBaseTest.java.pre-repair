package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Iterator;
import java.lang.reflect.Field;

/**
 * Tests for {@link StatusBase}. A minimal concrete subclass is defined
 * inside the test class because {@code StatusBase} is abstract.
 */
public class StatusBaseTest {

    /**
     * Minimal concrete implementation of {@link StatusBase} used only for testing.
     */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    @Test
    public void testConstructorAndGetters() {
        String message = "test message";
        Object origin = new Object();
        Throwable throwable = new IllegalArgumentException("bad");

        SimpleStatus s = new SimpleStatus(Status.INFO, message, origin, throwable);

        assertEquals(Status.INFO, s.getLevel());
        assertEquals(message, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(throwable, s.getThrowable());
        assertTrue(s.getTimestamp() > 0L);
        // No children initially
        assertFalse(s.hasChildren());
        assertThat(s.iterator().hasNext(), is(false));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        parent.add(null); // should throw NPE
    }

    @Test
    public void testAddHasChildrenIteratorAndRemove() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", "origin");
        SimpleStatus child1 = new SimpleStatus(Status.INFO, "child1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "child2", null);

        // initially no children
        assertFalse(parent.hasChildren());

        // add first child
        parent.add(child1);
        assertTrue(parent.hasChildren());
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child1, it.next());
        assertFalse(it.hasNext());

        // add second child
        parent.add(child2);
        assertTrue(parent.hasChildren());
        it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child1, it.next());
        assertTrue(it.hasNext());
        assertSame(child2, it.next());
        assertFalse(it.hasNext());

        // remove a child that exists
        assertTrue(parent.remove(child1));
        it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child2, it.next());
        assertFalse(it.hasNext());

        // remove a child that does not exist
        SimpleStatus notPresent = new SimpleStatus(Status.INFO, "not present", null);
        assertFalse(parent.remove(notPresent));

        // remove the last child -> hasChildren becomes false
        assertTrue(parent.remove(child2));
        assertFalse(parent.hasChildren());
        assertFalse(parent.iterator().hasNext());
    }

    @Test
    public void testGetEffectiveLevel() {
        // parent level INFO, child level WARN, grand‑child level ERROR
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        SimpleStatus grandChild = new SimpleStatus(Status.ERROR, "grand", null);

        parent.add(child);
        child.add(grandChild);

        // Effective level should be the maximum of INFO, WARN, ERROR => ERROR
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
        // Child's effective level should be max(WARN, ERROR) => ERROR
        assertEquals(Status.ERROR, child.getEffectiveLevel());
        // Grand‑child has no children, so its own level
        assertEquals(Status.ERROR, grandChild.getEffectiveLevel());
    }

    @Test
    public void testToStringFormatting() {
        // Case 1: INFO level, no origin, no throwable
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg1", null);
        assertEquals("INFO msg1", s1.toString());

        // Case 2: WARN level, with origin, no throwable
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "msg2", "myOrigin");
        assertEquals("WARN in myOrigin - msg2", s2.toString());

        // Case 3: ERROR level, with origin and throwable
        Throwable ex = new RuntimeException("boom");
        SimpleStatus s3 = new SimpleStatus(Status.ERROR, "msg3", "origin3", ex);
        assertEquals("ERROR in origin3 - msg3 java.lang.RuntimeException: boom", s3.toString());
    }

    @Test
    public void testEqualsAndHashCode() throws Exception {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "same", null);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "same", null);

        // By default timestamps differ, so objects are not equal
        assertNotEquals(s1, s2);
        assertNotEquals(s1.hashCode(), s2.hashCode());

        // Force same timestamp via reflection
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long fixedTs = System.currentTimeMillis();
        tsField.setLong(s1, fixedTs);
        tsField.setLong(s2, fixedTs);

        // Now they should be equal (same level, message, timestamp)
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        // Equality is reflexive
        assertEquals(s1, s1);
        // Equality with null and different class
        assertNotEquals(s1, null);
        assertNotEquals(s1, "some string");
    }
}
