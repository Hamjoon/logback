package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusBaseTest {

    /**
     * Helper concrete subclass of the abstract {@link StatusBase}.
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
    public void testConstructorInitializesFields() {
        Throwable t = new IllegalArgumentException("bad");
        SimpleStatus status = new SimpleStatus(Status.INFO, "test message", "origin", t);

        assertEquals(Status.INFO, status.getLevel());
        assertEquals("test message", status.getMessage());
        assertEquals("origin", status.getOrigin());
        assertSame(t, status.getThrowable());

        long now = System.currentTimeMillis();
        long ts = status.getTimestamp();
        // timestamp should be set at construction time, allow a small delta
        assertTrue("timestamp should be recent", ts <= now && ts >= now - 1000);
    }

    @Test
    public void testAddChildAndHasChildrenAndIterator() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child", null);

        assertFalse(parent.hasChildren());

        parent.add(child);
        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsException() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        parent.add(null); // should throw NPE
    }

    @Test
    public void testRemoveChild() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child", null);
        parent.add(child);

        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());
    }

    @Test
    public void testRemoveWhenNoChildrenReturnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        SimpleStatus orphan = new SimpleStatus(Status.INFO, "orphan", null);
        assertFalse(parent.remove(orphan));
    }

    @Test
    public void testGetEffectiveLevel() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "child1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "child2", null);

        // No children yet -> effective level equals own level
        assertEquals(Status.INFO, parent.getEffectiveLevel());

        parent.add(child1);
        assertEquals(Status.WARN, parent.getEffectiveLevel());

        parent.add(child2);
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void testToStringWithoutOriginOrThrowable() {
        SimpleStatus status = new SimpleStatus(Status.INFO, "simple message", null);
        String s = status.toString();
        assertThat(s, is("INFO simple message"));
    }

    @Test
    public void testToStringWithOrigin() {
        SimpleStatus status = new SimpleStatus(Status.WARN, "message with origin", "MyOrigin");
        String s = status.toString();
        assertThat(s, is("WARN in MyOrigin - message with origin"));
    }

    @Test
    public void testToStringWithThrowable() {
        Exception ex = new RuntimeException("boom");
        SimpleStatus status = new SimpleStatus(Status.ERROR, "msg", null, ex);
        String s = status.toString();

        // The exact toString of the throwable includes class name and message
        assertThat(s, startsWith("ERROR "));
        assertThat(s, containsString("msg"));
        assertThat(s, containsString(ex.toString()));
    }

    @Test
    public void testToStringUsesEffectiveLevelFromChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.ERROR, "child", null);
        parent.add(child);

        String s = parent.toString();
        // Effective level becomes ERROR, so string should start with "ERROR"
        assertThat(s, startsWith("ERROR"));
        assertThat(s, containsString("parent"));
    }

    @Test
    public void testEqualsAndHashCode() throws Exception {
        SimpleStatus s1 = new SimpleStatus(Status.WARN, "same message", null);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "same message", null);

        // Force same timestamp via reflection
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long fixedTs = System.currentTimeMillis();
        tsField.setLong(s1, fixedTs);
        tsField.setLong(s2, fixedTs);

        // Equality should now hold (level, message, timestamp are equal)
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        // Change level -> not equal
        SimpleStatus s3 = new SimpleStatus(Status.ERROR, "same message", null);
        tsField.setLong(s3, fixedTs);
        assertNotEquals(s1, s3);

        // Change message -> not equal
        SimpleStatus s4 = new SimpleStatus(Status.WARN, "different", null);
        tsField.setLong(s4, fixedTs);
        assertNotEquals(s1, s4);
    }

    @Test
    public void testIteratorReturnsEmptyWhenNoChildren() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        Iterator<Status> it = parent.iterator();
        assertFalse(it.hasNext());
    }
}
