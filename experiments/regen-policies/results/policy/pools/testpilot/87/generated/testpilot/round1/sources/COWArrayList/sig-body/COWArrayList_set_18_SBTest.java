package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_set_18_SBTest {

    /**
     * Subclass that records whether {@code markAsStale()} was invoked.
     */
    private static class TestableCOWArrayList<E> extends COWArrayList<E> {
        boolean staleMarked = false;

        @Override
        protected void markAsStale() {
            staleMarked = true;
            // The original implementation may be a no‑op; we don't need to invoke it for the test.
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
        assertTrue("markAsStale should have been invoked", list.staleMarked);
    }
}
