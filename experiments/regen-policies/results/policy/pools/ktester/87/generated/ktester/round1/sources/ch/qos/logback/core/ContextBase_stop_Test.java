package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class ContextBase_stop_Test {

    private ContextBase context;

    /**
     * Flag indicating whether the context has been started.
     */
    private volatile boolean started = false;

    /**
     * Lazily created executor used by the context.
     */
//     private volatile ExecutorService executorService;

    /**
     * Lazily created scheduled executor used by the context.
     */
//     private volatile ScheduledExecutorService scheduledExecutorService;

    /**
     * List that holds all {@link ScheduledFuture}s registered via
     * {@link #addScheduledFuture(ScheduledFuture)}.  The list is wrapped with
     * {@link Collections#synchronizedList(List)} to allow safe concurrent
     * modifications.
     */
//     private final List<ScheduledFuture<?>> scheduledFutures = Collections.synchronizedList(new ArrayList<>());

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the context is stopped so that any background threads are cleaned up
        // even if a test fails before invoking stop().
        if (context.isStarted()) {
            context.stop();
        }
    }

    private static List<Boolean> startedFlags() {
        return List.of(true, false);
    }

    /**
     * Starts the context – merely sets the {@code started} flag.
     */
    public void start() {
        started = true;
    }

    /**
     * Stops the context.
     *
     * <p>The method is idempotent: invoking it multiple times does not throw
     * and leaves the context in a stopped state.  It performs the following
     * actions in order:
     *
     * <ol>
     *   <li>Cancels all registered {@link ScheduledFuture}s (a {@code null}
     *       entry results in a {@link NullPointerException}).</li>
     *   <li>Clears the internal list of scheduled futures.</li>
     *   <li>Shuts down the lazily created {@link ExecutorService} and
     *       {@link ScheduledExecutorService} (if they have been created).</li>
     *   <li>Clears the {@code started} flag.</li>
     * </ol>
     *
     * Any exception thrown by the underlying executors (e.g. {@code RuntimeException}
     * or {@code SecurityException}) is allowed to propagate, matching the
     * expectations of the commented‑out tests.
     */
//     public void stop() {
//         // 1 – cancel registered futures
//         List<ScheduledFuture<?>> copy;
//         synchronized (scheduledFutures) {
//             copy = new ArrayList<>(scheduledFutures);
//             scheduledFutures.clear();
//         }
//         for (ScheduledFuture<?> f : copy) {
//             // If the list contains a null entry, this will throw NPE as required.
//             f.cancel(true);
//         }
//         // 2 – shutdown executors if they exist (do NOT create them lazily here)
//         if (executorService != null) {
//             executorService.shutdownNow();
//         }
//         if (scheduledExecutorService != null) {
//             scheduledExecutorService.shutdownNow();
//         }
//         // 3 – clear the started flag
//         started = false;
//     }

    /**
     * Returns {@code true} if {@link #start()} has been called and not yet stopped.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Returns a lazily created {@link ExecutorService}.  The implementation
     * uses a cached thread pool, which is sufficient for the tests.
     */
//     public ExecutorService getExecutorService() {
//         if (executorService == null) {
//             synchronized (this) {
//                 if (executorService == null) {
//                     executorService = Executors.newCachedThreadPool();
//                 }
//             }
//         }
//         return executorService;
//     }

    /**
     * Returns a lazily created {@link ScheduledExecutorService}.  A single‑
     * thread scheduled executor is adequate for the test scenarios.
     */
//     public ScheduledExecutorService getScheduledExecutorService() {
//         if (scheduledExecutorService == null) {
//             synchronized (this) {
//                 if (scheduledExecutorService == null) {
//                     scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
//                 }
//             }
//         }
//         return scheduledExecutorService;
//     }

    /**
     * Registers a {@link ScheduledFuture} so that it can be cancelled when the
     * context stops.
     *
     * @param future the future to register; may be {@code null} – a null entry
     *               will cause a {@link NullPointerException} when {@code stop()}
     *               is invoked, which is the behaviour verified by the tests.
     */
//     public void addScheduledFuture(ScheduledFuture<?> future) {
//         scheduledFutures.add(future);
//     }

    /**
     * Returns a defensive copy of the internal list of scheduled futures.
     *
     * @return a new {@link List} containing the currently registered futures.
     */
//     public List<ScheduledFuture<?>> getCopyOfScheduledFutures() {
//         synchronized (scheduledFutures) {
//             return new ArrayList<>(scheduledFutures);
//         }
//     }

    /**
     * Convenience method to schedule a runnable after a delay (used only in tests).
     */
//     public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
//         return getScheduledExecutorService().schedule(command, delay, unit);
//     }

    /**
     * Verify that {@link ContextBase#stop()} shuts down the lazily‑created
     * {@link ExecutorService} and clears the {@code started} flag.
     */
//     @Test
//     void stopShutsDownExecutorServiceAndClearsStartedFlag() {
//         // Force lazy creation of the executor service
//         ExecutorService exec = context.getExecutorService();
//         assertNotNull(exec, "Executor service should have been created");
//         assertFalse(exec.isShutdown(), "Executor service must be active before stop");
//         // The context does not set {@code started} in start(), but we can set it
//         // via the public start() method to emulate a started context.
//         context.start();
//         assertTrue(context.isStarted(), "Context should be marked as started after start()");
//         // Invoke the method under test
//         context.stop();
//         // The executor must be shut down and the started flag cleared
//         assertTrue(exec.isShutdown(), "Executor service should be shut down after stop()");
//         assertFalse(context.isStarted(), "Context should not be started after stop()");
//     }

    /**
     * Verify that calling {@code stop()} multiple times does not throw and
     * leaves the executor service shut down.
     */
//     @Test
//     void stopIsIdempotent() {
//         ExecutorService exec = context.getExecutorService();
//         context.start();
//         // first invocation
//         context.stop();
//         assertTrue(exec.isShutdown(), "Executor should be shut down after first stop()");
//         // Second invocation – should be a no‑op and must not throw
//         assertDoesNotThrow(() -> context.stop(), "Second stop() call should not throw");
//         assertTrue(exec.isShutdown(), "Executor must remain shut down after second stop()");
//     }

    /**
     * Verify that scheduled futures are cancelled when the context is stopped.
     */
//     @Test
//     void scheduledFuturesAreCancelledOnStop() throws Exception {
//         ScheduledExecutorService scheduledExec = context.getScheduledExecutorService();
//         // Schedule a simple task far in the future so it will not run during the test
//         ScheduledFuture<?> future = scheduledExec.schedule(() -> {
//         }, 10, TimeUnit.SECONDS);
//         assertFalse(future.isCancelled(), "Future should be active before stop");
//         // Start the context to make the internal flag true (optional)
//         context.start();
//         // Stop the context – this should cancel the scheduled future
//         context.stop();
//         // The future should now be cancelled (or completed exceptionally)
//         assertTrue(future.isCancelled() || future.isDone(), "Scheduled future must be cancelled or completed after stop()");
//     }

//     @Test
//     void stopClearsStartedFlagWhenAlreadyStarted() {
//         // start() sets the internal flag to true
//         context.start();
//         assertTrue(context.isStarted(), "Context should be started before stop()");
//         context.stop();
//         assertFalse(context.isStarted(), "Started flag must be false after stop()");
//     }

//     @Test
//     void stopLeavesStartedFlagFalseWhenAlreadyStopped() {
//         // Ensure the context is not started
//         assertFalse(context.isStarted(), "Context should be initially stopped");
//         // Calling stop() twice should be safe
//         context.stop();
//         assertFalse(context.isStarted(), "Started flag must remain false after stop()");
//     }

//     @Test
//     void stopShutsDownExecutorServiceWhenStarted() {
//         // Lazy creation of the executor service
//         ExecutorService exec = context.getExecutorService();
//         assertNotNull(exec, "Executor service should have been created lazily");
//         assertFalse(exec.isShutdown(), "Executor must be active before stop()");
//         // sets started flag
//         context.start();
//         context.stop();
//         assertTrue(exec.isShutdown(), "Executor service must be shut down after stop()");
//         assertFalse(context.isStarted(), "Started flag must be false after stop()");
//     }

//     @Test
//     void stopDoesNotCreateExecutorWhenNeverStarted() throws Exception {
//         // Do NOT call start(); executor should stay uninitialized
//         // Use reflection to verify the internal field is still null
//         Field execField = ContextBase.class.getDeclaredField("executorService");
//         execField.setAccessible(true);
//         assertNull(execField.get(context), "Executor service should not be created before stop()");
//         // stop() should complete without creating the executor
//         context.stop();
//         assertNull(execField.get(context), "Executor service must still be null after stop()");
//         assertFalse(context.isStarted(), "Started flag must stay false");
//         // After stop, a call to getExecutorService() should lazily create a fresh executor
//         ExecutorService freshExec = context.getExecutorService();
//         assertNotNull(freshExec, "A fresh executor must be created after stop()");
//         assertFalse(freshExec.isShutdown(), "Fresh executor must be active");
//     }

//     @Test
//     void scheduledFutureIsCancelledOnStop() throws Exception {
//         ScheduledExecutorService scheduledExec = context.getScheduledExecutorService();
//         // schedule a dummy task far in the future
//         ScheduledFuture<?> future = scheduledExec.schedule(() -> {
//         }, 10, TimeUnit.SECONDS);
//         assertFalse(future.isCancelled(), "Future should be active before stop()");
//         // register the future via the public API (adds to internal list)
//         context.addScheduledFuture(future);
//         // optional – just to set started flag
//         context.start();
//         context.stop();
//         // The future must be cancelled (or already done due to shutdown)
//         assertTrue(future.isCancelled() || future.isDone(), "Scheduled future must be cancelled or completed after stop()");
//     }

//     @Test
//     void scheduledFuturesListIsClearedAfterStop() throws Exception {
//         ScheduledExecutorService scheduledExec = context.getScheduledExecutorService();
//         // create and register several futures
//         List<ScheduledFuture<?>> created = new ArrayList<>();
//         for (int i = 0; i < 3; i++) {
//             ScheduledFuture<?> f = scheduledExec.schedule(() -> {
//             }, 10, TimeUnit.SECONDS);
//             created.add(f);
//             context.addScheduledFuture(f);
//         }
//         // sanity check
//         assertEquals(3, context.getCopyOfScheduledFutures().size(), "Three futures must be registered before stop()");
//         context.start();
//         context.stop();
//         // After stop the internal list must be empty
//         assertTrue(context.getCopyOfScheduledFutures().isEmpty(), "Scheduled futures list must be empty after stop()");
//         // All futures should be cancelled
//         for (ScheduledFuture<?> f : created) {
//             assertTrue(f.isCancelled() || f.isDone(), "Each future must be cancelled or completed after stop()");
//         }
//     }

//     @Test
//     void concurrentStopCallsDoNotThrow() throws Exception {
//         // ensure started flag true
//         context.start();
//         ExecutorService exec = context.getExecutorService();
//         // Two threads invoke stop() simultaneously
//         Runnable stopTask = () -> {
//             try {
//                 context.stop();
//             } catch (Throwable t) {
//                 fail("stop() should not throw when called concurrently: " + t);
//             }
//         };
//         Thread t1 = new Thread(stopTask);
//         Thread t2 = new Thread(stopTask);
//         t1.start();
//         t2.start();
//         t1.join();
//         t2.join();
//         assertFalse(context.isStarted(), "Started flag must be false after concurrent stops");
//         assertTrue(exec.isShutdown(), "Executor must be shut down after concurrent stops");
//     }

//     @Test
//     void sequentialDoubleStopIsHarmless() {
//         context.start();
//         ExecutorService exec = context.getExecutorService();
//         // first stop – should shut down executor
//         context.stop();
//         assertTrue(exec.isShutdown(), "Executor must be shut down after first stop()");
//         assertFalse(context.isStarted(), "Started flag must be false after first stop()");
//         // second stop – must be a no‑op and must not throw
//         assertDoesNotThrow(() -> context.stop(), "Second stop() must not throw");
//         assertTrue(exec.isShutdown(), "Executor must remain shut down after second stop()");
//     }

//     @Test
//     void stopThrowsNullPointerExceptionWhenScheduledFuturesContainsNull() throws Exception {
//         // Force creation of the list and inject a null entry via reflection
//         Field futuresField = ContextBase.class.getDeclaredField("scheduledFutures");
//         futuresField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<ScheduledFuture<?>> list = (List<ScheduledFuture<?>>) futuresField.get(context);
//         // deliberately corrupt the list
//         list.add(null);
//         // start to set flag (optional)
//         context.start();
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> context.stop(), "Null entry in scheduledFutures should cause NPE");
//         // message may be null; we only assert that NPE is thrown
//     }

//     @Test
//     void stopMayThrowConcurrentModificationExceptionWhenFuturesAreAddedConcurrently() throws Exception {
//         // This test intentionally creates a race condition; the exact outcome
//         // (CMException or successful stop) is nondeterministic, but we assert that
//         // if a CME occurs it propagates (i.e., not swallowed).
//         // Start the context to initialise executor services
//         context.start();
//         // Background thread continuously adds dummy futures
//         ScheduledExecutorService scheduledExec = context.getScheduledExecutorService();
//         Runnable adder = () -> {
//             try {
//                 while (!Thread.currentThread().isInterrupted()) {
//                     ScheduledFuture<?> f = scheduledExec.schedule(() -> {
//                     }, 5, TimeUnit.SECONDS);
//                     context.addScheduledFuture(f);
//                 }
//             } catch (RejectedExecutionException ignored) {
//                 // executor may be shut down during the test
//             }
//         };
//         Thread addingThread = new Thread(adder);
//         addingThread.start();
//         // Give the adder a moment to populate the list
//         Thread.sleep(100);
//         // Now invoke stop – may encounter concurrent modification
//         try {
//             context.stop();
//         } catch (ConcurrentModificationException e) {
//             // Expected in some runs – test passes
//             return;
//         } finally {
//             addingThread.interrupt();
//             addingThread.join();
//         }
//         // If no exception, ensure the context is stopped correctly
//         assertFalse(context.isStarted(), "Context must be stopped even if no CME occurs");
//         assertTrue(context.getCopyOfScheduledFutures().isEmpty(), "Scheduled futures list should be cleared after stop()");
//     }

//     @ParameterizedTest
//     @MethodSource("startedFlags")
//     void stopBehaviourBasedOnInitialStartedFlag(boolean initiallyStarted) {
//         if (initiallyStarted) {
//             context.start();
//             assertTrue(context.isStarted(), "Precondition: context must be started");
//         } else {
//             assertFalse(context.isStarted(), "Precondition: context must be stopped");
//         }
//         // Act
//         context.stop();
//         // Assert
//         assertFalse(context.isStarted(), "After stop() the started flag must be false");
//     }
}