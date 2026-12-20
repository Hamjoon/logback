package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link LifeCycleManager}.
 *
 * The tests use a simple concrete implementation of {@link LifeCycle}
 * (an inner class) to verify that {@code LifeCycleManager} correctly
 * stops started components and removes them after a reset.
 */
public class LifeCycleManagerTest {

    /**
     * Minimal concrete {@link LifeCycle} implementation that records
     * calls to {@code start()} and {@code stop()} and reports its
     * started state.
     */
    private static class TestComponent implements LifeCycle {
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

        int getStartCount() {
            return startCount;
        }

        int getStopCount() {
            return stopCount;
        }
    }

    /**
     * Verify that a component which is started before registration
     * is stopped exactly once when the manager is reset.
     */
    @Test
    public void testResetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();               // component is now started
        assertTrue(component.isStarted());

        manager.register(component);
        manager.reset();

        assertFalse(component.isStarted());
        assertEquals(1, component.getStopCount());
    }

    /**
     * Verify that a component which has never been started is *not*
     * stopped during a reset.
     */
    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        assertFalse(component.isStarted()); // never started

        manager.register(component);
        manager.reset();

        assertEquals(0, component.getStopCount());
        assertFalse(component.isStarted());
    }

    /**
     * Register a mixture of started and non‑started components and ensure
     * that only the started ones are stopped.
     */
    @Test
    public void testResetMixedComponents() {
        LifeCycleManager manager = new LifeCycleManager();

        TestComponent started1 = new TestComponent();
        TestComponent started2 = new TestComponent();
        TestComponent notStarted = new TestComponent();

        started1.start();
        started2.start();
        // notStarted remains stopped

        manager.register(started1);
        manager.register(notStarted);
        manager.register(started2);

        manager.reset();

        assertEquals(1, started1.getStopCount());
        assertEquals(1, started2.getStopCount());
        assertEquals(0, notStarted.getStopCount());

        assertFalse(started1.isStarted());
        assertFalse(started2.isStarted());
        assertFalse(notStarted.isStarted());
    }

    /**
     * After a reset the manager must have cleared its internal collection.
     * A subsequent reset without re‑registration must not invoke {@code stop()}
     * again.
     */
    @Test
    public void testComponentsAreRemovedAfterReset() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();
        manager.register(component);
        manager.reset();

        // First reset stopped the component exactly once
        assertEquals(1, component.getStopCount());

        // Second reset – no components registered – should not affect the count
        manager.reset();
        assertEquals(1, component.getStopCount());
    }

    /**
     * Registering {@code null} is allowed by {@link java.util.HashSet},
     * but a subsequent reset will NPE when it attempts to call methods on the
     * null entry. This behaviour is verified here.
     */
    @Test(expected = NullPointerException.class)
    public void testResetWithNullComponentThrowsNPE() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null); // legal for the Set, illegal for reset processing
        manager.reset();       // should throw NPE
    }

    /**
     * Register the same component multiple times – the {@code Set} semantics
     * guarantee only one entry – and ensure it is stopped only once on reset.
     */
    @Test
    public void testRegisterSameComponentMultipleTimes() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration – ignored by Set

        manager.reset();

        assertEquals(1, component.getStopCount());
    }

    /**
     * Verify that calling {@code reset()} on an empty manager is a no‑op
     * and does not throw any exception.
     */
    @Test
    public void testResetOnEmptyManagerDoesNothing() {
        LifeCycleManager manager = new LifeCycleManager();
        // No registration performed
        manager.reset(); // should complete without exception
    }
}
