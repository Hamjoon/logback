package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link LifeCycleManager}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic registration behaviour</li>
 *   <li>resetting – stopping started components and clearing the internal set</li>
 *   <li>edge cases such as duplicate registration, null registration and components that are not started</li>
 * </ul>
 *
 * No external mocking frameworks are used – a small concrete {@code TestLifeCycle}
 * implementation is defined inside the test class to observe interactions.
 */
public class LifeCycleManagerTest {

    /**
     * Simple {@link LifeCycle} implementation that records calls to {@code start()}
     * and {@code stop()}.  It can be queried for the number of times {@code stop()}
     * was invoked and whether it is currently in the started state.
     */
    private static class TestLifeCycle implements LifeCycle {
        private boolean started = false;
        private int stopCallCount = 0;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            // In a real component stop() would also change the started flag,
            // we mimic that behaviour here.
            started = false;
            stopCallCount++;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public int getStopCallCount() {
            return stopCallCount;
        }
    }

    /**
     * 1. Verify that a component registered with the manager is present
     *    (indirectly verified by the fact that {@code reset()} will act on it).
     */
    @Test
    public void testRegisterAddsComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        // component is not started – reset should not call stop()
        manager.register(component);
        manager.reset();

        assertEquals("stop() should not be called for a non‑started component",
                0, component.getStopCallCount());
    }

    /**
     * 2. When a registered component is started, {@code reset()} must invoke {@code stop()}.
     */
    @Test
    public void testResetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();               // put component in started state
        manager.register(component);
        manager.reset();

        assertEquals("stop() should be called exactly once for a started component",
                1, component.getStopCallCount());
        assertFalse("Component should be not started after stop()", component.isStarted());
    }

    /**
     * 3. Components that are not started must not be stopped during reset.
     */
    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle(); // never started

        manager.register(component);
        manager.reset();

        assertEquals("stop() must not be called for an unstarted component",
                0, component.getStopCallCount());
    }

    /**
     * 4. Registering the same component multiple times must not cause multiple stops
     *    because the internal collection is a {@code Set}.
     */
    @Test
    public void testDuplicateRegistrationStopsOnlyOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration
        manager.reset();

        assertEquals("stop() should be called only once even if registered twice",
                1, component.getStopCallCount());
    }

    /**
     * 5. After a reset the manager must be empty – a second reset must not interact
     *    with already‑stopped components.
     */
    @Test
    public void testResetClearsComponents() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.reset(); // first reset – should stop component

        // Reset again – nothing should happen because the set is now empty
        manager.reset();

        assertEquals("stop() should have been called only once total",
                1, component.getStopCallCount());
    }

    /**
     * 6. Registering {@code null} is allowed by {@code HashSet}, but invoking {@code reset()}
     *    will cause a {@link NullPointerException} when the manager tries to call
     *    {@code isStarted()} on the null entry.  This edge case is documented and tested.
     */
    @Test(expected = NullPointerException.class)
    public void testResetWithNullComponentThrowsNPE() {
        LifeCycleManager manager = new LifeCycleManager();

        manager.register(null); // legal for HashSet, illegal for later use
        manager.reset();        // should throw NPE
    }

    /**
     * 7. Registering multiple distinct components – each started component must be stopped
     *    exactly once, and each unstarted component must not be stopped.
     */
    @Test
    public void testResetMultipleComponentsMixedState() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle started1 = new TestLifeCycle();
        TestLifeCycle started2 = new TestLifeCycle();
        TestLifeCycle notStarted = new TestLifeCycle();

        started1.start();
        started2.start();
        // notStarted remains unstarted

        manager.register(started1);
        manager.register(started2);
        manager.register(notStarted);

        manager.reset();

        assertEquals("First started component should be stopped once", 1, started1.getStopCallCount());
        assertEquals("Second started component should be stopped once", 1, started2.getStopCallCount());
        assertEquals("Unstarted component must not be stopped", 0, notStarted.getStopCallCount());
    }
}
