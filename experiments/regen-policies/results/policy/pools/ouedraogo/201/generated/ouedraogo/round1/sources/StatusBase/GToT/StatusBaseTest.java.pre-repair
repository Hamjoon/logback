package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and their basic contract.</li>
 *   <li>Edge‑case handling (null children, empty children list, etc.).</li>
 *   <li>Exception scenarios (adding {@code null} child).</li>
 *   <li>Recursive behaviour of {@code getEffectiveLevel()}.</li>
 *   <li>Correct {@code toString()}, {@code equals()} and {@code hashCode()} implementations.</li>
 * </ul>
 *
 * A minimal concrete subclass of {@link StatusBase} is created via an anonymous class
 * because {@code StatusBase} itself is abstract but has no abstract methods.
 */
public class StatusBaseTest {

    /** Helper to create a concrete StatusBase instance. */
    private StatusBase newStatus(int level, String msg, Object origin) {
        return new StatusBase(level, msg, origin) { };
    }

    /** Helper to create a concrete StatusBase instance with a throwable. */
    private StatusBase newStatus(int level, String msg, Object origin, Throwable t) {
        return new StatusBase(level, msg, origin, t) { };
    }

    // -------------------------------------------------------------------------
    //  Tests for add(Status)
    // -------------------------------------------------------------------------

    @Test
    public void addAddsChildSuccessfully() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child = newStatus(Status.WARN, "child", null);
        parent.add(child);
        assertTrue(parent.hasChildren());
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
    }

    @Test(expected = NullPointerException.class)
    public void addThrowsNPEWhenChildIsNull() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        parent.add(null); // should throw
    }

    // -------------------------------------------------------------------------
    //  Tests for hasChildren()
    // -------------------------------------------------------------------------

    @Test
    public void hasChildrenReturnsFalseWhenNoChildren() {
        StatusBase s = newStatus(Status.INFO, "no children", null);
        assertFalse(s.hasChildren());
    }

    @Test
    public void hasChildrenReturnsTrueAfterAddingChild() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        parent.add(newStatus(Status.WARN, "child", null));
        assertTrue(parent.hasChildren());
    }

    // -------------------------------------------------------------------------
    //  Tests for iterator()
    // -------------------------------------------------------------------------

    @Test
    public void iteratorReturnsEmptyWhenNoChildren() {
        StatusBase s = newStatus(Status.INFO, "empty", null);
        Iterator<Status> it = s.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    public void iteratorIteratesOverAllChildrenInInsertionOrder() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child1 = newStatus(Status.WARN, "c1", null);
        StatusBase child2 = newStatus(Status.ERROR, "c2", null);
        parent.add(child1);
        parent.add(child2);
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child1, it.next());
        assertTrue(it.hasNext());
        assertSame(child2, it.next());
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    //  Tests for remove(Status)
    // -------------------------------------------------------------------------

    @Test
    public void removeReturnsFalseWhenNoChildrenList() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child = newStatus(Status.WARN, "child", null);
        assertFalse(parent.remove(child));
    }

    @Test
    public void removeReturnsTrueWhenChildIsPresent() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child = newStatus(Status.WARN, "child", null);
        parent.add(child);
        assertTrue(parent.remove(child));
        assertFalse(parent.hasChildren());
    }

    @Test
    public void removeDoesNothingWhenChildNotPresent() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase child1 = newStatus(Status.WARN, "c1", null);
        StatusBase child2 = newStatus(Status.ERROR, "c2", null);
        parent.add(child1);
        assertFalse(parent.remove(child2));
        assertTrue(parent.hasChildren());
    }

    // -------------------------------------------------------------------------
    //  Tests for getLevel()
    // -------------------------------------------------------------------------

    @Test
    public void getLevelReturnsConstructorValue() {
        StatusBase s = newStatus(Status.WARN, "msg", null);
        assertEquals(Status.WARN, s.getLevel());
    }

    // -------------------------------------------------------------------------
    //  Tests for getEffectiveLevel()
    // -------------------------------------------------------------------------

    @Test
    public void effectiveLevelIsOwnLevelWhenNoChildren() {
        StatusBase s = newStatus(Status.INFO, "msg", null);
        assertEquals(Status.INFO, s.getEffectiveLevel());
    }

    @Test
    public void effectiveLevelIsMaximumAmongSelfAndChildren() {
        StatusBase parent = newStatus(Status.INFO, "parent", null);
        StatusBase childLow = newStatus(Status.WARN, "low", null);
        StatusBase childHigh = newStatus(Status.ERROR, "high", null);
        parent.add(childLow);
        parent.add(childHigh);
        assertEquals(Status.ERROR, parent.getEffectiveLevel());
    }

    @Test
    public void effectiveLevelIsRecursiveThroughGrandChildren() {
        StatusBase root = newStatus(Status.INFO, "root", null);
        StatusBase child = newStatus(Status.WARN, "child", null);
        StatusBase grandChild = newStatus(Status.ERROR, "grand", null);
        child.add(grandChild);
        root.add(child);
        assertEquals(Status.ERROR, root.getEffectiveLevel());
    }

    // -------------------------------------------------------------------------
    //  Tests for getMessage(), getOrigin(), getThrowable(), getTimestamp()
    // -------------------------------------------------------------------------

    @Test
    public void gettersReturnValuesPassedToConstructor() {
        Throwable t = new IllegalArgumentException("boom");
        Object origin = new Object();
        StatusBase s = newStatus(Status.WARN, "testMessage", origin, t);
        assertEquals("testMessage", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(t, s.getThrowable());
        // timestamp should be a recent value (within the last second)
        long now = System.currentTimeMillis();
        assertThat(s.getTimestamp(), both(greaterThanOrEqualTo(now - 1000L)).and(lessThanOrEqualTo(now)));
    }

    // -------------------------------------------------------------------------
    //  Tests for toString()
    // -------------------------------------------------------------------------

    @Test
    public void toStringFormatsLevelAndMessageWhenOriginAndThrowableAreNull() {
        StatusBase s = newStatus(Status.INFO, "simple", null);
        assertEquals("INFO simple", s.toString());
    }

    @Test
    public void toStringIncludesOriginWhenPresent() {
        Object origin = "myOrigin";
        StatusBase s = newStatus(Status.WARN, "msg", origin);
        assertEquals("WARN in myOrigin - msg", s.toString());
    }

    @Test
    public void toStringIncludesThrowableWhenPresent() {
        Throwable t = new RuntimeException("failure");
        StatusBase s = newStatus(Status.ERROR, "msg", null, t);
        assertEquals("ERROR msg " + t.toString(), s.toString());
    }

    @Test
    public void toStringCombinesAllPartsWhenBothOriginAndThrowableArePresent() {
        Object origin = "originObj";
        Throwable t = new IllegalStateException("bad");
        StatusBase s = newStatus(Status.ERROR, "msg", origin, t);
        assertEquals("ERROR in originObj - msg " + t.toString(), s.toString());
    }

    // -------------------------------------------------------------------------
    //  Tests for equals() and hashCode()
    // -------------------------------------------------------------------------

    @Test
    public void equalsIsReflexive() {
        StatusBase s = newStatus(Status.INFO, "msg", null);
        assertTrue(s.equals(s));
    }

    @Test
    public void equalsReturnsFalseForDifferentClass() {
        StatusBase s = newStatus(Status.INFO, "msg", null);
        assertFalse(s.equals("a string"));
    }

    @Test
    public void equalsConsidersLevelMessageAndTimestamp() throws Exception {
        // Two instances created one after another have different timestamps => not equal
        StatusBase s1 = newStatus(Status.INFO, "msg", null);
        Thread.sleep(1); // ensure timestamp difference
        StatusBase s2 = newStatus(Status.INFO, "msg", null);
        assertFalse(s1.equals(s2));

        // Force same timestamp via reflection to test logical equality
        java.lang.reflect.Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long fixedTs = 123456789L;
        tsField.setLong(s1, fixedTs);
        tsField.setLong(s2, fixedTs);
        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void hashCodeIsConsistentWithEquals() throws Exception {
        StatusBase s1 = newStatus(Status.WARN, "hello", null);
        StatusBase s2 = newStatus(Status.WARN, "hello", null);
        // Align timestamps
        java.lang.reflect.Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long ts = System.currentTimeMillis();
        tsField.setLong(s1, ts);
        tsField.setLong(s2, ts);
        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }
}
