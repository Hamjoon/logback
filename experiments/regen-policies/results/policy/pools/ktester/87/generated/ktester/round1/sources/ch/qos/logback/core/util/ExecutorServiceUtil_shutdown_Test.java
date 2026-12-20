package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ExecutorService;
import static org.mockito.Mockito.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_shutdown_Test {

    @Mock
    private ExecutorService mockExecutorService;

    @Mock
    private ExecutorService mockExecutorServiceThrowing;

    @Mock
    private ExecutorService mockExecutorServiceThrowingError;

    @AfterEach
    void teardownAfterEach() {
        // Verify that there are no unexpected interactions after each test.
        // This keeps the tests strict and clear.
        verifyNoMoreInteractions(mockExecutorService, mockExecutorServiceThrowing, mockExecutorServiceThrowingError);
    }

    @Test
    void shutdown_NullExecutor_DoesNotThrow() {
        // GIVEN
        ExecutorService nullExecutor = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> ExecutorServiceUtil.shutdown(nullExecutor));
    }

    @Test
    void shutdown_NonNullExecutor_InvokesShutdownNow() {
        // GIVEN
        // mockExecutorService is already injected by MockitoExtension
        // WHEN
        ExecutorServiceUtil.shutdown(mockExecutorService);
        // THEN
        verify(mockExecutorService, times(1)).shutdownNow();
    }

    @Test
    void shutdown_ExecutorThrowsRuntimeException_Propagates() {
        // GIVEN: mock that throws a RuntimeException when shutdownNow() is called
        RuntimeException expected = new RuntimeException("shutdown failure");
        doThrow(expected).when(mockExecutorServiceThrowing).shutdownNow();
        // WHEN / THEN: the exception should propagate unchanged
        RuntimeException actual = assertThrows(RuntimeException.class, () -> ExecutorServiceUtil.shutdown(mockExecutorServiceThrowing));
        assertSame(expected, actual);
    }

    @Test
    void shutdown_ExecutorThrowsError_Propagates() {
        // GIVEN: mock that throws an Error when shutdownNow() is called
        Error expected = new AssertionError("serious error");
        doThrow(expected).when(mockExecutorServiceThrowingError).shutdownNow();
        // WHEN / THEN: the error should propagate unchanged
        Error actual = assertThrows(Error.class, () -> ExecutorServiceUtil.shutdown(mockExecutorServiceThrowingError));
        assertSame(expected, actual);
    }

    @Test
    void shutdown_RealThreadPoolExecutor_ShutsDown() {
        // GIVEN: a real ThreadPoolExecutor (created via Executors)
        ThreadPoolExecutor realExecutor = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);
        try {
            assertFalse(realExecutor.isShutdown(), "Executor should be active before shutdown");
            // WHEN
            ExecutorServiceUtil.shutdown(realExecutor);
            // THEN
            assertTrue(realExecutor.isShutdown(), "Executor must be shut down after shutdownNow()");
        } finally {
            // Ensure the executor is terminated to avoid thread leakage in case of test failure
            realExecutor.shutdownNow();
        }
    }

    @Test
    void shutdown_TwiceOnSameMock_InvokesShutdownNowTwice() {
        // GIVEN – mockExecutorService is a fresh mock (no prior interactions)
        // WHEN – call the utility method twice
        ExecutorServiceUtil.shutdown(mockExecutorService);
        ExecutorServiceUtil.shutdown(mockExecutorService);
        // THEN – verify that shutdownNow() was called exactly twice
        verify(mockExecutorService, times(2)).shutdownNow();
    }
}
