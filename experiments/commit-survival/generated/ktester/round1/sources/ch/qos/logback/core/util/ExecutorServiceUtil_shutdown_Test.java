import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_shutdown_Test {

    @Mock
    private ExecutorService mockExecutorService;

    private AutoCloseable mocks;

    class CustomExecutorService extends ThreadPoolExecutor {

        boolean shutdownInvoked = false;

        CustomExecutorService() {
            super(1, 1, 0L, TimeUnit.MILLISECONDS, new SynchronousQueue<>(), Executors.defaultThreadFactory());
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdownInvoked = true;
            return super.shutdownNow();
        }
    }

    /**
     * Simple subclass used in the first test to verify that a custom
     * implementation of {@code shutdownNow()} is honoured.
     */
//     class CustomExecutorService extends ThreadPoolExecutor {

        boolean shutdownInvoked = false;

        CustomExecutorService() {
            super(1, 1, 0L, TimeUnit.MILLISECONDS, new SynchronousQueue<>(), Executors.defaultThreadFactory());
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdownInvoked = true;
            return super.shutdownNow();
        }
    }

//     class CustomExecutorService extends ThreadPoolExecutor {

        boolean shutdownInvoked = false;

        CustomExecutorService() {
            super(1, 1, 0L, TimeUnit.MILLISECONDS, new SynchronousQueue<>(), Executors.defaultThreadFactory());
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdownInvoked = true;
            return super.shutdownNow();
        }
    }

    /**
     * Simple subclass used in the first test to verify that a custom
     * implementation of {@code shutdownNow()} is honoured.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields for each test.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that no unexpected interactions have occurred.
        // This also resets the mock state for the next test.
        verifyNoMoreInteractions(mockExecutorService);
        // Close the mock context.
        mocks.close();
    }

//     @Test
//     void shutdownShouldInvokeShutdownNowWhenExecutorIsNotNull() {
//         // GIVEN
//         // mockExecutorService is already created by @Mock
//         // WHEN
//         ExecutorServiceUtil.shutdown(mockExecutorService);
//         // THEN
//         verify(mockExecutorService, times(1)).shutdownNow();
//     }

//     @Test
//     void shutdownShouldDoNothingWhenExecutorIsNull() {
//         // GIVEN
//         ExecutorService nullExecutor = null;
//         // WHEN / THEN
//         // The method should simply return without throwing an exception.
//         assertDoesNotThrow(() -> ExecutorServiceUtil.shutdown(nullExecutor));
//         // No interaction verification needed because there is no mock.
//     }

//     @Test
//     void shutdownShouldPropagateRuntimeException() {
//         // GIVEN: mock that throws a RuntimeException on shutdownNow()
//         RuntimeException runtimeException = new RuntimeException("boom");
//         doThrow(runtimeException).when(mockExecutorService).shutdownNow();
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ExecutorServiceUtil.shutdown(mockExecutorService));
//         assertSame(runtimeException, thrown);
//         verify(mockExecutorService, times(1)).shutdownNow();
//     }

//     @Test
//     void shutdownShouldHandleNonEmptyTaskList() {
//         // GIVEN: shutdownNow returns a non‑empty list of pending runnables
//         List<Runnable> pending = new ArrayList<>();
//         pending.add(() -> System.out.println("task"));
//         when(mockExecutorService.shutdownNow()).thenReturn(pending);
//         // WHEN
//         ExecutorServiceUtil.shutdown(mockExecutorService);
//         // THEN: method returns normally and shutdownNow was called once
//         verify(mockExecutorService, times(1)).shutdownNow();
//     }

//     @Test
//     void shutdownShouldHandleAlreadyShutdownExecutor() throws InterruptedException {
//         // GIVEN: a real ThreadPoolExecutor that has been shut down via shutdown()
//         ThreadPoolExecutor executor = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new SynchronousQueue<>(), Executors.defaultThreadFactory());
//         // move to SHUTDOWN state
//         executor.shutdown();
//         assertTrue(executor.isShutdown());
//         // WHEN
//         ExecutorServiceUtil.shutdown(executor);
//         // THEN: shutdownNow is still invoked and executor reaches TERMINATED state
//         assertTrue(executor.isTerminated() || executor.isShutdown());
//     }

//     @Test
//     void shutdownShouldWorkWithScheduledExecutorService() throws InterruptedException {
//         // GIVEN: a ScheduledThreadPoolExecutor created via the utility method
//         ScheduledExecutorService scheduled = ExecutorServiceUtil.newScheduledExecutorService();
//         assertNotNull(scheduled);
//         // WHEN
//         ExecutorServiceUtil.shutdown(scheduled);
//         // THEN: the executor should be shut down (no exception)
//         assertTrue(scheduled.isShutdown());
//     }

//     @Test
//     void shutdownShouldInvokeCustomSubclassSideEffect() {
//         // GIVEN: a concrete subclass that records a flag when shutdownNow() is called
//         class CustomExecutorService extends ThreadPoolExecutor {
// 
//             boolean shutdownInvoked = false;
// 
//             CustomExecutorService() {
//                 super(1, 1, 0L, TimeUnit.MILLISECONDS, new SynchronousQueue<>(), Executors.defaultThreadFactory());
//             }
// 
//             @Override
//             public List<Runnable> shutdownNow() {
//                 shutdownInvoked = true;
//                 return super.shutdownNow();
//             }
//         }
//         CustomExecutorService custom = new CustomExecutorService();
//         // WHEN
//         ExecutorServiceUtil.shutdown(custom);
//         // THEN
//         assertTrue(custom.shutdownInvoked, "Custom flag should be set after shutdownNow()");
//         assertTrue(custom.isShutdown());
//     }

//     @Test
//     void shutdownShouldHandleNoOpMock() {
//         // GIVEN: mock that returns an empty list (default behaviour)
//         when(mockExecutorService.shutdownNow()).thenReturn(Collections.emptyList());
//         // WHEN
//         ExecutorServiceUtil.shutdown(mockExecutorService);
//         // THEN
//         verify(mockExecutorService, times(1)).shutdownNow();
//     }

//     @Test
//     void shutdownShouldPropagateAssertionError() {
//         // GIVEN: mock that throws AssertionError
//         AssertionError error = new AssertionError("assertion failed");
//         doThrow(error).when(mockExecutorService).shutdownNow();
//         // WHEN / THEN
//         AssertionError thrown = assertThrows(AssertionError.class, () -> ExecutorServiceUtil.shutdown(mockExecutorService));
//         assertSame(error, thrown);
//         verify(mockExecutorService, times(1)).shutdownNow();
//     }

//     @Test
//     void shutdownShouldPropagateSecurityException() {
//         // GIVEN: mock that throws SecurityException
//         SecurityException secEx = new SecurityException("security violation");
//         doThrow(secEx).when(mockExecutorService).shutdownNow();
//         // WHEN / THEN
//         SecurityException thrown = assertThrows(SecurityException.class, () -> ExecutorServiceUtil.shutdown(mockExecutorService));
//         assertSame(secEx, thrown);
//         verify(mockExecutorService, times(1)).shutdownNow();
//     }
}