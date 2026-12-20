package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_shutdown_Test {

    @Mock
    private ExecutorService // injected by Mockito
    mockExecutor;

    // for manual close in @AfterEach
    private AutoCloseable mocks;

    /**
     * Simple {@link ThreadPoolExecutor} subclass that records whether
     * {@code shutdownNow()} has been invoked.
     */
    private static class RecordingThreadPoolExecutor extends ThreadPoolExecutor {

        private boolean shutdownNowCalled = false;

        RecordingThreadPoolExecutor() {
            super(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdownNowCalled = true;
            return super.shutdownNow();
        }

        boolean isShutdownNowCalled() {
            return shutdownNowCalled;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Ensure the mock is in a clean state before each test.
        reset(mockExecutor);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session opened in @BeforeEach.
        mocks.close();
    }

    private static Stream<Arguments> shutdownNowReturnLists() {
        List<Runnable> empty = Collections.emptyList();
        List<Runnable> nonEmpty = Arrays.asList((Runnable) () -> System.out.println("task1"), (Runnable) () -> System.out.println("task2"));
        return Stream.of(Arguments.of(empty), Arguments.of(nonEmpty));
    }

    @Test
    void shutdown_callsShutdownNow_whenExecutorIsNotNull() {
        // GIVEN
        // (mockExecutor is already created by @Mock)
        // WHEN
        ExecutorServiceUtil.shutdown(mockExecutor);
        // THEN
        verify(mockExecutor, times(1)).shutdownNow();
        verifyNoMoreInteractions(mockExecutor);
    }

    @Test
    void shutdown_doesNothing_whenExecutorIsNull() {
        // GIVEN
        ExecutorService nullExecutor = null;
        // WHEN / THEN
        // The method should simply return without throwing any exception.
        Assertions.assertDoesNotThrow(() -> ExecutorServiceUtil.shutdown(nullExecutor));
        // No interaction verification needed because the argument is null.
    }

    @ParameterizedTest(name = "shutdownNow returns list of size {0}")
    @MethodSource("shutdownNowReturnLists")
    void shutdown_ignoresShutdownNowReturnValue(List<Runnable> returnedList) {
        // GIVEN
        ExecutorService executor = mock(ExecutorService.class);
        when(executor.shutdownNow()).thenReturn(returnedList);
        // WHEN
        ExecutorServiceUtil.shutdown(executor);
        // THEN
        verify(executor, times(1)).shutdownNow();
        verifyNoMoreInteractions(executor);
    }

    @Test
    void shutdown_propagatesRuntimeException_fromShutdownNow() {
        // GIVEN
        ExecutorService executor = mock(ExecutorService.class);
        RuntimeException ex = new RuntimeException("boom");
        when(executor.shutdownNow()).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ExecutorServiceUtil.shutdown(executor));
        assertSame(ex, thrown, "The original RuntimeException must be re‑thrown");
    }

    @Test
    void shutdown_propagatesError_fromShutdownNow() {
        // GIVEN
        ExecutorService executor = mock(ExecutorService.class);
        Error err = new AssertionError("assertion failure");
        when(executor.shutdownNow()).thenThrow(err);
        // WHEN / THEN
        Error thrown = assertThrows(Error.class, () -> ExecutorServiceUtil.shutdown(executor));
        assertSame(err, thrown, "The original Error must be re‑thrown");
    }

    @Test
    void shutdown_propagatesSecurityException_fromShutdownNow() {
        // GIVEN
        ExecutorService executor = mock(ExecutorService.class);
        SecurityException secEx = new SecurityException("no permission");
        when(executor.shutdownNow()).thenThrow(secEx);
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> ExecutorServiceUtil.shutdown(executor));
        assertSame(secEx, thrown, "The original SecurityException must be re‑thrown");
    }

    @Test
    void shutdown_callsShutdownNow_onCustomThreadPoolExecutor() {
        // GIVEN
        RecordingThreadPoolExecutor executor = new RecordingThreadPoolExecutor();
        // WHEN
        ExecutorServiceUtil.shutdown(executor);
        // THEN
        assertTrue(executor.isShutdownNowCalled(), "Custom ThreadPoolExecutor must have its shutdownNow() invoked exactly once");
        // Cleanup – ensure the background thread is terminated.
        executor.shutdownNow();
    }

    @Test
    void shutdown_callsShutdownNow_evenIfExecutorAlreadyShutdown() {
        // GIVEN – a real ThreadPoolExecutor that we spy on
        ThreadPoolExecutor real = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        ThreadPoolExecutor spy = spy(real);
        // First explicit shutdown to put the executor into a terminated state.
        spy.shutdownNow();
        // clear previous interactions
        reset(spy);
        // WHEN
        ExecutorServiceUtil.shutdown(spy);
        // THEN
        verify(spy, times(1)).shutdownNow();
        // No exception should be thrown even though the executor was already terminated.
        // Cleanup
        spy.shutdownNow();
    }
}
