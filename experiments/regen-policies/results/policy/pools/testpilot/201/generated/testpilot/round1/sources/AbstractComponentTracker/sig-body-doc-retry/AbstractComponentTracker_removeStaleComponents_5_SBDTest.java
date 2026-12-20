package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTracker_removeStaleComponents_5_SBDTest {

    /**
     * Verify that {@link AbstractComponentTracker#removeStaleComponents(long)}:
     * <ul>
     *   <li>returns early when {@code isTooSoonForRemovalIteration} is {@code true}
     *       (i.e. no removal helper methods are invoked), and</li>
     *   <li>executes the three removal helper methods when the early‑exit condition
     *       is {@code false}.</li>
     * </ul>
     */
    @Test
    public void testRemoveStaleComponents() {
        // -----------------------------------------------------------------
        // 1) Early‑exit path – isTooSoonForRemovalIteration returns true
        // -----------------------------------------------------------------
        MyTracker earlyExitTracker = Mockito.spy(new MyTracker());
        long earlyNow = 1L;
        // force the early‑exit condition
        Mockito.doReturn(true).when(earlyExitTracker).isTooSoonForRemovalIteration(earlyNow);

        earlyExitTracker.removeStaleComponents(earlyNow);

        // none of the removal helpers must be called
        Mockito.verify(earlyExitTracker, Mockito.never()).removeExcedentComponents();
        Mockito.verify(earlyExitTracker, Mockito.never())
                .removeStaleComponentsFromMainMap(Mockito.anyLong());
        Mockito.verify(earlyExitTracker, Mockito.never())
                .removeStaleComponentsFromLingerersMap(Mockito.anyLong());

        // -----------------------------------------------------------------
        // 2) Normal removal path – isTooSoonForRemovalIteration returns false
        // -----------------------------------------------------------------
        MyTracker normalTracker = Mockito.spy(new MyTracker());
        long normalNow = 2L;
        // allow the removal iteration to proceed
        Mockito.doReturn(false).when(normalTracker).isTooSoonForRemovalIteration(normalNow);

        normalTracker.removeStaleComponents(normalNow);

        // each helper must be invoked exactly once with the supplied timestamp
        Mockito.verify(normalTracker, Mockito.times(1)).removeExcedentComponents();
        Mockito.verify(normalTracker, Mockito.times(1))
                .removeStaleComponentsFromMainMap(normalNow);
        Mockito.verify(normalTracker, Mockito.times(1))
                .removeStaleComponentsFromLingerersMap(normalNow);
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * sufficient for the test. The generic type is {@link Object} because the
     * tracker does not depend on any specific component behaviour for the
     * methods we are exercising.
     *
     * The protected helper methods of {@code AbstractComponentTracker} are
     * overridden with {@code public} visibility so that Mockito can verify
     * their invocations.
     */
    private static class MyTracker extends AbstractComponentTracker<Object> {

        MyTracker() {
            // use the default removal delay and max component count from CoreConstants
            super(CoreConstants.DEFAULT_COMPONENT_REMOVAL_DELAY,
                  CoreConstants.DEFAULT_MAX_COMPONENT_COUNT);
        }

        @Override
        protected String getComponentName(Object component) {
            // a simple, deterministic name for debugging / logging
            return component == null ? "null" : component.toString();
        }

        /* -----------------------------------------------------------------
         * Required abstract method – for the purpose of this test we simply
         * claim that no component is ever stale.
         * ----------------------------------------------------------------- */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /* -----------------------------------------------------------------
         * Expose the protected helper methods as public so that the test can
         * stub and verify them with Mockito.
         * ----------------------------------------------------------------- */
        @Override
        public boolean isTooSoonForRemovalIteration(long now) {
            return super.isTooSoonForRemovalIteration(now);
        }

        @Override
        public void removeExcedentComponents() {
            super.removeExcedentComponents();
        }

        @Override
        public void removeStaleComponentsFromMainMap(long now) {
            super.removeStaleComponentsFromMainMap(now);
        }

        @Override
        public void removeStaleComponentsFromLingerersMap(long now) {
            super.removeStaleComponentsFromLingerersMap(now);
        }
    }
}
