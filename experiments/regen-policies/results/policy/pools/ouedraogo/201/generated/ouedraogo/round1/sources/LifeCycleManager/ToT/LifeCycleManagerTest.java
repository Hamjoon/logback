package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Unit tests for {@link LifeCycleManager}.
 *
 * The tests are written from the perspective of three “experts”.  
 * Each expert contributed one test case per public method, discussed the
 * edge‑cases and then agreed on the final comprehensive test suite below.
 */
public class LifeCycleManagerTest {

    /** Simple concrete implementation of {@link LifeCycle} used in the tests. */
    private static class SimpleLifeCycle implements LifeCycle {
        private boolean started = false;
        private int stopInvocations = 0;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            stopInvocations++;
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public int getStopInvocations() {
            return stopInvocations;
        }
    }

    /** Helper to access the private {@code components} field via reflection. */
    @SuppressWarnings("unchecked")
    private Set<LifeCycle> getComponents(LifeCycleManager manager) throws Exception {
        Field f = LifeCycleManager.class.getDeclaredField("components");
        f.setAccessible(true);
        return (Set<LifeCycle>) f.get(manager);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for register(LifeCycle)                                         */
    /* --------------------------------------------------------------------- */

    /**
     * Expert‑1: basic registration – after calling {@code register} the internal
     * collection must contain the supplied component.
     */
    @Test
    public void registerAddsComponentToSet() throws Exception {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc = new SimpleLifeCycle();

        manager.register(lc);

        Set<LifeCycle> components = getComponents(manager);
        assertThat(components, hasItem(lc));
        assertEquals(1, components.size());
    }

    /**
     * Expert‑2: registration is idempotent because the underlying collection is a {@code Set}.
     * Registering the same instance twice must not create duplicates.
     */
    @Test
    public void registerSameComponentTwiceDoesNotCreateDuplicates() throws Exception {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc = new SimpleLifeCycle();

        manager.register(lc);
        manager.register(lc); // second registration – should be ignored

        Set<LifeCycle> components = getComponents(manager);
        assertThat(components, hasItem(lc));
        assertEquals(1, components.size());
    }

    /**
     * Expert‑3: registering {@code null} is allowed by the implementation
     * (HashSet permits null). The subsequent {@code reset} must throw a
     * {@link NullPointerException} when it tries to invoke {@code isStarted()}
     * on the null entry.
     */
    @Test(expected = NullPointerException.class)
    public void registerNullLeadsToNPEOnReset() {
        LifeCycleManager manager = new LifeCycleManager();
        manager.register(null); // legal by HashSet, but unsafe for reset
        manager.reset(); // should NPE because component is null
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for reset()                                                    */
    /* --------------------------------------------------------------------- */

    /**
     * Expert‑1: a started component must be stopped when the manager is reset.
     */
    @Test
    public void resetStopsStartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc = new SimpleLifeCycle();
        lc.start();                // component is started
        manager.register(lc);

        manager.reset();

        assertFalse("Component should no longer be started after reset", lc.isStarted());
        assertEquals("stop() should have been invoked exactly once", 1, lc.getStopInvocations());
    }

    /**
     * Expert‑2: a component that has not been started must *not* receive a stop()
     * call during reset.
     */
    @Test
    public void resetDoesNotStopUnstartedComponent() {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc = new SimpleLifeCycle(); // never started
        manager.register(lc);

        manager.reset();

        assertEquals("stop() should not have been invoked for an unstarted component",
                0, lc.getStopInvocations());
    }

    /**
     * Expert‑3: after a reset the internal collection must be cleared, i.e.
     * subsequent calls to {@code reset} must not affect previously managed
     * components.
     */
    @Test
    public void resetClearsComponentsCollection() throws Exception {
        LifeCycleManager manager = new LifeCycleManager();
        SimpleLifeCycle lc1 = new SimpleLifeCycle();
        SimpleLifeCycle lc2 = new SimpleLifeCycle();

        lc1.start();
        lc2.start();

        manager.register(lc1);
        manager.register(lc2);

        // First reset – both components should be stopped
        manager.reset();

        assertEquals(0, lc1.getStopInvocations());
        assertEquals(0, lc2.getStopInvocations());

        // Verify collection is empty via reflection
        Set<LifeCycle> componentsAfterFirstReset = getComponents(manager);
        assertTrue("Components set should be empty after reset", componentsAfterFirstReset.isEmpty());

        // Register a new component after the first reset
        SimpleLifeCycle lc3 = new SimpleLifeCycle();
        lc3.start();
        manager.register(lc3);

        manager.reset();

        assertEquals(1, lc3.getStopInvocations());
        // Ensure the old components are not stopped again
        assertEquals(1, lc1.getStopInvocations()); // stopped once in first reset
        assertEquals(1, lc2.getStopInvocations());
    }

    /**
     * Additional edge‑case: reset on an empty manager must be a no‑op and must not
     * throw any exception.
     */
    @Test
    public void resetOnEmptyManagerDoesNothing() {
        LifeCycleManager manager = new LifeCycleManager();
        // No registration performed
        manager.reset(); // should complete without exception
    }
}
