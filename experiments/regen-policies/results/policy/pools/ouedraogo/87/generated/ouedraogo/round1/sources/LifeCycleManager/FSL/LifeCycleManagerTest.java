package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link LifeCycleManager}.
 *
 * The tests use a simple concrete implementation of {@link LifeCycle}
 * that records calls to {@code start()} and {@code stop()} so that the
 * behaviour of {@link LifeCycleManager#reset()} can be verified without
 * relying on any external Logback classes.
 */
public class LifeCycleManagerTest {

    /**
     * Minimal {@link LifeCycle} implementation used only for testing.
     * It tracks whether it has been started and how many times {@code stop()}
     * has been invoked.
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
            // Only stop if it was started – mimics typical component behaviour.
            if (started) {
                started = false;
                stopCallCount++;
            }
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public int getStopCallCount() {
            return stopCallCount;
        }
    }

    @Test
    public void testRegisterAndResetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();                 // component is now started
        manager.register(component);       // register it with the manager

        manager.reset();                   // should stop the component

        assertFalse("Component should no longer be started after reset", component.isStarted());
        assertEquals("stop() should have been called exactly once", 1, component.getStopCallCount());
    }

    @Test
    public void testRegisterAndResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle(); // never started

        manager.register(component);
        manager.reset();

        assertFalse("Component should remain not started", component.isStarted());
        assertEquals("stop() should not have been called for an unstarted component", 0, component.getStopCallCount());
    }

    @Test
    public void testResetClearsAllComponents() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle first = new TestLifeCycle();
        TestLifeCycle second = new TestLifeCycle();

        first.start();
        manager.register(first);
        manager.register(second); // second remains not started

        manager.reset(); // first should be stopped, second untouched

        assertFalse(first.isStarted());
        assertEquals(1, first.getStopCallCount());
        assertEquals(0, second.getStopCallCount());

        // After reset the manager should be empty – registering a new component
        // must not affect the previously reset ones.
        TestLifeCycle third = new TestLifeCycle();
        third.start();
        manager.register(third);
        manager.reset();

        // Verify that the first component is not stopped again.
        assertEquals("First component's stop() should not be called again", 1, first.getStopCallCount());
        // Verify third component was stopped exactly once.
        assertFalse(third.isStarted());
        assertEquals(1, third.getStopCallCount());
    }

    @Test
    public void testRegisterSameComponentMultipleTimes() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration – Set should ignore

        manager.reset();

        assertEquals("stop() should be invoked only once despite duplicate registration", 1, component.getStopCallCount());
        assertFalse("Component should be stopped", component.isStarted());
    }

    @Test
    public void testMultipleComponentsMixedStartedState() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle started = new TestLifeCycle();
        TestLifeCycle notStarted = new TestLifeCycle();

        started.start(); // make this component started
        // notStarted remains not started

        manager.register(started);
        manager.register(notStarted);

        manager.reset();

        assertFalse(started.isStarted());
        assertEquals(1, started.getStopCallCount());

        assertFalse(notStarted.isStarted());
        assertEquals(0, notStarted.getStopCallCount());
    }

    @Test
    public void testResetOnEmptyManagerDoesNothing() {
        LifeCycleManager manager = new LifeCycleManager();

        // No components have been registered – reset should simply return without error.
        manager.reset();

        // Nothing to assert; the test passes if no exception is thrown.
    }
}
