package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#set(int, Object)}.
 */
public class COWArrayList_set_18_SBTest {

    /**
     * Subclass that records whether the internal {@code stale} flag was set.
     */
    private static class SpyCOWArrayList<E> extends COWArrayList<E> {

        // Reflection handle to the private {@code stale} field of COWArrayList
        private static final Field STALE_FIELD;

        static {
            try {
                STALE_FIELD = COWArrayList.class.getDeclaredField("stale");
                STALE_FIELD.setAccessible(true);
            } catch (NoSuchFieldException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        /**
         * COWArrayList does not have a no‑arg constructor; it expects an initial
         * array.  We pass an empty array of the appropriate generic type.
         */
        @SuppressWarnings("unchecked")
        SpyCOWArrayList() {
            super((E[]) new Object[0]);
        }

        /** Returns the current value of the {@code stale} flag. */
        boolean isStaleCalled() {
            try {
                return (boolean) STALE_FIELD.get(this);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** Resets the {@code stale} flag to {@code false}. */
        void resetStaleFlag() {
            try {
                STALE_FIELD.set(this, false);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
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
        List<String> expected = Arrays.asList("first", "replaced");
        assertEquals("List content must remain unchanged after exception", expected, list);
    }
}
