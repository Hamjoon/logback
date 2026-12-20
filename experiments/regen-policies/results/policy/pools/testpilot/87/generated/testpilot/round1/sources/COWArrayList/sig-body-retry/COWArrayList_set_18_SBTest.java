package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_set_18_SBTest {

    /**
     * Subclass that provides a no‑arg constructor for {@link COWArrayList}
     * and a helper to inspect the internal {@code stale} flag via reflection.
     */
    @SuppressWarnings("unchecked")
    private static class TestableCOWArrayList<E> extends COWArrayList<E> {

        TestableCOWArrayList() {
            // COWArrayList only offers a constructor that takes an array.
            // We pass an empty array of the appropriate generic type.
            super((E[]) new Object[0]);
        }

        /**
         * Returns {@code true} if the internal {@code stale} flag has been set.
         * The flag is package‑private in the original class, so we access it
         * reflectively.
         */
        boolean isStaleMarked() {
            try {
                java.lang.reflect.Field staleField = COWArrayList.class.getDeclaredField("stale");
                staleField.setAccessible(true);
                return staleField.getBoolean(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to read stale flag", e);
            }
        }
    }

    @Test
    public void testSet() {
        // Arrange: create a list with three elements.
        TestableCOWArrayList<String> list = new TestableCOWArrayList<>();
        list.add("alpha");
        list.add("bravo");
        list.add("charlie");

        // Act: replace the element at index 1.
        String previous = list.set(1, "zulu");

        // Assert: the returned value is the old element.
        assertEquals("bravo", previous);
        // The element at index 1 is now the new one.
        assertEquals("zulu", list.get(1));
        // The size of the list is unchanged.
        assertEquals(3, list.size());
        // markAsStale() must have been called during set().
        assertTrue("markAsStale should have been invoked", list.isStaleMarked());
    }
}
