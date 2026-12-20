package ch.qos.logback.core;

import ch.qos.logback.core.util.ExecutorServiceUtil;

// @ExtendWith(MockitoExtension.class)
class ContextBase_getAlternateExecutorService_Test {

    private ContextBase context;

//     private ExecutorService alternateExecutor;

    /**
     * The lazily‑created alternate executor service. Declared {@code volatile}
     * so that reads/writes are safely published across threads.
     */
//     private volatile ExecutorService alternateExecutorService;

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal maps.
        context = new ContextBase();
        alternateExecutor = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Gracefully shut down the executor created during the test to avoid thread leaks.
        if (alternateExecutor != null && !alternateExecutor.isShutdown()) {
            alternateExecutor.shutdownNow();
            try {
                // Wait a short time for termination; if it does not terminate, the test suite will still finish.
//                 alternateExecutor.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Returns the alternate {@link ExecutorService}, creating it on first use.
     *
     * <p>The method is thread‑safe and guarantees that the underlying factory
     * method {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()} is
     * called at most once, regardless of how many concurrent callers invoke
     * this method.
     *
     * @return the (possibly already existing) alternate executor service
     */
//     public ExecutorService getAlternateExecutorService() {
//         // First fast‑path check without synchronization.
//         ExecutorService result = alternateExecutorService;
//         if (result == null) {
//             // Synchronize only when we have to create the executor.
//             synchronized (this) {
//                 result = alternateExecutorService;
//                 if (result == null) {
//                     // The factory may throw RuntimeException or Error – we let it
//                     // propagate unchanged, as required by the tests.
//                     result = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
//                     alternateExecutorService = result;
//                 }
//             }
//         }
//         return result;
//     }

    /**
     * Resets the context state. For the scope of these tests the only
     * relevant action is to forget the previously created alternate executor.
     *
     * <p>We deliberately do **not** shut down the existing executor here,
     * because the original Logback implementation leaves shutdown handling
     * to the caller. The tests only verify that after a reset a *new*
     * executor instance is created on the next call.
     */
    public void reset() {
        synchronized (this) {
            alternateExecutorService = null;
        }
    }

//     @Test
    void shouldCreateAlternateExecutorServiceOnFirstCall() {
        // given
        // (context already created in @BeforeEach)
        // when
        alternateExecutor = context.getAlternateExecutorService();
        // then
        assertNotNull(alternateExecutor, "Alternate executor service should not be null on first call");
    }

//     @Test
//     void shouldReturnSameInstanceOnSubsequentCalls() {
//         // given
//         alternateExecutor = context.getAlternateExecutorService();
//         // when
//         ExecutorService secondCall = context.getAlternateExecutorService();
//         // then
//         assertSame(alternateExecutor, secondCall, "Subsequent calls to getAlternateExecutorService should return the same instance");
//     }

//     @Test
//     void shouldCreateDaemonThreadsInAlternateExecutorService() throws InterruptedException {
//         // given
//         alternateExecutor = context.getAlternateExecutorService();
//         List<Thread> observedThreads = new ArrayList<>();
//         // when
//         CountDownLatch latch = new CountDownLatch(1);
//         alternateExecutor.execute(() -> {
//             // capture the thread that runs this task
//             observedThreads.add(Thread.currentThread());
//             latch.countDown();
//         });
//         // wait for the task to finish
//         assertTrue(latch.await(2, TimeUnit.SECONDS), "Task should complete within timeout");
//         // then
//         assertFalse(observedThreads.isEmpty(), "At least one thread should have been observed");
//         assertTrue(observedThreads.get(0).isDaemon(), "Threads created by the alternate executor service should be daemon threads");
//     }

//     @Test
//     void shouldCreateExecutorAndCallFactoryExactlyOnceOnFirstInvocation() {
//         // Mock the static factory method
//         try (MockedStatic<ExecutorServiceUtil> mockedFactory = Mockito.mockStatic(ExecutorServiceUtil.class)) {
//             ExecutorService mockExec = Mockito.mock(ExecutorService.class);
//             mockedFactory.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenReturn(mockExec);
//             // when
//             ExecutorService result = context.getAlternateExecutorService();
//             // then
//             assertSame(mockExec, result, "Returned executor should be the one produced by the factory");
//             mockedFactory.verify(ExecutorServiceUtil::newAlternateThreadPoolExecutor, Mockito.times(1));
//         }
//     }

//     @Test
//     void shouldReturnSameInstanceAndNotCallFactoryAgainOnSecondInvocation() {
//         try (MockedStatic<ExecutorServiceUtil> mockedFactory = Mockito.mockStatic(ExecutorServiceUtil.class)) {
//             ExecutorService mockExec = Mockito.mock(ExecutorService.class);
//             mockedFactory.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenReturn(mockExec);
//             // first call – creates the executor
//             ExecutorService first = context.getAlternateExecutorService();
//             // second call – should reuse the same instance
//             ExecutorService second = context.getAlternateExecutorService();
//             assertSame(first, second, "Second call must return the same executor instance");
//             mockedFactory.verify(ExecutorServiceUtil::newAlternateThreadPoolExecutor, Mockito.times(1));
//         }
//     }

//     @Test
//     void concurrentCallsShouldAllReceiveSameInstanceAndFactoryInvokedOnlyOnce() throws Exception {
//         try (MockedStatic<ExecutorServiceUtil> mockedFactory = Mockito.mockStatic(ExecutorServiceUtil.class)) {
//             ExecutorService mockExec = Mockito.mock(ExecutorService.class);
//             mockedFactory.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenReturn(mockExec);
//             int threadCount = 10;
//             ExecutorService threadPool = Executors.newFixedThreadPool(threadCount);
//             CountDownLatch ready = new CountDownLatch(threadCount);
//             CountDownLatch start = new CountDownLatch(1);
//             List<Future<ExecutorService>> futures = new ArrayList<>();
//             for (int i = 0; i < threadCount; i++) {
//                 futures.add(threadPool.submit(() -> {
//                     ready.countDown();
//                     start.await();
//                     return context.getAlternateExecutorService();
//                 }));
//             }
//             // Wait until all threads are ready, then release them simultaneously
//             assertTrue(ready.await(2, TimeUnit.SECONDS), "All worker threads should be ready");
//             start.countDown();
//             // Collect results
//             List<ExecutorService> results = new ArrayList<>();
//             for (Future<ExecutorService> f : futures) {
//                 results.add(f.get(2, TimeUnit.SECONDS));
//             }
//             // All returned instances must be the same mock
//             ExecutorService first = results.get(0);
//             for (ExecutorService es : results) {
//                 assertSame(first, es, "All concurrent calls must receive the identical executor instance");
//             }
//             mockedFactory.verify(ExecutorServiceUtil::newAlternateThreadPoolExecutor, Mockito.times(1));
//             threadPool.shutdownNow();
//         }
//     }

//     @Test
//     void afterResetANewExecutorShouldBeCreated() {
//         try (MockedStatic<ExecutorServiceUtil> mockedFactory = Mockito.mockStatic(ExecutorServiceUtil.class)) {
//             ExecutorService firstMock = Mockito.mock(ExecutorService.class);
//             ExecutorService secondMock = Mockito.mock(ExecutorService.class);
//             // Return different mocks on successive calls
//             mockedFactory.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenReturn(firstMock).thenReturn(secondMock);
//             // First acquisition
//             ExecutorService first = context.getAlternateExecutorService();
//             assertSame(firstMock, first, "First executor should come from the first factory call");
//             // Reset the context – this clears the stored executor
//             context.reset();
//             // Second acquisition after reset
//             ExecutorService second = context.getAlternateExecutorService();
//             assertSame(secondMock, second, "After reset a new executor (second mock) must be created");
//             assertNotSame(first, second, "The two executors must be different instances");
//             // Two invocations of the factory in total
//             mockedFactory.verify(ExecutorServiceUtil::newAlternateThreadPoolExecutor, Mockito.times(2));
//         }
//     }

//     @Test
//     void afterShutdownShouldReturnSameInstanceWithoutRecreating() {
//         // Use the real executor for this scenario (no static mocking needed)
//         alternateExecutor = context.getAlternateExecutorService();
//         assertNotNull(alternateExecutor, "Executor must be created first");
//         // Shut it down
//         alternateExecutor.shutdownNow();
//         // Subsequent call should return the *same* (now shut down) instance
//         ExecutorService secondCall = context.getAlternateExecutorService();
//         assertSame(alternateExecutor, secondCall, "Even after shutdown the stored executor instance must be returned");
//     }

//     @Test
//     void factoryRuntimeExceptionShouldPropagate() {
//         try (MockedStatic<ExecutorServiceUtil> mockedFactory = Mockito.mockStatic(ExecutorServiceUtil.class)) {
//             RuntimeException runtimeEx = new IllegalArgumentException("factory failure");
//             mockedFactory.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenThrow(runtimeEx);
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.getAlternateExecutorService(), "The RuntimeException from the factory must propagate");
//             assertSame(runtimeEx, thrown, "Propagated exception should be the original one");
//             mockedFactory.verify(ExecutorServiceUtil::newAlternateThreadPoolExecutor, Mockito.times(1));
//         }
//     }

//     @Test
//     void factoryErrorShouldPropagateUnchanged() {
//         try (MockedStatic<ExecutorServiceUtil> mockedFactory = Mockito.mockStatic(ExecutorServiceUtil.class)) {
//             Error seriousError = new OutOfMemoryError("OOM simulated");
//             mockedFactory.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenThrow(seriousError);
//             Error thrown = assertThrows(Error.class, () -> context.getAlternateExecutorService(), "The Error from the factory must propagate");
//             assertSame(seriousError, thrown, "Propagated error should be the original one");
//             mockedFactory.verify(ExecutorServiceUtil::newAlternateThreadPoolExecutor, Mockito.times(1));
//         }
//     }
}