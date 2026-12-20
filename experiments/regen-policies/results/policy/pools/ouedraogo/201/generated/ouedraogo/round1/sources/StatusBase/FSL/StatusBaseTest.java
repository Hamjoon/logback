package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link StatusBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction and basic getters</li>
 *   <li>child handling (add, iterator, hasChildren, remove)</li>
 *   <li>effective level calculation</li>
 *   <li>string representation for each level</li>
 *   <li>equals / hashCode contract</li>
 * </ul>
 */
public class StatusBaseTest {

    /**
     * Minimal concrete implementation of {@link StatusBase} used only for testing.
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
    public void constructorInitialisesFields() {
        String message = "test message";
        Object origin = this;
        Throwable t = new RuntimeException("boom");
        long before = System.currentTimeMillis();

        TestStatus status = new TestStatus(Status.INFO, message, origin, t);

        long after = System.currentTimeMillis();

        assertEquals(Status.INFO, status.getLevel());
        assertEquals(message, status.getMessage());
        assertSame(origin, status.getOrigin());
        assertSame(t, status.getThrowable());

        // timestamp must be set between before and after
        assertTrue("timestamp should be set during construction",
                status.getTimestamp() >= before && status.getTimestamp() <= after);
    }

    @Test(expected = NullPointerException.class)
    public void addNullChildThrowsException() {
        TestStatus parent = new TestStatus(Status.WARN, "parent", null);
        parent.add(null);
    }

    @Test
    public void addAndIterateChildren() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus child1 = new TestStatus(Status.WARN, "child1", null);
        TestStatus child2 = new TestStatus(Status.ERROR, "child2", null);

        assertFalse(parent.hasChildren());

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
    public void removeExistingChildReturnsTrueAndActuallyRemoves() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus child = new TestStatus(Status.WARN, "child", null);
        parent.add(child);

        assertTrue(parent.hasChildren());
        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());
        assertFalse(parent.iterator().hasNext());
    }

    @Test
    public void removeNonExistingChildReturnsFalse() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus child = new TestStatus(Status.WARN, "child", null);
        // no child added
        assertFalse(parent.remove(child));
    }

    @Test
    public void iteratorWhenNoChildrenReturnsEmptyIterator() {
        TestStatus status = new TestStatus(Status.INFO, "solo", null);
        Iterator<Status> it = status.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    @Test
    public void effectiveLevelIsMaximumOfSelfAndChildren() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus childInfo = new TestStatus(Status.INFO, "childInfo", null);
        TestStatus childWarn = new TestStatus(Status.WARN, "childWarn", null);
        TestStatus childError = new TestStatus(Status.ERROR, "childError", null);

        // only INFO children – effective level stays INFO
        parent.add(childInfo);
        assertEquals(Status.INFO, parent.getEffectiveLevel());

        // add a WARN child – effective level becomes WARN
        parent.add(childWarn);
        assertEquals(Status.WARN, parent.getEffectiveLevel());

        // add an ERROR child – effective level becomes ERROR
        parent.add(childError);
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void toStringFormatsAccordingToLevelAndContainsOriginAndThrowable() {
        String origin = "myOrigin";
        Throwable t = new IllegalStateException("bad state");

        // INFO level
        TestStatus info = new TestStatus(Status.INFO, "infoMsg", origin);
        assertThat(info.toString(), allOf(
                startsWith("INFO"),
                containsString("in " + origin),
                containsString("infoMsg")
        ));

        // WARN level with origin
        TestStatus warn = new TestStatus(Status.WARN, "warnMsg", origin);
        assertThat(warn.toString(), allOf(
                startsWith("WARN"),
                containsString("in " + origin),
                containsString("warnMsg")
        ));

        // ERROR level with origin and throwable
        TestStatus error = new TestStatus(Status.ERROR, "errorMsg", origin, t);
        assertThat(error.toString(), allOf(
                startsWith("ERROR"),
                containsString("in " + origin),
                containsString("errorMsg"),
                containsString(t.toString())
        ));
    }

    @Test
    public void equalsAndHashCodeContract() throws InterruptedException {
        String msg = "same message";
        Object origin = this;

        TestStatus s1 = new TestStatus(Status.WARN, msg, origin);
        // ensure a different timestamp by sleeping a millisecond
        Thread.sleep(1);
        TestStatus s2 = new TestStatus(Status.WARN, msg, origin);

        // same level & message but different timestamps → not equal
        assertNotEquals(s1, s2);
        assertNotEquals(s1.hashCode(), s2.hashCode());

        // create a clone with identical timestamp
        long ts = s1.getTimestamp();
        TestStatus s3 = new TestStatus(Status.WARN, msg, origin) {
            {
                // manually set timestamp to match s1 (reflection needed because field is package‑private)
                this.timestamp = ts;
            }
        };

        assertEquals(s1, s3);
        assertEquals(s1.hashCode(), s3.hashCode());

        // equality is reflexive and symmetric
        assertTrue(s1.equals(s1));
        assertTrue(s1.equals(s3));
        assertTrue(s3.equals(s1));

        // inequality with different level
        TestStatus s4 = new TestStatus(Status.ERROR, msg, origin) {
            {
                this.timestamp = ts;
            }
        };
        assertNotEquals(s1, s4);
    }
}
