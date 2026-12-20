package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link LifeCycleManager}.
 * <p>
 * The tests use a simple concrete implementation of {@link LifeCycle}
 * to verify that {@code register()} stores components and that {@code reset()}
 * stops only the started components and clears the internal collection.
 */
public class LifeCycleManagerTest {

    /**
     * Minimal {@link LifeCycle} implementation used for testing.
     */
    private static class TestComponent implements LifeCycle {
        private boolean started = false;
        private int stopCallCount = 0;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            if (started) {
                stopCallCount++;
                started = false;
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
        TestComponent component = new TestComponent();

        // start and register the component
        component.start();
        assertTrue("Component should be started before registration", component.isStarted());
        manager.register(component);

        // reset should stop the component
        manager.reset();
        assertFalse("Component should be stopped after manager.reset()", component.isStarted());
        assertEquals("stop() should have been called exactly once", 1, component.getStopCallCount());
    }

    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent(); // never started

        manager.register(component);
        manager.reset();

        assertFalse("Component should remain not started", component.isStarted());
        assertEquals("stop() must not be called for an unstarted component", 0, component.getStopCallCount());
    }

    @Test
    public void testResetClearsComponentsSoSubsequentResetDoesNotAffectOldComponents() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent first = new TestComponent();
        first.start();
        manager.register(first);

        manager.reset();

        // After reset the manager should have cleared its collection.
        // Register a new component and reset again.
        TestComponent second = new TestComponent();
        second.start();
        manager.register(second);
        manager.reset();

        // The first component must not be stopped a second time.
        assertEquals("First component should have been stopped only once", 1, first.getStopCallCount());
        // The second component should have been stopped exactly once.
        assertEquals("Second component should have been stopped once", 1, second.getStopCallCount());
    }

    @Test
    public void testRegisterDuplicateComponentStopsOnlyOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();
        component.start();

        // Register the same instance twice; the internal Set should keep only one entry.
        manager.register(component);
        manager.register(component);

        manager.reset();

        assertEquals("Component should be stopped only once despite duplicate registration",
                1, component.getStopCallCount());
    }

    @Test
    public void testMultipleComponentsMixedStartedState() {
        LifeCycleManager manager = new LifeCycleManager();

        TestComponent startedComponent = new TestComponent();
        startedComponent.start();

        TestComponent notStartedComponent = new TestComponent(); // remains not started

        manager.register(startedComponent);
        manager.register(notStartedComponent);

        manager.reset();

        assertFalse("Started component should be stopped", startedComponent.isStarted());
        assertEquals("Started component should have stop() called once", 1, startedComponent.getStopCallCount());

        assertFalse("Not‑started component should remain not started", notStartedComponent.isStarted());
        assertEquals("Not‑started component should not have stop() called", 0, notStartedComponent.getStopCallCount());
    }

    @Test
    public void testResetIsIdempotent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();
        component.start();
        manager.register(component);

        manager.reset();
        // Second reset should not throw and should not call stop again.
        manager.reset();

        assertEquals("stop() should have been called exactly once after two resets", 1, component.getStopCallCount());
    }
}
