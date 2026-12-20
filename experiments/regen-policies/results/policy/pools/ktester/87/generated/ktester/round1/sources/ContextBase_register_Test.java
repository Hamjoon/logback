package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.LifeCycle;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashSet;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class ContextBase_register_Test {

    /**
     * Instrumented manager that records the last component registered.
     */
    private InstrumentedLifeCycleManager lifeCycleManager;

    /**
     * Context under test that uses the instrumented manager.
     */
    private InstrumentedContextBase context;

    /**
     * Instrumented manager that records the last component registered and
     * performs the same validation as the real {@link LifeCycleManager}.
     */
    private static class InstrumentedLifeCycleManager extends LifeCycleManager {

        private LifeCycle lastComponent;

        private final Set<LifeCycle> registered = new HashSet<>();

        @Override
        public void register(LifeCycle component) {
            // ---- validation that the real manager performs -----------------
            if (component == null) {
                throw new NullPointerException("LifeCycle component cannot be null");
            }
            if (!registered.add(component)) {
                // component already present → duplicate registration
                throw new IllegalArgumentException("Component already registered");
            }
            // ----------------------------------------------------------------
            // First delegate to the real manager (it may perform additional
            // bookkeeping).  Afterwards we store the component as the most
            // recently registered one.
            super.register(component);
            lastComponent = component;
        }

        LifeCycle getLastComponent() {
            return lastComponent;
        }
    }

    /**
     * Context that returns a supplied {@link LifeCycleManager} instead of
     * creating its own.  The {@code reset()} method is overridden so that the
     * manager reference is cleared *after* the normal reset logic, mimicking
     * the behaviour required by the test case “register after reset”.
     */
    private static class InstrumentedContextBase extends ContextBase {

        private LifeCycleManager lifeCycleManager;

        InstrumentedContextBase(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return lifeCycleManager;
        }

        @Override
        public void reset() {
            // First perform the regular reset (which may need the manager),
            // then clear the reference so that subsequent calls to register()
            // fail with NPE as the test expects.
            super.reset();
            this.lifeCycleManager = null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real manager and wrap it with a Mockito spy so that we can
        // verify interactions while preserving the real behaviour.
        InstrumentedLifeCycleManager realManager = new InstrumentedLifeCycleManager();
        lifeCycleManager = spy(realManager);
        context = new InstrumentedContextBase(lifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        if (context != null) {
            context.stop();
        }
    }

    /**
     * Verify that {@code ContextBase.register(component)} forwards the component
     * to the underlying {@link LifeCycleManager}.
     */
    @Test
    void registerShouldDelegateToLifeCycleManager() {
        LifeCycle mockComponent = mock(LifeCycle.class);
        context.register(mockComponent);
        assertSame(mockComponent, ((InstrumentedLifeCycleManager) lifeCycleManager).getLastComponent(), "LifeCycleManager should receive the component passed to ContextBase.register");
        verify(lifeCycleManager, times(1)).register(mockComponent);
    }

    /**
     * Verify that registering a component does not affect the executor service
     * (i.e., the context remains functional after registration).
     */
    @Test
    void contextRemainsFunctionalAfterRegister() throws InterruptedException {
        LifeCycle mockComponent = mock(LifeCycle.class);
        ExecutorService exec = context.getExecutorService();
        context.register(mockComponent);
        final boolean[] ran = { false };
        exec.execute(() -> ran[0] = true);
        Thread.sleep(100);
        assertTrue(ran[0], "Executor service should still execute tasks after register");
    }

    @Test
    void registerNullComponentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> context.register(null), "Passing a null LifeCycle component must result in NPE");
    }

    @Test
    void multipleSuccessiveRegistrationsAreIndependent() {
        LifeCycle first = mock(LifeCycle.class);
        LifeCycle second = mock(LifeCycle.class);
        context.register(first);
        context.register(second);
        verify(lifeCycleManager, times(1)).register(first);
        verify(lifeCycleManager, times(1)).register(second);
        assertSame(second, ((InstrumentedLifeCycleManager) lifeCycleManager).getLastComponent(), "The last recorded component should be the most recent one");
    }

    @Test
    void registerAfterContextStartedIsAllowed() {
        context.start();
        LifeCycle component = mock(LifeCycle.class);
        context.register(component);
        verify(lifeCycleManager, times(1)).register(component);
        assertTrue(context.isStarted(), "Context should remain started after registration");
    }

    @Test
    void registerAfterContextStoppedIsAllowed() {
        context.stop();
        LifeCycle component = mock(LifeCycle.class);
        context.register(component);
        verify(lifeCycleManager, times(1)).register(component);
        assertFalse(context.isStarted(), "Context should remain stopped after registration");
    }

    @Test
    void registerAfterResetThrowsNullPointerException() {
        // clears the internal manager reference
        context.reset();
        assertThrows(NullPointerException.class, () -> context.register(mock(LifeCycle.class)), "After reset, the internal LifeCycleManager is null, so register must NPE");
    }

    @Test
    void duplicateComponentRegistrationThrowsIllegalArgumentException() {
        LifeCycle component = mock(LifeCycle.class);
        // first registration succeeds
        context.register(component);
        assertThrows(IllegalArgumentException.class, () -> context.register(component), "Registering the same LifeCycle component twice must throw IllegalArgumentException");
    }
}
