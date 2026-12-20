package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link LifeCycleManager}.
 *
 * The tests use a simple concrete implementation of {@link LifeCycle}
 * (named {@code SimpleLifeCycle}) instead of mocks, as required by the
 * specification.
 */
public class LifeCycleManagerTest {

    /**
     * Minimal {@link LifeCycle} implementation that records calls to
     * {@code start()} and {@code stop()} and allows us to query its state.
     */
    private static class SimpleLifeCycle implements LifeCycle {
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
            // In a real component stop would also change the started flag.
            started = false;
            stopCount++;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        /** Returns how many times {@code start()} was invoked. */
        int getStartCount() {
            return startCount;
        }

        /** Returns how many times {@code stop()} was invoked. */
        int getStopCount() {
            return stopCount;
        }
    }

    @Test
    public void testResetStopsOnlyStartedComponents() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle notStarted = new SimpleLifeCycle();
        SimpleLifeCycle started = new SimpleLifeCycle();
        started.start(); // make it started before registration

        manager.register(notStarted);
        manager.register(started);

        manager.reset();

        // Only the started component should have been stopped.
        assertEquals("notStarted should not have been stopped", 0, notStarted.getStopCount());
        assertEquals("started should have been stopped exactly once", 1, started.getStopCount());

        // After stop the component must report not started.
        assertFalse("started component should report not started after reset", started.isStarted());
    }

    @Test
    public void testResetClearsComponentsSoSubsequentResetDoesNotRepeatStops() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle comp = new SimpleLifeCycle();
        comp.start(); // make it started
        manager.register(comp);

        // First reset – should stop the component.
        manager.reset();
        assertEquals(1, comp.getStopCount());

        // Second reset – nothing should happen because the manager is empty.
        manager.reset();
        assertEquals("stop should not be called a second time", 1, comp.getStopCount());
    }

    @Test
    public void testRegisterDuplicateComponentIsHandledBySet() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle comp = new SimpleLifeCycle();
        comp.start(); // make it started

        // Register the same instance twice.
        manager.register(comp);
        manager.register(comp);

        manager.reset();

        // The component should be stopped only once despite being added twice.
        assertEquals("Component should be stopped exactly once", 1, comp.getStopCount());
    }

    @Test
    public void testMultipleResetsWithDifferentComponents() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle first = new SimpleLifeCycle();
        SimpleLifeCycle second = new SimpleLifeCycle();

        // First component is started, second is not.
        first.start();

        // Register first and reset – it should be stopped.
        manager.register(first);
        manager.reset();
        assertEquals(1, first.getStopCount());
        assertFalse(first.isStarted());

        // Register second (still not started) and reset – no stop should occur.
        manager.register(second);
        manager.reset();
        assertEquals(0, second.getStopCount());
    }

    @Test
    public void testRegisterDoesNotAutomaticallyStartComponent() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle comp = new SimpleLifeCycle(); // never started
        manager.register(comp);
        manager.reset();

        // Since the component was never started, stop must not have been called.
        assertEquals(0, comp.getStopCount());
        assertFalse(comp.isStarted());
    }
}
