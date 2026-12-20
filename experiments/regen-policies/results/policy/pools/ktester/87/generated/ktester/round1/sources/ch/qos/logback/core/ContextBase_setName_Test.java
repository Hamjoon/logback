package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.LifeCycle;

@ExtendWith(MockitoExtension.class)
class ContextBase_setName_Test {

    private InstrumentedLifeCycleManager lifeCycleManager;

    private InstrumentedContextBase context;

    /* --------------------------------------------------------------
     *  Helper classes – mirrors the ones used in the original test suite
     * -------------------------------------------------------------- */
    private static class InstrumentedContextBase extends ContextBase {

        private final LifeCycleManager lifeCycleManager;

        InstrumentedContextBase(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return lifeCycleManager;
        }
    }

    private static class InstrumentedLifeCycleManager extends LifeCycleManager {

        private LifeCycle lastComponent;

        private boolean resetCalled;

        @Override
        public void register(LifeCycle component) {
            lastComponent = component;
            super.register(component);
        }

        @Override
        public void reset() {
            resetCalled = true;
            super.reset();
        }

        public LifeCycle getLastComponent() {
            return lastComponent;
        }

        public boolean isResetCalled() {
            return resetCalled;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh LifeCycleManager and Context for every test method
        lifeCycleManager = new InstrumentedLifeCycleManager();
        context = new InstrumentedContextBase(lifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the context is stopped to release any thread‑pools it may have created
        if (context != null) {
            context.stop();
        }
    }

    private static Stream<Arguments> provideNamesWhenCurrentIsNull() {
        return Stream.of(Arguments.of("myContext"), Arguments.of((String) null), Arguments.of(CoreConstants.DEFAULT_CONTEXT_NAME), Arguments.of(""));
    }

    private static Stream<Arguments> provideNamesForIdempotentCalls() {
        return Stream.of(Arguments.of("myContext"), Arguments.of(CoreConstants.DEFAULT_CONTEXT_NAME), Arguments.of(""));
    }

    private static Stream<Arguments> provideIllegalRenameTargets() {
        return Stream.of(Arguments.of("otherContext"), Arguments.of((String) null), Arguments.of(""), Arguments.of(CoreConstants.DEFAULT_CONTEXT_NAME));
    }

    @Test
    void renameDefault() {
        // The default name can be overwritten once
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());
        // Overwrite with a custom name – allowed because the previous name was the default
        context.setName("hello");
        assertEquals("hello", context.getName());
    }

    @Test
    void idempotentNameTest() {
        // Setting the same name twice must be a no‑op and must not throw
        context.setName("hello");
        assertEquals("hello", context.getName());
        // second call with identical value – should simply return
        context.setName("hello");
        assertEquals("hello", context.getName());
    }

    @Test
    void renameNotAllowed() {
        // Once a non‑default name has been assigned, any attempt to change it must fail
        context.setName("hello");
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.setName("different"));
        assertEquals("Context has been already given a name", thrown.getMessage());
    }

    @Test
    void contextNameProperty() {
        // No property before a name is set
        assertNull(context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
        // Setting a name must also populate the corresponding property
        String expected = "myContext";
        context.setName(expected);
        assertEquals(expected, context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
        // raw key “CONTEXT_NAME” is also supported
        assertEquals(expected, context.getProperty("CONTEXT_NAME"));
    }

    @Test
    void contextThreadpoolIsDaemonized() throws InterruptedException {
        // sanity check that the executor created by ContextBase uses daemon threads
        java.util.concurrent.ExecutorService execSvc = context.getExecutorService();
        final java.util.ArrayList<Thread> executingThreads = new java.util.ArrayList<>();
        execSvc.execute(() -> {
            synchronized (executingThreads) {
                executingThreads.add(Thread.currentThread());
                executingThreads.notifyAll();
            }
        });
        synchronized (executingThreads) {
            while (executingThreads.isEmpty()) {
                executingThreads.wait();
            }
        }
        assertTrue(executingThreads.get(0).isDaemon(), "executing thread should be a daemon thread.");
    }

    /**
     * Successful assignments when the current name is {@code null}.
     * Covers:
     *   - regular non‑null name
     *   - {@code null} name
     *   - default constant name
     *   - empty string
     */
    @ParameterizedTest(name = "setName({0}) on fresh context → name = {0}")
    @MethodSource("provideNamesWhenCurrentIsNull")
    void setNameWhenCurrentIsNull(String newName) {
        // Act
        context.setName(newName);
        // Assert – getName() returns exactly what we passed (including null)
        assertEquals(newName, context.getName());
    }

    /**
     * Idempotent calls – setting the same value twice must not change state
     * and must not throw, regardless of whether the value is the default constant,
     * a regular name or an empty string.
     */
    @ParameterizedTest(name = "idempotent setName({0})")
    @MethodSource("provideNamesForIdempotentCalls")
    void idempotentCalls(String name) {
        // First call – establishes the initial state
        context.setName(name);
        assertEquals(name, context.getName());
        // Second call with the same value – should be a no‑op
        assertDoesNotThrow(() -> context.setName(name));
        assertEquals(name, context.getName());
    }

    /**
     * Renaming is allowed when the current name equals the default constant.
     * Both a non‑null replacement and a {@code null} replacement are accepted.
     */
    @Test
    void renameFromDefaultAllowed() {
        // Arrange – set to default first
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());
        // Act – change to a new non‑null name
        context.setName("newContext");
        assertEquals("newContext", context.getName());
        // Reset to default again for the null‑case
        context = new InstrumentedContextBase(lifeCycleManager);
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        // Act – change to null
        context.setName(null);
        assertNull(context.getName());
    }

    /**
     * Attempts to rename a context that already has a non‑default, non‑null name
     * must throw {@link IllegalStateException}. The original name must stay unchanged.
     *
     * Covers:
     *   - different non‑null name
     *   - {@code null}
     *   - empty string
     *   - the default constant
     */
    @ParameterizedTest(name = "illegal rename from ''myContext'' to ''{0}''")
    @MethodSource("provideIllegalRenameTargets")
    void illegalRenameWhenAlreadyNamed(String newName) {
        // Arrange – give the context a non‑default name
        context.setName("myContext");
        assertEquals("myContext", context.getName());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.setName(newName));
        assertEquals("Context has been already given a name", ex.getMessage());
        // Verify that the original name is still present
        assertEquals("myContext", context.getName());
    }
}