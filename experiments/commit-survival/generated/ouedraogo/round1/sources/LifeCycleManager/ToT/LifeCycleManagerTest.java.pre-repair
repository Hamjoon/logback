package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LifeCycleManagerTest {

    /**
     * Simple concrete implementation of {@link LifeCycle} used for testing.
     * It records calls to {@code start()} and {@code stop()} so that assertions
     * can be made about the behaviour of {@link LifeCycleManager}.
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
            // simulate a realistic stop implementation
            if (started) {
                started = false;
            }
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
     * Verify that a component which is started before registration is stopped
     * exactly once when {@link LifeCycleManager#reset()} is invoked.
     */
    @Test
    public void testRegisterStartedComponentIsStoppedOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();               // component is now started
        manager.register(component);     // register the started component

        manager.reset();                 // should stop the component

        assertThat("Component should have been stopped exactly once",
                component.getStopCallCount(), is(1));
        assertThat("Component should no longer be started after reset",
                component.isStarted(), is(false));
    }

    /**
     * Verify that a component which has **not** been started is **not** stopped
     * during reset. The {@code stop()} method must not be invoked.
     */
    @Test
    public void testRegisterUnstartedComponentIsNotStoppedOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle(); // never started

        manager.register(component);
        manager.reset();

        assertThat("Stop must not have been called for an unstarted component",
                component.getStopCallCount(), is(0));
        assertThat("Component should still be not started",
                component.isStarted(), is(false));
    }

    /**
     * Register the same component twice. Because the internal collection is a
     * {@code HashSet}, the component should be stored only once and therefore
     * stopped only once on reset.
     */
    @Test
    public void testRegisterSameComponentMultipleTimes() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration – should have no effect

        manager.reset();

        assertThat("Component should be stopped only once despite duplicate registration",
                component.getStopCallCount(), is(1));
        assertThat("Component should no longer be started after reset",
                component.isStarted(), is(false));
    }

    /**
     * Calling {@code reset()} on a freshly created manager (i.e. with no
     * registered components) must not throw any exception.
     */
    @Test
    public void testResetWhenNoComponentsRegistered() {
        LifeCycleManager manager = new LifeCycleManager();

        // No components are registered – this should be a no‑op and must not fail
        manager.reset();

        // If we reach this point, the test passes.
    }

    /**
     * After a reset, the manager must be reusable: new components can be
     * registered and will be handled correctly on the subsequent reset.
     */
    @Test
    public void testManagerReusableAfterReset() {
        LifeCycleManager manager = new LifeCycleManager();

        // First component
        TestLifeCycle first = new TestLifeCycle();
        first.start();
        manager.register(first);
        manager.reset(); // should stop first

        // Second component
        TestLifeCycle second = new TestLifeCycle();
        second.start();
        manager.register(second);
        manager.reset(); // should stop second

        assertThat("First component should have been stopped exactly once",
                first.getStopCallCount(), is(1));
        assertThat("Second component should have been stopped exactly once",
                second.getStopCallCount(), is(1));
    }

    /**
     * Resetting twice in a row without registering new components must be safe
     * and must not attempt to stop already cleared components.
     */
    @Test
    public void testMultipleConsecutiveResets() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.reset(); // first reset – stops component

        // second reset – nothing to stop, should be a no‑op
        manager.reset();

        assertThat("Component stop should have been called exactly once",
                component.getStopCallCount(), is(1));
    }
}
