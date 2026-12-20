package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Tests for {@link StatusBase#iterator()}.
 */
public class StatusBase_iterator_3_SBTest {

    /**
     * Verifies that {@code iterator()} returns an empty iterator when no children
     * have been added and that it returns an iterator over the added children
     * afterwards.
     */
    @Test
    public void testIterator() {
        // ---- scenario 1: no children -------------------------------------------------
        TestStatus parent = new TestStatus();
        Iterator<Status> emptyIt = parent.iterator();
        assertFalse("Iterator should be empty when no children have been added", emptyIt.hasNext());

        // ---- scenario 2: after adding a child -----------------------------------------
        TestStatus child = new TestStatus();
        parent.add(child);                     // adds the child to the internal list
        Iterator<Status> it = parent.iterator();

        assertTrue("Iterator should contain an element after a child is added", it.hasNext());
        Status retrieved = it.next();
        assertSame("The iterator should return the exact child that was added", child, retrieved);
        assertFalse("Iterator should contain only the single added child", it.hasNext());
    }

    /**
     * Minimal concrete implementation of {@link StatusBase} required for testing.
     */
    private static class TestStatus extends StatusBase {
        /**
         * Constructs a {@code TestStatus} with default values suitable for the test.
         * The {@link StatusBase} class does not provide a no‑arg constructor, so we
         * delegate to one of its existing constructors.
         */
        TestStatus() {
            // Use INFO level, a generic message and no origin object.
            super(Status.INFO, "test", null);
        }
    }
}
