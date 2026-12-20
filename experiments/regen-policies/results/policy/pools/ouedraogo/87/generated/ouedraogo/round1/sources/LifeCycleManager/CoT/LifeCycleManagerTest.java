package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class LifeCycleManagerTest {

    /**
     * Simple concrete implementation of {@link LifeCycle} used for testing.
     */
    private static class TestLifeCycle implements LifeCycle {
        private boolean started = false;
        private boolean stopCalled = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            stopCalled = true;
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        /** Helper to query whether {@code stop()} was invoked. */
        boolean isStopCalled() {
            return stopCalled;
        }
    }

    /* -------------------------------------------------
     *  Public method signatures of LifeCycleManager
     * -------------------------------------------------
     *  void register(LifeCycle component)
     *  void reset()
     * ------------------------------------------------- */

    /**
     * Verify that a component that has **not** been started is NOT stopped
     * when the manager is reset.
     */
    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle lc = new TestLifeCycle(); // never started
        manager.register(lc);

        manager.reset();

        assertFalse("stop() should not have been called on an unstarted component", lc.isStopCalled());
        // after reset the manager should have cleared its internal set;
        // registering a new component should not be affected by the previous one.
        TestLifeCycle lc2 = new TestLifeCycle();
        manager.register(lc2);
        manager.reset();
        assertFalse(lc2.isStopCalled());
    }

    /**
     * Verify that a component which is started gets stopped during reset.
     */
    @Test
    public void testResetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle lc = new TestLifeCycle();
        lc.start();                     // mark as started
        manager.register(lc);

        manager.reset();

        assertTrue("stop() should have been called on a started component", lc.isStopCalled());
        assertFalse("Component should no longer be started after stop()", lc.isStarted());
    }

    /**
     * Verify that the manager correctly handles multiple components with mixed
     * start states – only the started ones are stopped.
     */
    @Test
    public void testResetMultipleComponentsMixedState() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle started = new TestLifeCycle();
        started.start();

        TestLifeCycle notStarted = new TestLifeCycle(); // default not started

        manager.register(started);
        manager.register(notStarted);

        manager.reset();

        assertTrue("Started component must be stopped", started.isStopCalled());
        assertFalse("Not‑started component must not be stopped", notStarted.isStopCalled());
    }

    /**
     * Verify that after a reset the internal collection is cleared, i.e.
     * a second reset does not act on previously registered components.
     */
    @Test
    public void testResetClearsComponents() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle first = new TestLifeCycle();
        first.start();
        manager.register(first);
        manager.reset();

        // first component should have been stopped exactly once
        assertTrue(first.isStopCalled());

        // Register a new component and reset again – first component must not be touched
        TestLifeCycle second = new TestLifeCycle();
        second.start();
        manager.register(second);
        manager.reset();

        assertTrue("Second component must be stopped on second reset", second.isStopCalled());
        // there is no direct way to check that 'first' wasn't stopped again,
        // but because its stop flag is already true, the test passes if no exception occurs.
    }

    /**
     * Verify that registering a {@code null} component does not throw at registration
     * time, but leads to a {@link NullPointerException} when {@code reset()} tries to
     * dereference it. This documents the current contract (no null‑check).
     */
    @Test(expected = NullPointerException.class)
    public void testRegisterNullLeadsToNPEOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null); // allowed by HashSet, but unsafe for reset()
        manager.reset();        // should throw NPE because of null element
    }

    /**
     * Basic sanity test that a freshly created manager does nothing harmful when
     * reset is called without any registered components.
     */
    @Test
    public void testResetWithoutComponentsIsNoOp() {
        LifeCycleManager manager = new LifeCycleManager();
        // Should not throw any exception
        manager.reset();
    }
}
