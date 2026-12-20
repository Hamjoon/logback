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
 * Unit tests for {@link StatusBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API surface (method signatures)</li>
 *   <li>Basic functional behaviour</li>
 *   <li>Edge‑cases and exception handling</li>
 * </ul>
 */
public class StatusBaseTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementation (StatusBase is abstract)              */
    /* --------------------------------------------------------------------- */
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public methods (signatures)                                         */
    /* --------------------------------------------------------------------- */
    // The public methods of StatusBase are:
    //   public synchronized void add(Status child)
    //   public synchronized boolean hasChildren()
    //   public synchronized Iterator<Status> iterator()
    //   public synchronized boolean remove(Status statusToRemove)
    //   public int getLevel()
    //   public synchronized int getEffectiveLevel()
    //   public String getMessage()
    //   public Object getOrigin()
    //   public Throwable getThrowable()
    //   public long getTimestamp()
    //   public String toString()
    //   public boolean equals(Object o)
    //   public int hashCode()

    /* --------------------------------------------------------------------- */
    /* 2. Basic functional tests                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_initialisesFieldsCorrectly() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "msg", "origin");
        assertEquals(Status.INFO, s.getLevel());
        assertEquals("msg", s.getMessage());
        assertEquals("origin", s.getOrigin());
        assertNull(s.getThrowable());
        assertTrue(s.getTimestamp() > 0L);
        assertFalse(s.hasChildren());
    }

    @Test
    public void constructor_withThrowable_initialisesThrowable() {
        Throwable t = new RuntimeException("boom");
        SimpleStatus s = new SimpleStatus(Status.ERROR, "error", null, t);
        assertEquals(Status.ERROR, s.getLevel());
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void addChild_andHasChildren_andIterator() {
        SimpleStatus parent = new SimpleStatus(Status.WARN, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child", null);

        parent.add(child);

        assertTrue(parent.hasChildren());

        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertSame(child, it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void addNullChild_throwsNullPointerException() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        parent.add(null);
    }

    @Test
    public void removeExistingChild_returnsTrueAndRemovesIt() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child", null);
        parent.add(child);

        boolean removed = parent.remove(child);
        assertTrue(removed);
        assertFalse(parent.hasChildren());
        assertFalse(parent.iterator().hasNext());
    }

    @Test
    public void removeNonExistingChild_returnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child", null);
        // not added
        assertFalse(parent.remove(child));
    }

    @Test
    public void removeWhenNoChildren_returnsFalse() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus child = new SimpleStatus(Status.INFO, "child", null);
        assertFalse(parent.remove(child));
    }

    @Test
    public void getEffectiveLevel_returnsMaximumLevelInHierarchy() {
        SimpleStatus root = new SimpleStatus(Status.INFO, "root", null);
        SimpleStatus child1 = new SimpleStatus(Status.WARN, "c1", null);
        SimpleStatus child2 = new SimpleStatus(Status.ERROR, "c2", null);
        SimpleStatus grandChild = new SimpleStatus(Status.INFO, "gc", null);

        root.add(child1);
        root.add(child2);
        child1.add(grandChild);

        // Expected effective level is the highest among INFO,WARN,ERROR = ERROR
        assertEquals(Status.ERROR, root.getEffectiveLevel());
        // Child2 has no children, its effective level is its own level
        assertEquals(Status.ERROR, child2.getEffectiveLevel());
    }

    @Test
    public void toString_containsLevelMessageOriginAndThrowable() {
        Throwable t = new IllegalArgumentException("bad arg");
        SimpleStatus s = new SimpleStatus(Status.WARN, "something went wrong", "MyOrigin", t);
        String txt = s.toString();

        assertThat(txt, containsString("WARN"));
        assertThat(txt, containsString("MyOrigin"));
        assertThat(txt, containsString("something went wrong"));
        assertThat(txt, containsString(t.toString()));
    }

    @Test
    public void toString_withoutOriginOrThrowable_omitsThoseParts() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "just info", null);
        String txt = s.toString();

        assertThat(txt, startsWith("INFO"));
        assertThat(txt, not(containsString("in")));
        assertThat(txt, containsString("just info"));
    }

    @Test
    public void equalsAndHashCode_behaviour() throws Exception {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg", "orig");
        // Clone s1 via reflection to copy timestamp, level and message
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "msg", "orig");

        // Force same timestamp
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long ts = (Long) tsField.get(s1);
        tsField.set(s2, ts);

        // Reflexive
        assertTrue(s1.equals(s1));
        // Symmetric
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        // Consistent hashCode
        assertEquals(s1.hashCode(), s2.hashCode());

        // Different level
        SimpleStatus sDiffLevel = new SimpleStatus(Status.WARN, "msg", "orig");
        tsField.set(sDiffLevel, ts);
        assertFalse(s1.equals(sDiffLevel));

        // Different message
        SimpleStatus sDiffMsg = new SimpleStatus(Status.INFO, "other", "orig");
        tsField.set(sDiffMsg, ts);
        assertFalse(s1.equals(sDiffMsg));

        // Different timestamp
        SimpleStatus sDiffTs = new SimpleStatus(Status.INFO, "msg", "orig");
        // leave timestamp as created (different)
        assertFalse(s1.equals(sDiffTs));

        // Null and different class
        assertFalse(s1.equals(null));
        assertFalse(s1.equals("some string"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case / exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void iterator_whenNoChildren_returnsEmptyIterator() {
        SimpleStatus s = new SimpleStatus(Status.INFO, "no children", null);
        Iterator<Status> it = s.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    @Test
    public void addMultipleChildren_preservesInsertionOrder() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        SimpleStatus childA = new SimpleStatus(Status.INFO, "A", null);
        SimpleStatus childB = new SimpleStatus(Status.INFO, "B", null);
        SimpleStatus childC = new SimpleStatus(Status.INFO, "C", null);

        parent.add(childA);
        parent.add(childB);
        parent.add(childC);

        List<Status> collected = new ArrayList<>();
        parent.iterator().forEachRemaining(collected::add);
        assertEquals(3, collected.size());
        assertSame(childA, collected.get(0));
        assertSame(childB, collected.get(1));
        assertSame(childC, collected.get(2));
    }

    @Test
    public void getEffectiveLevel_withNoChildren_returnsOwnLevel() {
        SimpleStatus s = new SimpleStatus(Status.WARN, "solo", null);
        assertEquals(Status.WARN, s.getEffectiveLevel());
    }

    @Test
    public void removeNullChild_returnsFalseAndDoesNotThrow() {
        SimpleStatus parent = new SimpleStatus(Status.INFO, "parent", null);
        assertFalse(parent.remove(null));
    }
}
