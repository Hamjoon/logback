package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_STest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that creates plain {@link Object} instances, never treats them as stale,
     * and counts how many times {@code newComponent} is invoked.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        private final AtomicInteger creationCount = new AtomicInteger();

        @Override
        protected Object newComponent(String key) {
            creationCount.incrementAndGet();
            return new Object();
        }

        /**
         * In this test we never consider a component stale, so it is always
         * reused for the same key.
         */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        int getCreationCount() {
            return creationCount.get();
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        String keyA = "alpha";
        long ts1 = System.currentTimeMillis();

        // First call for keyA should create a new component.
        Object compA1 = tracker.getOrCreate(keyA, ts1);
        assertNotNull("Component should not be null on first creation", compA1);
        assertEquals("Exactly one component should have been created", 1, tracker.getCreationCount());

        // Second call with the same key should return the same instance, no new creation.
        Object compA2 = tracker.getOrCreate(keyA, ts1 + 1000);
        assertSame("Subsequent call with same key must return the same component", compA1, compA2);
        assertEquals("No additional component should have been created", 1, tracker.getCreationCount());

        // A different key must result in a new component.
        String keyB = "beta";
        Object compB = tracker.getOrCreate(keyB, ts1);
        assertNotNull("Component for a new key must not be null", compB);
        assertNotSame("Component for a different key must be a different instance", compA1, compB);
        assertEquals("Second component creation should be recorded", 2, tracker.getCreationCount());
    }
}
