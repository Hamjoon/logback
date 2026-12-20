package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LifeCycleManagerTest {

    /**
     * Simple concrete implementation of {@link LifeCycle} used only for testing.
     */
    private static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        private int startCallCount = 0;
        private int stopCallCount = 0;

        @Override
        public void start() {
            started = true;
            startCallCount++;
        }

        @Override
        public void stop() {
            started = false;
            stopCallCount++;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public int getStartCallCount() {
            return startCallCount;
        }

        public int getStopCallCount() {
            return stopCallCount;
        }
    }

    /*--------------------------------------------------------------------
     *  Public methods of LifeCycleManager (extracted)
     *--------------------------------------------------------------------
     *  void register(LifeCycle component)
     *  void reset()
     *--------------------------------------------------------------------*/

    /**
     * Basic test: a component that is started must be stopped when the manager is reset.
     */
    @Test
    public void testRegisterAndResetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc = new SimpleLifeCycle();

        lc.start();                     // component is started
        assertTrue(lc.isStarted());

        manager.register(lc);
        manager.reset();                // should stop the component

        assertFalse(lc.isStarted());
        assertEquals(1, lc.getStopCallCount());
    }

    /**
     * Verify that only components which are started are stopped during reset.
     */
    @Test
    public void testResetStopsOnlyStartedComponents() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle startedComp = new SimpleLifeCycle();
        SimpleLifeCycle notStartedComp = new SimpleLifeCycle();

        startedComp.start();            // this one is started
        // notStartedComp remains not started

        manager.register(startedComp);
        manager.register(notStartedComp);

        manager.reset();

        // started component must have been stopped
        assertFalse(startedComp.isStarted());
        assertEquals(1, startedComp.getStopCallCount());

        // not‑started component must remain untouched
        assertFalse(notStartedComp.isStarted());
        assertEquals(0, notStartedComp.getStopCallCount());
    }

    /**
     * After a reset the internal collection must be cleared; a subsequent reset
     * must not affect components that were registered before the first reset.
     */
    @Test
    public void testResetClearsComponents() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle first = new SimpleLifeCycle();
        first.start();
        manager.register(first);

        manager.reset();                // clears the collection

        // Register a new component after the clear
        SimpleLifeCycle second = new SimpleLifeCycle();
        second.start();
        manager.register(second);

        manager.reset();

        // first component should have been stopped only once (during the first reset)
        assertEquals(1, first.getStopCallCount());

        // second component should be stopped now
        assertEquals(1, second.getStopCallCount());
    }

    /**
     * Registering a {@code null} component is allowed by the Set, but when
     * {@code reset()} iterates over the set a {@link NullPointerException}
     * will be thrown. This test confirms that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testRegisterNullComponentLeadsToNPEOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null);
        manager.reset();                // should throw NPE
    }

    /**
     * Because the internal collection is a {@link java.util.Set}, duplicate
     * registrations are ignored. The component must be stopped exactly once.
     */
    @Test
    public void testDuplicateRegistrationStopsOnlyOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc = new SimpleLifeCycle();

        lc.start();
        manager.register(lc);
        manager.register(lc);           // duplicate registration – Set ignores it

        manager.reset();

        assertFalse(lc.isStarted());
        assertEquals(1, lc.getStopCallCount());
    }

    /**
     * Verify that calling {@code reset()} on an empty manager does not throw
     * any exception.
     */
    @Test
    public void testResetOnEmptyManagerDoesNotFail() {
        LifeCycleManager manager = new LifeCycleManager();
        // No components registered
        manager.reset();                // should be a no‑op and not throw
    }
}
