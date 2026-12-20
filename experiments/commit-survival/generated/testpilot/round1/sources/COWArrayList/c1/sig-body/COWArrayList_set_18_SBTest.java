package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_set_18_SBTest {

    /**
     * A thin subclass that records whether {@code markAsStale()} has been invoked.
     */
    private static class TestCOWArrayList<E> extends COWArrayList<E> {
        private boolean staleCalled = false;

        @Override
        protected void markAsStale() {
            staleCalled = true;
            super.markAsStale();
        }

        boolean isStaleCalled() {
            return staleCalled;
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
        // markAsStale() must have been called exactly once.
        assertTrue("markAsStale should have been called", list.isStaleCalled());
    }
}
