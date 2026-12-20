package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_set_18_SBTest {

    /**
     * A thin subclass that allows us to inspect the private {@code stale} flag of
     * {@link COWArrayList}. The original class does not expose a protected
     * {@code markAsStale()} method, so we cannot override it. Instead we invoke the
     * constructor that expects an initial array (an empty one) and use reflection
     * to read the private {@code stale} field after the operation.
     */
    private static class TestCOWArrayList<E> extends COWArrayList<E> {

        @SuppressWarnings("unchecked")
        public TestCOWArrayList() {
            // COWArrayList does not have a no‑arg constructor; it requires an
            // initial array. We pass an empty array of the appropriate generic type.
            super((E[]) new Object[0]);
        }

        /**
         * Returns the value of the private {@code stale} flag inside {@link COWArrayList}.
         */
        boolean isStale() {
            try {
                java.lang.reflect.Field staleField = COWArrayList.class.getDeclaredField("stale");
                staleField.setAccessible(true);
                return staleField.getBoolean(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access stale flag", e);
            }
        }
    }

    @Test
    public void testSet() {
        // Arrange: create a list with three elements.
        TestCOWArrayList<String> list = new TestCOWArrayList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Act: replace the element at index 1.
        String previous = list.set(1, "replaced");

        // Assert: the returned value is the old element.
        assertEquals("second", previous);
        // The element at index 1 is now the new one.
        assertEquals("replaced", list.get(1));
        // The list size is unchanged.
        assertEquals(3, list.size());
        // The internal stale flag must have been set.
        assertTrue("markAsStale should have been called (stale flag true)", list.isStale());
    }
}
