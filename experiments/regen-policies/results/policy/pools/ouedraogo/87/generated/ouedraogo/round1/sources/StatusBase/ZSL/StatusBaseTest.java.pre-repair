package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 *
 * A tiny concrete subclass {@link TestStatus} is defined inside this test file
 * solely to be able to instantiate the abstract {@code StatusBase}.  The
 * subclass does not add any behaviour – it merely forwards the constructor
 * arguments to {@code super(...)}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction and field initialisation (including timestamp)</li>
 *   <li>child handling – {@code add}, {@code hasChildren}, {@code iterator},
 *       {@code remove}</li>
 *   <li>effective level calculation across a hierarchy</li>
 *   <li>{@code toString} formatting for all relevant branches</li>
 *   <li>equality and hash‑code contracts (including timestamp manipulation via
 *       reflection)</li>
 * </ul>
 */
public class StatusBaseTest {

    /** Simple concrete implementation used only for testing purposes. */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        TestStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    /** Helper to force two {@link StatusBase} instances to share the same timestamp. */
    private static void setTimestamp(StatusBase sb, long ts) throws Exception {
        Field f = StatusBase.class.getDeclaredField("timestamp");
        f.setAccessible(true);
        f.setLong(sb, ts);
    }

    @Test
    public void constructorInitialisesAllFields() {
        long before = System.currentTimeMillis();
        TestStatus s = new TestStatus(Status.INFO, "msg", "origin");
        long after = System.currentTimeMillis();

        assertEquals(Status.INFO, s.getLevel());
        assertEquals("msg", s.getMessage());
        assertEquals("origin", s.getOrigin());
        assertNull(s.getThrowable());

        // timestamp must be within construction window
        assertTrue("timestamp should be after construction started", s.getTimestamp() >= before);
        assertTrue("timestamp should be before construction ended", s.getTimestamp() <= after);
    }

    @Test
    public void constructorWithThrowableStoresThrowable() {
        Throwable t = new IllegalArgumentException("bad");
        TestStatus s = new TestStatus(Status.WARN, "warn msg", null, t);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals("warn msg", s.getMessage());
        assertNull(s.getOrigin());
        assertSame(t, s.getThrowable());
    }

    @Test
    public void addNullChildThrowsNPE() {
        TestStatus parent = new TestStatus(Status.ERROR, "parent", null);
        try {
            parent.add(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException npe) {
            assertEquals("Null values are not valid Status.", npe.getMessage());
        }
    }

    @Test
    public void addAndHasChildrenAndIteratorWork() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        assertFalse(parent.hasChildren());

        TestStatus child1 = new TestStatus(Status.WARN, "child1", null);
        TestStatus child2 = new TestStatus(Status.ERROR, "child2", null);

        parent.add(child1);
        parent.add(child2);

        assertTrue(parent.hasChildren());

        // iterator should return children in insertion order
        Iterator<Status> it = parent.iterator();
        List<Status> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertThat(iterated, contains((Status) child1, (Status) child2));
    }

    @Test
    public void removeChildReturnsTrueWhenPresentAndFalseOtherwise() {
        TestStatus parent = new TestStatus(Status.INFO, "parent", null);
        TestStatus child = new TestStatus(Status.WARN, "child", null);

        // removing when list is null → false
        assertFalse(parent.remove(child));

        parent.add(child);
        assertTrue(parent.hasChildren());

        // successful removal
        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());

        // removal of non‑existing child
        assertFalse(parent.remove(child));
    }

    @Test
    public void getEffectiveLevelConsidersChildren() {
        TestStatus root = new TestStatus(Status.INFO, "root", null);
        TestStatus childInfo = new TestStatus(Status.INFO, "cInfo", null);
        TestStatus childWarn = new TestStatus(Status.WARN, "cWarn", null);
        TestStatus childError = new TestStatus(Status.ERROR, "cError", null);

        root.add(childInfo);
        root.add(childWarn);
        // effective level should be WARN (max of INFO and WARN)
        assertEquals(Status.WARN, root.getEffectiveLevel());

        root.add(childError);
        // now max is ERROR
        assertEquals(Status.ERROR, root.getEffectiveLevel());

        // also test recursive propagation
        TestStatus subChild = new TestStatus(Status.ERROR, "subError", null);
        childInfo.add(subChild);
        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }

    @Test
    public void toStringFormatsAccordingToLevelOriginAndThrowable() {
        Throwable t = new RuntimeException("boom");
        TestStatus s = new TestStatus(Status.ERROR, "failure", "MyOrigin", t);

        String result = s.toString();

        // Expected prefix based on level
        assertTrue(result.startsWith("ERROR"));
        // Origin should appear after "in "
        assertThat(result, containsString("in MyOrigin -"));
        // Message should be present
        assertThat(result, containsString("failure"));
        // Throwable string representation should be appended
        assertThat(result, containsString(t.toString()));
    }

    @Test
    public void toStringWithoutOriginOrThrowable() {
        TestStatus s = new TestStatus(Status.INFO, "just info", null);
        String result = s.toString();

        assertTrue(result.startsWith("INFO"));
        assertFalse(result.contains("in"));
        assertThat(result, containsString("just info"));
    }

    @Test
    public void equalsAndHashCodeContract() throws Exception {
        long fixedTs = 123456789L;
        TestStatus a = new TestStatus(Status.WARN, "same", null);
        TestStatus b = new TestStatus(Status.WARN, "same", null);
        setTimestamp(a, fixedTs);
        setTimestamp(b, fixedTs);

        // they are equal (same level, message, timestamp)
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // change level – should not be equal
        TestStatus c = new TestStatus(Status.ERROR, "same", null);
        setTimestamp(c, fixedTs);
        assertNotEquals(a, c);

        // change message
        TestStatus d = new TestStatus(Status.WARN, "different", null);
        setTimestamp(d, fixedTs);
        assertNotEquals(a, d);

        // change timestamp
        TestStatus e = new TestStatus(Status.WARN, "same", null);
        setTimestamp(e, fixedTs + 1);
        assertNotEquals(a, e);
    }

    @Test
    public void iteratorWhenNoChildrenReturnsEmptyIterator() {
        TestStatus s = new TestStatus(Status.INFO, "solo", null);
        Iterator<Status> it = s.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    @Test
    public void hashCodeIsConsistentAcrossCalls() throws Exception {
        TestStatus s = new TestStatus(Status.ERROR, "msg", null);
        long ts = 987654321L;
        setTimestamp(s, ts);
        int first = s.hashCode();
        int second = s.hashCode();
        assertEquals(first, second);
    }
}
