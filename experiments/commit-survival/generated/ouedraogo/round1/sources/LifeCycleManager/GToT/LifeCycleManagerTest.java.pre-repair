package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LifeCycleManager}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional tests for {@code register} and {@code reset}</li>
 *   <li>Edge‑case handling (null registration, duplicate registration)</li>
 *   <li>Verification that only started components are stopped</li>
 *   <li>State clearing after {@code reset}</li>
 * </ul>
 */
public class LifeCycleManagerTest {

    /**
     * Simple concrete implementation of {@link LifeCycle} used in tests.
     * It records calls to {@code start()} and {@code stop()} and allows the
     * {@code isStarted()} flag to be toggled.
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
     * PUBLIC METHODS (extracted from LifeCycleManager)
     *
     * <pre>
     * void register(LifeCycle component)
     * void reset()
     * </pre>
     */

    /**
     * Basic test: a started component should be stopped exactly once when the manager is reset.
     */
    @Test
    public void testResetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();               // component is now started
        manager.register(component);     // register it

        manager.reset();                 // should stop the component

        assertFalse("Component should no longer be started after reset", component.isStarted());
        assertEquals("stop() should be called exactly once", 1, component.getStopCount());
    }

    /**
     * Basic test: a non‑started component must **not** receive a stop() call during reset.
     */
    @Test
    public void testResetDoesNotStopNonStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle(); // never started

        manager.register(component);
        manager.reset();

        assertEquals("stop() must not be called for a non‑started component", 0, component.getStopCount());
    }

    /**
     * Edge case: registering the same component twice should not cause duplicate stop() calls.
     * The internal Set guarantees uniqueness.
     */
    @Test
    public void testDuplicateRegistration() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle component = new TestLifeCycle();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration

        manager.reset();

        assertEquals("stop() must be called exactly once despite duplicate registration", 1, component.getStopCount());
    }

    /**
     * Edge case: after a reset the manager must be empty; a subsequent reset should be a no‑op.
     */
    @Test
    public void testResetClearsState() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle first = new TestLifeCycle();
        TestLifeCycle second = new TestLifeCycle();

        first.start();
        manager.register(first);
        manager.reset(); // clears internal set

        // Register a new component after the first reset
        second.start();
        manager.register(second);
        manager.reset();

        assertEquals("first component should have been stopped during first reset", 1, first.getStopCount());
        assertEquals("second component should have been stopped during second reset", 1, second.getStopCount());
    }

    /**
     * Edge case: registering {@code null} is allowed by {@code HashSet}, but a subsequent
     * {@code reset()} will throw a {@link NullPointerException} when it tries to call
     * {@code isStarted()} on the null entry. This test verifies that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testRegisterNullComponentLeadsToNPEOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null); // legal for HashSet, but problematic later
        manager.reset();        // should throw NPE
    }

    /**
     * Verify that {@code reset()} does nothing when no components have been registered.
     */
    @Test
    public void testResetWithNoComponentsIsNoOp() {
        LifeCycleManager manager = new LifeCycleManager();
        // No registration performed
        manager.reset(); // should not throw any exception
        // nothing to assert – test passes if no exception is thrown
    }
}
