package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link COWArrayList#set(int, Object)}.
 */
public class COWArrayList_set_18_SBTest {

    /**
     * Subclass that records whether {@code markAsStale()} was invoked.
     */
    private static class SpyCOWArrayList<E> extends COWArrayList<E> {
        private boolean staleCalled = false;

        @Override
        protected void markAsStale() {
            staleCalled = true;
            super.markAsStale();
        }

        boolean isStaleCalled() {
            return staleCalled;
        }

        void resetStaleFlag() {
            staleCalled = false;
        }
    }

    @Test
    public void testSet() {
        // Prepare a list with two elements.
        SpyCOWArrayList<String> list = new SpyCOWArrayList<>();
        list.add("first");
        list.add("second");

        // Normal set operation – replace element at index 1.
        String old = list.set(1, "replaced");
        assertEquals("The returned value must be the previous element", "second", old);
        assertEquals("The element at index 1 must be the newly set value", "replaced", list.get(1));
        assertTrue("markAsStale() should have been called on a successful set", list.isStaleCalled());

        // Reset the flag and verify that a failing set does NOT call markAsStale().
        list.resetStaleFlag();
        try {
            list.set(5, "out-of-bounds");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
        assertFalse("markAsStale() must not be called when set throws", list.isStaleCalled());

        // Verify that the list content is unchanged after the failed operation.
        List<String> expected = java.util.Arrays.asList("first", "replaced");
        assertEquals("List content must remain unchanged after exception", expected, list);
    }
}
