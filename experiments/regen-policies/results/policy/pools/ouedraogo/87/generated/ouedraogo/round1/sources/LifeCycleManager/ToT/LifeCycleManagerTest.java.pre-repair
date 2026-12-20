package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link LifeCycleManager}.
 *
 * The suite covers:
 * <ul>
 *   <li>normal registration and reset behavior</li>
 *   <li>reset of started vs. non‑started components</li>
 *   <li>duplicate registration handling</li>
 *   <li>clearing of internal collection after reset</li>
 *   <li>behaviour when no components are registered</li>
 *   <li>propagation of unchecked exceptions thrown by a component during stop()</li>
 * </ul>
 *
 * A tiny concrete {@link LifeCycle} implementation is provided inside the test
 * class so that no external mocking framework is required (as required by the
 * task description).
 */
public class LifeCycleManagerTest {

    /** Simple {@link LifeCycle} implementation that records lifecycle calls. */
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

    /** {@link LifeCycle} that throws an unchecked exception when {@code stop()} is called. */
    private static class ExceptionLifeCycle implements LifeCycle {
        private boolean started = true;   // pretend it is started

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            throw new IllegalStateException("stop failed");
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * Verify that a component registered with the manager is present during reset
     * and that {@code stop()} is invoked exactly once when the component is started.
     */
    @Test
    public void testRegisterAndResetStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle component = new SimpleLifeCycle();
        component.start();                 // component is now started
        manager.register(component);

        manager.reset();                    // should stop the component

        assertFalse("Component should be stopped after reset", component.isStarted());
        assertEquals("stop() should have been called exactly once", 1, component.getStopCount());
    }

    /**
     * Verify that a component which is not started is *not* stopped during reset.
     */
    @Test
    public void testResetDoesNotStopNonStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle notStarted = new SimpleLifeCycle(); // never started
        manager.register(notStarted);

        manager.reset();

        assertFalse("Component should remain not started", notStarted.isStarted());
        assertEquals("stop() must not have been called", 0, notStarted.getStopCount());
    }

    /**
     * Ensure that after {@code reset()} the internal set of components is cleared.
     * Subsequent resets must not affect previously registered components.
     */
    @Test
    public void testResetClearsComponents() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle compA = new SimpleLifeCycle();
        SimpleLifeCycle compB = new SimpleLifeCycle();

        compA.start();
        manager.register(compA);
        manager.register(compB);   // compB stays not started

        manager.reset();           // first reset

        // Register a *new* component after the first reset
        SimpleLifeCycle compC = new SimpleLifeCycle();
        compC.start();
        manager.register(compC);

        manager.reset();           // second reset – should only affect compC

        assertEquals("compA should have been stopped only during first reset", 1, compA.getStopCount());
        assertEquals("compB should never have been stopped", 0, compB.getStopCount());
        assertEquals("compC should have been stopped during second reset", 1, compC.getStopCount());
    }

    /**
     * Registering the same {@link LifeCycle} instance twice must not cause duplicate
     * entries – the manager uses a {@code Set}. Consequently, {@code stop()} is invoked
     * only once during reset.
     */
    @Test
    public void testDuplicateRegistrationHandledOnce() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle duplicate = new SimpleLifeCycle();
        duplicate.start();

        manager.register(duplicate);
        manager.register(duplicate); // duplicate registration

        manager.reset();

        assertEquals("stop() must be called only once despite duplicate registration", 1, duplicate.getStopCount());
    }

    /**
     * Resetting an empty manager must be a no‑op and must not throw any exception.
     */
    @Test
    public void testResetWhenNoComponentsRegistered() {
        LifeCycleManager manager = new LifeCycleManager();

        // Should simply return without error
        manager.reset();
    }

    /**
     * If a component throws an unchecked exception while being stopped,
     * the exception should propagate out of {@code reset()} (the manager does
     * not swallow it). The test verifies that behaviour.
     */
    @Test(expected = IllegalStateException.class)
    public void testResetPropagatesExceptionFromComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        ExceptionLifeCycle faulty = new ExceptionLifeCycle();

        manager.register(faulty);
        // The following call must throw IllegalStateException from faulty.stop()
        manager.reset();
    }

    /**
     * Verify that registering a component that is already stopped does not
     * cause any side‑effects on subsequent resets.
     */
    @Test
    public void testRegisterStoppedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle stopped = new SimpleLifeCycle(); // never started, hence stopped
        manager.register(stopped);

        manager.reset(); // should be a harmless no‑op for this component

        assertEquals("stop() must not have been called on a never‑started component", 0, stopped.getStopCount());
    }

    /**
     * Ensure that the manager works correctly when a mixture of started and
     * non‑started components are present.
     */
    @Test
    public void testMixedComponentsReset() {
        LifeCycleManager manager = new LifeCycleManager();

        SimpleLifeCycle started1 = new SimpleLifeCycle();
        SimpleLifeCycle started2 = new SimpleLifeCycle();
        SimpleLifeCycle notStarted1 = new SimpleLifeCycle();
        SimpleLifeCycle notStarted2 = new SimpleLifeCycle();

        started1.start();
        started2.start();

        manager.register(started1);
        manager.register(started2);
        manager.register(notStarted1);
        manager.register(notStarted2);

        manager.reset();

        assertFalse(started1.isStarted());
        assertFalse(started2.isStarted());
        assertEquals(1, started1.getStopCount());
        assertEquals(1, started2.getStopCount());

        assertFalse(notStarted1.isStarted());
        assertFalse(notStarted2.isStarted());
        assertEquals(0, notStarted1.getStopCount());
        assertEquals(0, notStarted2.getStopCount());
    }
}
