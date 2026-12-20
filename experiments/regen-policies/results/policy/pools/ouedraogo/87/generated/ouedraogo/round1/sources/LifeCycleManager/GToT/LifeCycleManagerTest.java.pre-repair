package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LifeCycleManager}.
 *
 * <p>The suite verifies the two public methods {@code register(LifeCycle)} and
 * {@code reset()}.  It covers normal usage, idempotency, clearing behaviour,
 * and edge‑case/error handling such as registering {@code null}.</p>
 *
 * <p>Only concrete classes that are defined in this test file are used – no
 * mocking frameworks are employed, complying with the requirement to avoid
 * mocking or subclassing library abstractions.</p>
 */
public class LifeCycleManagerTest {

    /**
     * Simple concrete implementation of {@link LifeCycle} that records calls
     * to {@code start()} and {@code stop()} and reports its started state.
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

        /** Returns how many times {@code start()} has been invoked. */
        int getStartCount() {
            return startCount;
        }

        /** Returns how many times {@code stop()} has been invoked. */
        int getStopCount() {
            return stopCount;
        }
    }

    /**
     * BASIC TEST – register a started component and verify that {@code reset()}
     * stops it and removes it from the manager.
     */
    @Test
    public void testRegisterStartedComponentAndResetStopsIt() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle lc = new TestLifeCycle();
        lc.start();                     // component is started before registration
        assertTrue(lc.isStarted());

        manager.register(lc);
        manager.reset();

        // After reset the component must have been stopped exactly once
        assertEquals(1, lc.getStopCount());
        assertFalse(lc.isStarted());

        // Reset again – component should not be stopped a second time
        manager.reset();
        assertEquals(1, lc.getStopCount());
    }

    /**
     * BASIC TEST – register a component that has never been started.
     * {@code reset()} must not call {@code stop()} on it.
     */
    @Test
    public void testResetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle lc = new TestLifeCycle(); // never started

        manager.register(lc);
        manager.reset();

        assertEquals(0, lc.getStopCount());
        assertFalse(lc.isStarted());
    }

    /**
     * EDGE CASE – registering the same instance twice should have no duplicate
     * effect because the internal collection is a {@code Set}.
     */
    @Test
    public void testRegisterSameComponentMultipleTimesIsIdempotent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestLifeCycle lc = new TestLifeCycle();
        lc.start();

        // Register twice
        manager.register(lc);
        manager.register(lc);

        manager.reset();

        // The component must be stopped exactly once
        assertEquals(1, lc.getStopCount());
    }

    /**
     * EDGE CASE – after a reset the manager must be reusable; newly registered
     * components should be handled independently of previously managed ones.
     */
    @Test
    public void testManagerCanBeReusedAfterReset() {
        LifeCycleManager manager = new LifeCycleManager();

        TestLifeCycle first = new TestLifeCycle();
        first.start();
        manager.register(first);
        manager.reset();

        // first component has been stopped
        assertEquals(1, first.getStopCount());

        // Register a new component after the reset
        TestLifeCycle second = new TestLifeCycle();
        second.start();
        manager.register(second);
        manager.reset();

        // second component must be stopped, first must not be touched again
        assertEquals(1, second.getStopCount());
        assertEquals(1, first.getStopCount());
    }

    /**
     * NEGATIVE TEST – registering {@code null} is allowed by the current
     * implementation (HashSet permits null), but {@code reset()} will throw a
     * {@link NullPointerException} when it tries to invoke {@code isStarted()}
     * on the null entry.  This behaviour is exercised explicitly.
     */
    @Test(expected = NullPointerException.class)
    public void testResetThrowsWhenNullComponentRegistered() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null); // legal at registration time
        manager.reset();        // NPE expected during iteration
    }

    /**
     * Additional sanity test – verify that {@code reset()} on an empty manager
     * completes without error and does not affect any component.
     */
    @Test
    public void testResetOnEmptyManagerDoesNothing() {
        LifeCycleManager manager = new LifeCycleManager();
        // No components registered; just call reset – should not throw
        manager.reset();
    }
}
