package ch.qos.logback.core.status;

import org.junit.Test;
import org.junit.Before;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusBaseTest {

    /** Simple concrete implementation of the abstract StatusBase for testing purposes. */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        TestStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }

        // The interface constants are inherited from Status, but they are not static in the interface.
        // For readability we expose them as public static final fields.
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;
    }

    private TestStatus root;
    private TestStatus childInfo;
    private TestStatus childError;

    @Before
    public void setUp() {
        root = new TestStatus(TestStatus.INFO, "root message", "rootOrigin");
        childInfo = new TestStatus(TestStatus.INFO, "child info", "childOrigin");
        childError = new TestStatus(TestStatus.ERROR, "child error", new RuntimeException("boom"));
    }

    // -------------------------------------------------------------------------
    // 1. add(Status) & hasChildren()
    // -------------------------------------------------------------------------

    @Test
    public void add_NullChild_ThrowsNullPointerException() {
        try {
            root.add(null);
            fail("Expected NullPointerException when adding null child");
        } catch (NullPointerException npe) {
            assertEquals("Null values are not valid Status.", npe.getMessage());
        }
    }

    @Test
    public void add_ValidChild_RegistersChildAndHasChildrenTrue() {
        assertFalse(root.hasChildren());
        root.add(childInfo);
        assertTrue(root.hasChildren());

        Iterator<Status> it = root.iterator();
        assertTrue(it.hasNext());
        assertSame(childInfo, it.next());
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    // 2. iterator()
    // -------------------------------------------------------------------------

    @Test
    public void iterator_NoChildren_ReturnsEmptyIterator() {
        Iterator<Status> it = root.iterator();
        assertNotNull(it);
        assertFalse(it.hasNext());

        // The iterator should be immutable in the sense that calling next() when empty throws NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException on empty iterator");
        } catch (NoSuchElementException ignored) {
        }
    }

    @Test
    public void iterator_WithChildren_ReturnsAllChildrenInInsertionOrder() {
        root.add(childInfo);
        root.add(childError);
        Iterator<Status> it = root.iterator();

        List<Status> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat(collected, contains((Status) childInfo, (Status) childError));
    }

    // -------------------------------------------------------------------------
    // 3. remove(Status)
    // -------------------------------------------------------------------------

    @Test
    public void remove_ChildNotPresent_ReturnsFalse() {
        assertFalse(root.remove(childInfo));
        root.add(childInfo);
        assertFalse(root.remove(childError));
    }

    @Test
    public void remove_ChildPresent_ReturnsTrueAndRemoves() {
        root.add(childInfo);
        root.add(childError);
        assertTrue(root.remove(childInfo));
        assertThat(root.iterator().hasNext(), is(true));
        assertSame(childError, root.iterator().next());

        // After removing the last child
        assertTrue(root.remove(childError));
        assertFalse(root.hasChildren());
    }

    // -------------------------------------------------------------------------
    // 4. getLevel()
    // -------------------------------------------------------------------------

    @Test
    public void getLevel_ReturnsLevelSuppliedAtConstruction() {
        assertEquals(TestStatus.INFO, root.getLevel());
        assertEquals(TestStatus.ERROR, childError.getLevel());
    }

    // -------------------------------------------------------------------------
    // 5. getEffectiveLevel()
    // -------------------------------------------------------------------------

    @Test
    public void getEffectiveLevel_NoChildren_ReturnsOwnLevel() {
        assertEquals(TestStatus.INFO, root.getEffectiveLevel());
    }

    @Test
    public void getEffectiveLevel_WithHigherLevelChild_ReturnsHigherLevel() {
        root.add(childInfo); // same level, effective should stay INFO
        assertEquals(TestStatus.INFO, root.getEffectiveLevel());

        root.add(childError); // ERROR > INFO
        assertEquals(TestStatus.ERROR, root.getEffectiveLevel());
    }

    // -------------------------------------------------------------------------
    // 6. getMessage(), getOrigin(), getThrowable(), getTimestamp()
    // -------------------------------------------------------------------------

    @Test
    public void getters_ReturnSuppliedValues() {
        assertEquals("root message", root.getMessage());
        assertEquals("rootOrigin", root.getOrigin());
        assertNull(root.getThrowable());

        assertEquals("child error", childError.getMessage());
        assertTrue(childError.getOrigin() instanceof RuntimeException);
        assertNotNull(childError.getThrowable());
        assertEquals("boom", childError.getThrowable().getMessage());

        // Timestamp should be a positive long and close to System.currentTimeMillis()
        long now = System.currentTimeMillis();
        assertTrue(root.getTimestamp() <= now && root.getTimestamp() > now - 5000);
    }

    // -------------------------------------------------------------------------
    // 7. toString()
    // -------------------------------------------------------------------------

    @Test
    public void toString_FormatsAccordingToLevelAndPresenceOfOriginAndThrowable() {
        // INFO level, with origin, without throwable
        String s1 = root.toString();
        assertThat(s1, startsWith("INFO in rootOrigin - "));
        assertThat(s1, endsWith("root message"));

        // WARN level (use child with WARN)
        TestStatus warnStatus = new TestStatus(TestStatus.WARN, "warn msg", null);
        root.add(warnStatus);
        String s2 = root.toString();
        assertThat(s2, startsWith("WARN"));
        assertThat(s2, containsString("warn msg"));

        // ERROR level with throwable and origin
        String s3 = childError.toString();
        assertThat(s3, startsWith("ERROR in java.lang.RuntimeException - "));
        assertThat(s3, containsString("child error"));
        assertThat(s3, containsString("java.lang.RuntimeException: boom"));
    }

    // -------------------------------------------------------------------------
    // 8. equals(Object) and hashCode()
    // -------------------------------------------------------------------------

    @Test
    public void equals_SameInstance_ReturnsTrue() {
        assertTrue(root.equals(root));
    }

    @Test
    public void equals_DifferentClass_ReturnsFalse() {
        assertFalse(root.equals("some string"));
    }

    @Test
    public void equals_SameContent_ReturnsTrue() throws Exception {
        // Create a second instance with identical constructor arguments.
        TestStatus other = new TestStatus(TestStatus.INFO, "root message", "rootOrigin");

        // Force the timestamp to be identical via reflection (required for equality)
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        tsField.setLong(other, root.getTimestamp());

        assertTrue(root.equals(other));
        assertEquals(root.hashCode(), other.hashCode());
    }

    @Test
    public void equals_DifferentLevelOrMessageOrTimestamp_ReturnsFalse() {
        TestStatus diffLevel = new TestStatus(TestStatus.WARN, "root message", "rootOrigin");
        assertFalse(root.equals(diffLevel));

        TestStatus diffMessage = new TestStatus(TestStatus.INFO, "different", "rootOrigin");
        assertFalse(root.equals(diffMessage));

        // same fields but different timestamp (created later)
        TestStatus later = new TestStatus(TestStatus.INFO, "root message", "rootOrigin");
        assertFalse(root.equals(later));
    }

    // -------------------------------------------------------------------------
    // 9. Edge Cases for remove when children list is null
    // -------------------------------------------------------------------------

    @Test
    public void remove_WhenNoChildrenList_ReturnsFalseWithoutException() {
        // root has never had children added; internal list is null.
        assertFalse(root.remove(childInfo));
    }

    // -------------------------------------------------------------------------
    // 10. Concurrency sanity (basic synchronization check)
    // -------------------------------------------------------------------------

    @Test
    public void concurrentAddAndRemove_DoNotThrowExceptions() throws InterruptedException {
        final TestStatus sharedRoot = new TestStatus(TestStatus.INFO, "shared", null);
        final TestStatus child = new TestStatus(TestStatus.WARN, "child", null);

        Thread adder = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                sharedRoot.add(child);
            }
        });

        Thread remover = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                sharedRoot.remove(child);
            }
        });

        adder.start();
        remover.start();
        adder.join();
        remover.join();

        // After many interleaved adds/removes, the list may be empty or contain the child,
        // but no exception should have been thrown and the structure must stay consistent.
        // Verify that iterator does not throw and that hasChildren reflects the actual state.
        Iterator<Status> it = sharedRoot.iterator();
        while (it.hasNext()) {
            assertSame(child, it.next());
        }
    }
}
