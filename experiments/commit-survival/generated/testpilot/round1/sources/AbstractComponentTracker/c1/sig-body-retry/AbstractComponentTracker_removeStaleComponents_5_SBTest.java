package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_SBTest {

    /**
     * Concrete test implementation of {@link AbstractComponentTracker} that
     * records whether the internal helper methods are invoked.
     */
    private static class TestTracker extends AbstractComponentTracker {
        // control flag for the early‑exit condition
        boolean tooSoon = false;

        // flags to record method invocations
        boolean removeExcedentCalled = false;
        boolean removeStaleMainCalled = false;
        boolean removeStaleLingerersCalled = false;

        @Override
        protected boolean isTooSoonForRemovalIteration(long now) {
            return tooSoon;
        }

        @Override
        protected void removeExcedentComponents() {
            removeExcedentCalled = true;
        }

        @Override
        protected void removeStaleComponentsFromMainMap(long now) {
            removeStaleMainCalled = true;
        }

        @Override
        protected void removeStaleComponentsFromLingerersMap(long now) {
            removeStaleLingerersCalled = true;
        }

        // The abstract class also requires a concrete implementation of
        // getComponentCount(), but it is not used by the method under test.
        @Override
        public int getComponentCount() {
            return 0;
        }

        // Another abstract method that must be implemented even though it is
        // not exercised by the test.
        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we can simply return false.
            return false;
        }
    }

    @Test
    public void testRemoveStaleComponents() {
        TestTracker tracker = new TestTracker();

        // -----------------------------------------------------------------
        // 1. When the early‑exit condition is true, no removal work should be
        //    performed.
        // -----------------------------------------------------------------
        tracker.tooSoon = true;
        tracker.removeStaleComponents(123L);
        assertFalse("removeExcedentComponents must NOT be called when too soon",
                tracker.removeExcedentCalled);
        assertFalse("removeStaleComponentsFromMainMap must NOT be called when too soon",
                tracker.removeStaleMainCalled);
        assertFalse("removeStaleComponentsFromLingerersMap must NOT be called when too soon",
                tracker.removeStaleLingerersCalled);

        // Reset flags for the next scenario
        tracker.removeExcedentCalled = false;
        tracker.removeStaleMainCalled = false;
        tracker.removeStaleLingerersCalled = false;

        // -----------------------------------------------------------------
        // 2. When the early‑exit condition is false, all removal helpers must be
        //    invoked exactly once.
        // -----------------------------------------------------------------
        tracker.tooSoon = false;
        tracker.removeStaleComponents(456L);
        assertTrue("removeExcedentComponents should be called when not too soon",
                tracker.removeExcedentCalled);
        assertTrue("removeStaleComponentsFromMainMap should be called when not too soon",
                tracker.removeStaleMainCalled);
        assertTrue("removeStaleComponentsFromLingerersMap should be called when not too soon",
                tracker.removeStaleLingerersCalled);
    }
}
