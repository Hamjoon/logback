package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link LifeCycleManager}.
 */
public class LifeCycleManagerTest {

    /**
     * Simple concrete implementation of {@link LifeCycle} used for testing.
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

        public int getStartCount() {
            return startCount;
        }

        public int getStopCount() {
            return stopCount;
        }
    }

    /**
     * Basic scenario – a started component is registered, reset() stops it
     * and clears the manager.
     */
    @Test
    public void testRegisterStartedComponentAndResetStopsIt() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();               // component is now started
        manager.register(component);     // register it

        manager.reset();                 // should stop the component

        assertFalse("Component should be stopped after reset", component.isStarted());
        assertEquals("stop() should be called exactly once", 1, component.getStopCount());
    }

    /**
     * Verify that reset() does NOT call stop() on a component that was never started.
     */
    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent(); // never started

        manager.register(component);
        manager.reset();

        assertEquals("stop() should never be called for an unstarted component", 0, component.getStopCount());
    }

    /**
     * Register the same component twice – because the internal collection is a Set,
     * the component should appear only once and stop() must be invoked only once.
     */
    @Test
    public void testRegisterDuplicateComponentStopsOnlyOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration

        manager.reset();

        assertEquals("stop() should be called exactly once despite duplicate registration",
                1, component.getStopCount());
    }

    /**
     * After a reset, the manager should be reusable – new components can be
     * registered and will be stopped on the next reset.
     */
    @Test
    public void testManagerReusableAfterReset() {
        LifeCycleManager manager = new LifeCycleManager();

        // first component
        TestComponent first = new TestComponent();
        first.start();
        manager.register(first);
        manager.reset();
        assertEquals(1, first.getStopCount());

        // second component after reset
        TestComponent second = new TestComponent();
        second.start();
        manager.register(second);
        manager.reset();
        assertEquals(1, second.getStopCount());
    }

    /**
     * Calling reset on an empty manager must not throw any exception.
     */
    @Test
    public void testResetOnEmptyManagerDoesNotThrow() {
        LifeCycleManager manager = new LifeCycleManager();
        // No registration performed
        manager.reset(); // should complete silently
    }

    /**
     * Edge case – registering a {@code null} component.
     * The current implementation stores the null in the Set, which leads to a
     * {@link NullPointerException} when reset() attempts to invoke methods on it.
     * This test documents the existing behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testRegisterNullComponentCausesNPEOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null); // allowed by HashSet, but unsafe for reset()
        manager.reset();        // expected to throw NPE
    }
}
