package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link LifeCycleManager}.
 *
 * The tests use a simple concrete implementation of {@link LifeCycle}
 * defined as a private static class inside the test file.  This avoids the
 * need for any external mocking frameworks while still allowing us to
 * verify that {@code register()} stores components and that {@code reset()}
 * stops only the components that are started and clears the internal set.
 */
public class LifeCycleManagerTest {

    /**
     * Minimal concrete {@link LifeCycle} implementation that records the
     * number of times {@code start()} and {@code stop()} are invoked and
     * maintains a {@code started} flag.
     */
    private static class TestLifeCycle implements LifeCycle {
        private boolean started = false;
        private int startCount = 0;
        private int stopCount = 0;

        @Override
        public void start() {
            started = true;
            startCount++;
        }

        @Override
        public void stop() {
            started = false;
            stopCount++;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public int getStartCount() {
            return startCount;
        }

        public int getStopCount() {
            return stopCount;
        }
    }

    /**
     * Verify that a component which is **not** started is registered
     * correctly and that {@code reset()} does **not** invoke {@code stop()}
     * on it.
     */
    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle(); // never started

        manager.register(component);
        manager.reset();

        assertFalse("Component should remain not started", component.isStarted());
        assertEquals("stop() should not have been called", 0, component.getStopCount());
    }

    /**
     * Verify that a started component is stopped exactly once when
     * {@code reset()} is called and that the manager clears its internal
     * collection so a subsequent reset does not stop it again.
     */
    @Test
    public void testResetStopsStartedComponentAndClearsCollection() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();            // component is now started
        manager.register(component);
        manager.reset();

        assertFalse("Component should be stopped after reset", component.isStarted());
        assertEquals("stop() should have been called exactly once", 1, component.getStopCount());

        // Register a *different* component and reset again.
        TestLifeCycle secondComponent = new TestLifeCycle();
        secondComponent.start();
        manager.register(secondComponent);
        manager.reset();

        // The first component must NOT be stopped again.
        assertEquals("First component's stop count should remain 1", 1, component.getStopCount());
        // The second component should have been stopped once.
        assertEquals("Second component's stop count should be 1", 1, secondComponent.getStopCount());
    }

    /**
     * Verify that when multiple components are registered, only those that
     * are started are stopped during a reset.
     */
    @Test
    public void testResetStopsOnlyStartedComponentsAmongMany() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle started1 = new TestLifeCycle();
        TestLifeCycle started2 = new TestLifeCycle();
        TestLifeCycle notStarted = new TestLifeCycle();

        started1.start();
        started2.start();
        // notStarted remains stopped

        manager.register(started1);
        manager.register(started2);
        manager.register(notStarted);

        manager.reset();

        assertFalse(started1.isStarted());
        assertFalse(started2.isStarted());
        assertFalse(notStarted.isStarted());

        assertEquals(1, started1.getStopCount());
        assertEquals(1, started2.getStopCount());
        assertEquals(0, notStarted.getStopCount());
    }

    /**
     * Verify that registering the same component multiple times does not
     * cause {@code stop()} to be invoked more than once because the internal
     * collection is a {@link java.util.Set}.
     */
    @Test
    public void testDuplicateRegistrationStopsOnlyOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration – should have no effect

        manager.reset();

        assertEquals("stop() should be called exactly once despite duplicate registration",
                1, component.getStopCount());
    }

    /**
     * Verify that the manager can be reused after a reset: new components
     * can be registered and will be stopped appropriately.
     */
    @Test
    public void testManagerReusableAfterReset() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle first = new TestLifeCycle();
        first.start();
        manager.register(first);
        manager.reset();

        assertEquals(1, first.getStopCount());

        // Re‑use manager
        TestLifeCycle second = new TestLifeCycle();
        second.start();
        manager.register(second);
        manager.reset();

        assertEquals(0, first.getStopCount()); // unchanged
        assertEquals(1, second.getStopCount());
    }

    /**
     * Verify that passing {@code null} to {@code register()} does not throw
     * an exception at registration time but results in a {@link NullPointerException}
     * when {@code reset()} attempts to invoke methods on the null entry.
     * This behaviour follows from the implementation that stores the object
     * directly in a {@code HashSet}.
     */
    @Test(expected = NullPointerException.class)
    public void testRegisterNullLeadsToNPEOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null);
        manager.reset(); // should throw NPE because component is null
    }
}
