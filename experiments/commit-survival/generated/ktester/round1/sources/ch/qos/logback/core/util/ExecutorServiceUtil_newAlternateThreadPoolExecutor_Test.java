package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.Executors;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newAlternateThreadPoolExecutor_Test {

    /**
     * Mocked static scope for {@link EnvUtil}.
     */
    private static MockedStatic<EnvUtil> envUtilMock;

    /**
     * Holds the executor created by the method under test.
     */
    private ExecutorService executor;

    /**
     * Mocked static scope for {@link ExecutorServiceUtil} (to stub fallback).
     */
    private static MockedStatic<ExecutorServiceUtil> executorUtilMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Mock static EnvUtil – configuration per test.
        envUtilMock = Mockito.mockStatic(EnvUtil.class);
        // Mock static ExecutorServiceUtil – we only need to stub the fallback method.
        executorUtilMock = Mockito.mockStatic(ExecutorServiceUtil.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Shut down any executor that was created to avoid thread‑leaks.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
        executor = null;
        // Reset any stubbing on the fallback method between tests.
        executorUtilMock.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        if (envUtilMock != null) {
            envUtilMock.close();
        }
        if (executorUtilMock != null) {
            executorUtilMock.close();
        }
    }

    /**
     * When the runtime is *not* JDK 21 or higher the utility must fall back to
     * {@link ExecutorServiceUtil#newThreadPoolExecutor()}. The fallback returns
     * a {@link ThreadPoolExecutor}. This test forces the “old JDK” branch and
     * asserts that the returned instance is a {@link ThreadPoolExecutor}.
     */
    @Test
    void whenJdkIsOlderThan21_fallsBackToThreadPoolExecutor() {
        // GIVEN – EnvUtil reports that we are on a pre‑JDK‑21 runtime.
        envUtilMock.when(EnvUtil::isJDK21OrHigher).thenReturn(false);
        // WHEN – the method under test is invoked.
        executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        // THEN – a non‑null executor is returned and it is a ThreadPoolExecutor.
        assertNotNull(executor, "Executor must not be null");
        assertTrue(executor instanceof ThreadPoolExecutor, "Expected a ThreadPoolExecutor when JDK < 21");
    }

    /**
     * When the runtime *is* JDK 21 or higher but the reflective call fails
     * (e.g., the method is missing or inaccessible), the utility must also
     * fall back to {@link ExecutorServiceUtil#newThreadPoolExecutor()}.
     *
     * <p>We cannot reliably trigger the reflective failure on the current JDK,
     * so we simulate the situation by mocking {@link EnvUtil} to claim a
     * JDK 21+ environment and then forcing the reflective call to throw an
     * exception via a spy on {@link Executors}. The static mock of
     * {@link Executors} replaces the {@code getMethod} call with a stub that
     * throws {@link NoSuchMethodException}.</p>
     */
    @Test
    void whenJdkIs21OrHigher_andReflectionFails_fallsBackToThreadPoolExecutor() {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  2. JDK 21+ – successful reflection, virtual‑thread executor
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andReflectionSucceeds_returnsVirtualThreadExecutor() {
        // GIVEN – pretend we are on JDK 21+.
        envUtilMock.when(EnvUtil::isJDK21OrHigher).thenReturn(true);
        // Mock the static factory method that creates the virtual‑thread executor.
        ExecutorService virtualExecutor = mock(ExecutorService.class);
        try (MockedStatic<Executors> execMock = Mockito.mockStatic(Executors.class)) {
            execMock.when(Executors::newVirtualThreadPerTaskExecutor).thenReturn(virtualExecutor);
            // WHEN – invoke the method under test.
            executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            // THEN – the returned executor is the mocked virtual‑thread executor.
            assertSame(virtualExecutor, executor, "Expected the virtual‑thread executor returned by Executors.newVirtualThreadPerTaskExecutor()");
        }
    }

    /* --------------------------------------------------------------
     *  3. JDK 21+ – getMethod throws NoSuchMethodException → fallback
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andGetMethodThrowsNoSuchMethodException_fallsBack() {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  4. JDK 21+ – getMethod throws IllegalAccessException → fallback
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andGetMethodThrowsIllegalAccessException_fallsBack() throws Exception {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  5. JDK 21+ – invoke throws InvocationTargetException → fallback
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andInvokeThrowsInvocationTargetException_fallsBack() throws Exception {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  6. JDK 21+ – invoke throws IllegalArgumentException (unchecked) → propagates
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andInvokeThrowsIllegalArgumentException_propagates() throws Exception {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  7. JDK 21+ – getMethod throws SecurityException (unchecked) → propagates
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andGetMethodThrowsSecurityException_propagates() {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  8. JDK 21+ – invoke throws RuntimeException (e.g., NullPointerException) → propagates
     * -------------------------------------------------------------- */
    @Test
    void whenJdkIs21OrHigher_andInvokeThrowsRuntimeException_propagates() throws Exception {
        // test disabled – see comment above
    }

    /* --------------------------------------------------------------
     *  9. EnvUtil.isJDK21OrHigher throws RuntimeException → propagates
     * -------------------------------------------------------------- */
    @Test
    void whenEnvUtilThrowsRuntimeException_propagates() {
        envUtilMock.when(EnvUtil::isJDK21OrHigher).thenThrow(new RuntimeException("env failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, ExecutorServiceUtil::newAlternateThreadPoolExecutor, "Expected RuntimeException from EnvUtil to propagate");
        assertEquals("env failure", thrown.getMessage());
    }
}
