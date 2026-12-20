package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.spi.LifeCycle;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_setName_Test {

    private InstrumentedLifeCycleManager lifeCycleManager;

    private InstrumentedContextBase context;

    /**
     * A {@link ContextBase} that returns a custom {@link LifeCycleManager}.
     * This mirrors the approach used in the original Logback test suite.
     */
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

    /**
     * A {@link LifeCycleManager} that records the last registered component and
     * whether {@link LifeCycleManager#reset()} has been called.
     */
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

        LifeCycle getLastComponent() {
            return lastComponent;
        }

        boolean isReset() {
            return resetCalled;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        lifeCycleManager = new InstrumentedLifeCycleManager();
        context = new InstrumentedContextBase(lifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the context to release its executor services.
        // This also guarantees that no background threads survive between tests.
        if (context != null) {
            context.stop();
        }
        context = null;
        lifeCycleManager = null;
    }

    /**
     * Supplies all test cases defined in the JSON description.
     */
    private static Stream<Arguments> setNameCases() {
        return Stream.of(// 1. null -> null  (no exception, name stays null)
        Arguments.of(null, null, false, null, null, "When the context has no name (null) and setName(null) is called, the name stays null."), // 2. null -> "myContext"
        Arguments.of(null, "myContext", false, null, "myContext", "Context name is initially null; calling setName with a non‑null value should assign the new name."), // 3. DEFAULT -> "custom"
        Arguments.of(CoreConstants.DEFAULT_CONTEXT_NAME, "custom", false, null, "custom", "When the current name equals the default context name, setName is allowed to replace it."), // 4. "existing" -> "existing" (idempotent)
        Arguments.of("existing", "existing", false, null, "existing", "Idempotent naming: supplied name equals current name, method returns early."), // 5. "existing" -> "newName" (exception)
        Arguments.of("existing", "newName", true, "Context has been already given a name", "existing", "Attempting to rename a context that already has a concrete name should throw."), // 6. "existing" -> null (exception)
        Arguments.of("existing", null, true, "Context has been already given a name", "existing", "Even when the new name is null, a concrete existing name blocks renaming."), // 7. DEFAULT -> null (allowed)
        Arguments.of(CoreConstants.DEFAULT_CONTEXT_NAME, null, false, null, null, "When the current name equals the default, setting it to null is allowed."), // 8. DEFAULT -> DEFAULT (idempotent)
        Arguments.of(CoreConstants.DEFAULT_CONTEXT_NAME, CoreConstants.DEFAULT_CONTEXT_NAME, false, null, CoreConstants.DEFAULT_CONTEXT_NAME, "Idempotent case where supplied name equals current default name."), // 9. null -> DEFAULT (allowed)
        Arguments.of(null, CoreConstants.DEFAULT_CONTEXT_NAME, false, null, CoreConstants.DEFAULT_CONTEXT_NAME, "Assigning the default context name to a context that currently has no name."), // 10. null -> "" (empty string)
        Arguments.of(null, "", false, null, "", "Empty string is treated like any other name when the context name is initially null."), // 11. "existing" -> DEFAULT (exception)
        Arguments.of("existing", CoreConstants.DEFAULT_CONTEXT_NAME, true, "Context has been already given a name", "existing", "Even though the new name is the default constant, renaming is forbidden after a concrete name."), // 12. "existing" -> "existing " (trailing space, exception)
        Arguments.of("existing", "existing ", true, "Context has been already given a name", "existing", "Renaming to a different string that only differs by trailing whitespace must be rejected."));
    }

    @Test
    void renameDefault() throws Exception {
        // The default name may be replaced once.
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        context.setName("hello");
        assertEquals("hello", context.getName());
    }

    @Test
    void idempotentNameTest() throws Exception {
        // Setting the same name twice must be a no‑op.
        context.setName("hello");
        context.setName("hello");
        assertEquals("hello", context.getName());
    }

    @Test
    void renameTest() throws Exception {
        // After a name has been set, any attempt to change it must fail.
        context.setName("hello");
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> context.setName("x"));
        assertEquals("Context has been already given a name", ise.getMessage());
    }

    @Test
    void contextNameProperty() throws Exception {
        // The name is also stored as a property under the well‑known key.
        assertNull(context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
        String hello = "hello";
        context.setName(hello);
        assertEquals(hello, context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
        // Direct string key works as well (clients may not use CoreConstants).
        assertEquals(hello, context.getProperty("CONTEXT_NAME"));
    }

    @Test
    void contextThreadpoolIsDaemonized() throws Exception {
        ExecutorService execSvc = context.getExecutorService();
        final ArrayList<Thread> executingThreads = new ArrayList<>();
        execSvc.execute(() -> {
            synchronized (executingThreads) {
                executingThreads.add(Thread.currentThread());
                executingThreads.notifyAll();
            }
        });
        // Wait until the task records the thread.
        synchronized (executingThreads) {
            while (executingThreads.isEmpty()) {
                executingThreads.wait();
            }
        }
        assertTrue(executingThreads.get(0).isDaemon(), "Threads from ContextBase's executor service must be daemon threads");
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("setNameCases")
    void setNameBehaviour(String initialName, String newName, boolean expectException, String expectedMessage, String expectedFinalName, String description) throws Exception {
        // -----------------------------------------------------------------
        // Arrange: inject the desired initial name via reflection.
        // -----------------------------------------------------------------
        Field nameField = ContextBase.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(context, initialName);
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expectException) {
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> context.setName(newName), description);
            assertEquals(expectedMessage, ise.getMessage(), "Exception message must match expected");
        } else {
            // No exception expected – invoke directly.
            assertDoesNotThrow(() -> context.setName(newName), description);
        }
        // Verify the final state of the name field.
        assertEquals(expectedFinalName, context.getName(), "Final context name after setName should match expectation");
    }
}
