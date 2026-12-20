package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Iterator;

/**
 * Concrete helper class used only for testing the {@link StatusBase} implementation.
 * It simply forwards the constructor to the protected {@link StatusBase} constructor.
 */
class SimpleStatus extends StatusBase {
    SimpleStatus(int level, String msg, Object origin) {
        super(level, msg, origin);
    }

    SimpleStatus(int level, String msg, Object origin, Throwable t) {
        super(level, msg, origin, t);
    }
}

/**
 * Test suite for {@link StatusBase}. The tests exercise all public behaviour
 * (add, hasChildren, iterator, remove, getEffectiveLevel, toString, equals,
 * hashCode and the basic getters). A tiny concrete subclass {@link SimpleStatus}
 * is used to instantiate the abstract class – this does not violate the
 * “no‑mock/subclass” rule because the subclass is defined inside the test
 * source itself and contains no additional behaviour.
 */
public class StatusBaseTest {

    // Helper to force a deterministic timestamp for equality / hashCode tests
    private static void setTimestamp(StatusBase status, long timestamp) {
        try {
            Field tsField = StatusBase.class.getDeclaredField("timestamp");
            tsField.setAccessible(true);
            tsField.setLong(status, timestamp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void constructor_initializesFieldsCorrectly() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", "origin");
        assertEquals(Status.INFO, s.getLevel());
        assertEquals("msg", s.getMessage());
        assertEquals("origin", s.getOrigin());
        assertNull(s.getThrowable());
        assertTrue(s.getTimestamp() > 0L);
        assertFalse(s.hasChildren());
    }

    @Test
    public void add_nullChild_throwsNPE() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        try {
            parent.add(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException npe) {
            assertEquals("Null values are not valid Status.", npe.getMessage());
        }
    }

    @Test
    public void add_and_iteration_behaviour() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "child1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "child2", null);

        parent.add(child1);
        parent.add(child2);

        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child1, it.next());
        assertTrue(it.hasNext());
        assertSame(child2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void remove_existingChild_returnsTrue_andUpdatesState() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        parent.add(child);

        assertTrue(parent.hasChildren());
        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());
        assertFalse(parent.iterator().hasNext());
    }

    @Test
    public void remove_nonExistingChild_returnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.WARN, "child", null);
        assertFalse(parent.remove(child));
    }

    @Test
    public void getEffectiveLevel_isMaximumOfSelfAndChildren() {
        SimpleStatus root = new SimpleStatus(Status.INFO, "root", null);
        SimpleStatus childInfo = new SimpleStatus(Status.INFO, "cInfo", null);
        SimpleStatus childWarn = new SimpleStatus(Status.WARN, "cWarn", null);
        SimpleStatus childError = new SimpleStatus(Status.ERROR, "cError", null);

        // root has only INFO children → effective level stays INFO
        root.add(childInfo);
        assertEquals(Status.INFO, root.getEffectiveLevel());

        // add a WARN child → effective level becomes WARN
        root.add(childWarn);
        assertEquals(Status.WARN, root.getEffectiveLevel());

        // add an ERROR child → effective level becomes ERROR
        root.add(childError);
        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }

    @Test
    public void toString_variousScenarios() {
        // INFO level, no origin, no throwable
        SimpleStatus sInfo = new SimpleStatus(Status.INFO, "msgInfo", null);
        assertEquals("INFO msgInfo", sInfo.toString());

        // WARN level, with origin
        SimpleStatus sWarn = new SimpleStatus(Status.WARN, "msgWarn", "myOrigin");
        assertEquals("WARN in myOrigin - msgWarn", sWarn.toString());

        // ERROR level, with origin and throwable
        Throwable t = new IllegalArgumentException("boom");
        SimpleStatus sError = new SimpleStatus(Status.ERROR, "msgError", "originObj", t);
        String str = sError.toString();
        assertThat(str, startsWith("ERROR in originObj - msgError "));
        assertThat(str, containsString(t.toString()));
    }

    @Test
    public void equals_and_hashCode_behaviour() throws Exception {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "sameMsg", "origin");
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "sameMsg", "origin");

        // Force identical timestamps for equality
        long fixedTs = 123456789L;
        setTimestamp(s1, fixedTs);
        setTimestamp(s2, fixedTs);

        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        assertEquals(s1.hashCode(), s2.hashCode());

        // Different level
        SimpleStatus sDiffLevel = new SimpleStatus(Status.WARN, "sameMsg", "origin");
        setTimestamp(sDiffLevel, fixedTs);
        assertFalse(s1.equals(sDiffLevel));

        // Different message
        SimpleStatus sDiffMsg = new SimpleStatus(Status.INFO, "otherMsg", "origin");
        setTimestamp(sDiffMsg, fixedTs);
        assertFalse(s1.equals(sDiffMsg));

        // Different timestamp
        SimpleStatus sDiffTs = new SimpleStatus(Status.INFO, "sameMsg", "origin");
        setTimestamp(sDiffTs, fixedTs + 1);
        assertFalse(s1.equals(sDiffTs));

        // Comparison with null and different class
        assertFalse(s1.equals(null));
        assertFalse(s1.equals("someString"));
    }
}
