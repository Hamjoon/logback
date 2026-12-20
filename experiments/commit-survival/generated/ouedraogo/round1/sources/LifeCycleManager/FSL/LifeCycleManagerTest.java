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
 * These tests use a simple concrete implementation of {@link LifeCycle}
 * defined as a private static class inside the test suite.  No mocking
 * frameworks are used, complying with the requirement to construct real
 * objects instead of mocking or subclassing library abstractions.
 */
public class LifeCycleManagerTest {

    /**
     * Minimal {@link LifeCycle} implementation that records calls to
     * {@code start()} and {@code stop()}.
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

    @Test
    public void testRegisterAndReset_StartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();                     // component.isStarted() == true
        manager.register(component);
        manager.reset();

        assertThat("Component should have been stopped exactly once",
                component.getStopCount(), Matchers.is(1));
        assertFalse("Component must be reported as not started after reset",
                component.isStarted());
    }

    @Test
    public void testRegisterAndReset_UnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent(); // never started

        manager.register(component);
        manager.reset();

        assertThat("Component that was never started must not be stopped",
                component.getStopCount(), Matchers.is(0));
        assertFalse("Component must still be reported as not started",
                component.isStarted());
    }

    @Test
    public void testResetMultipleComponents_MixedState() {
        LifeCycleManager manager = new LifeCycleManager();

        TestComponent started1 = new TestComponent();
        TestComponent started2 = new TestComponent();
        TestComponent notStarted = new TestComponent();

        started1.start();
        started2.start();
        // notStarted remains false

        manager.register(started1);
        manager.register(started2);
        manager.register(notStarted);

        manager.reset();

        assertThat(started1.getStopCount(), Matchers.is(1));
        assertThat(started2.getStopCount(), Matchers.is(1));
        assertThat(notStarted.getStopCount(), Matchers.is(0));

        assertFalse(started1.isStarted());
        assertFalse(started2.isStarted());
        assertFalse(notStarted.isStarted());
    }

    @Test
    public void testResetClearsComponents_AllowsReRegistration() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        // First registration & reset
        component.start();
        manager.register(component);
        manager.reset();

        assertThat(component.getStopCount(), Matchers.is(1));

        // Second registration after manager has been cleared
        component.start();
        manager.register(component);
        manager.reset();

        assertThat("Stop should be called a second time after re‑registration",
                component.getStopCount(), Matchers.is(2));
    }

    @Test
    public void testRegisterDuplicateComponent_StopsOnlyOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        TestComponent component = new TestComponent();

        component.start();
        manager.register(component);
        manager.register(component); // duplicate registration – Set should ignore

        manager.reset();

        assertThat("Duplicate registration must not cause duplicate stops",
                component.getStopCount(), Matchers.is(1));
    }

    @Test
    public void testResetWhenNoComponentsDoesNotThrow() {
        LifeCycleManager manager = new LifeCycleManager();

        // Should be a no‑op and must not raise any exception
        manager.reset();
    }
}
