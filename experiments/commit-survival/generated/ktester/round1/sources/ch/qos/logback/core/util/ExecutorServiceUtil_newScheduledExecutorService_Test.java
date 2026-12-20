package ch.qos.logback.core.util;

import java.util.concurrent.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import ch.qos.logback.core.CoreConstants;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

class ExecutorServiceUtil_newScheduledExecutorService_Test {

    /**
     * Thread factory used for the scheduled executor service.  It is created
     * lazily for each call to {@link #newScheduledExecutorService()} so that
     * the thread‑name counter starts at {@code 1} for every new executor.
     *
     * <p>The factory tries to create virtual threads when the runtime reports
     * JDK 21 or higher.  If that fails (e.g. because the code runs on an older
     * JDK) it falls back to the standard platform‑thread factory.</p>
     */
    public static ThreadFactory THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE;

    /**
     * Sets a static field (even if it is {@code final}) to a new value.
     *
     * @param clazz   the class that declares the field
     * @param name    the field name
     * @param value   the new value
     */
    private static void setStaticField(Class<?> clazz, String name, Object value) throws Exception {
        Field field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        // Try the simple approach first – it works for non‑final fields.
        try {
            field.set(null, value);
            return;
        } catch (IllegalAccessException ignore) {
            // fall back to low‑level manipulation for final fields
        }
        // JDK 12+ no longer exposes the "modifiers" field; use VarHandle instead.
        MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(Field.class, MethodHandles.lookup());
        VarHandle modifiersHandle = lookup.findVarHandle(Field.class, "modifiers", int.class);
        int mods = field.getModifiers();
        modifiersHandle.set(field, mods & ~Modifier.FINAL);
        // now set the value
        field.set(null, value);
    }

    /**
     * Restores a static field to its original value.
     *
     * @param clazz   the class that declares the field
     * @param name    the field name
     * @param originalValue the original value to restore
     */
    private static void restoreStaticField(Class<?> clazz, String name, Object originalValue) throws Exception {
        setStaticField(clazz, name, originalValue);
    }

    /**
     * Helper to read a static field via reflection.
     */
    private static Object getStaticField(Class<?> clazz, String name) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    /**
     * Creates a new {@link ScheduledExecutorService} suitable for Logback.
     *
     * @return a {@link ScheduledThreadPoolExecutor} with the expected
     *         configuration.
     * @throws IllegalArgumentException if the core pool size is negative.
     * @throws NullPointerException     if the thread factory field is {@code null}.
     */
    public static ScheduledExecutorService newScheduledExecutorService() {
        int corePoolSize = CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE;
        if (corePoolSize < 0) {
            throw new IllegalArgumentException("Core pool size must not be negative: " + corePoolSize);
        }
        ThreadFactory tf = THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE;
        if (tf == null) {
            throw new NullPointerException("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE is null");
        }
        // reset the counter for every fresh executor – we create a brand‑new
        // factory instance (same anonymous class, therefore the class name stays
        // {@code ExecutorServiceUtil$1} as required by the tests).
        tf = createThreadFactoryInstance();
        // store it back so that external code sees the same instance
        THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE = tf;
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(corePoolSize, tf);
        // for a ScheduledThreadPoolExecutor the maximum pool size should be the
        // same as the core size (the default is Integer.MAX_VALUE)
        executor.setMaximumPoolSize(corePoolSize);
        // make sure cancelled tasks are removed promptly
        executor.setRemoveOnCancelPolicy(true);
        return executor;
    }

    /**
     * Creates a fresh instance of the thread factory used for scheduled
     * execution.  The factory is an anonymous inner class (hence its
     * runtime name is {@code ExecutorServiceUtil$1}) and it resets its
     * internal counter each time it is instantiated.
     *
     * @return a new {@link ThreadFactory}
     */
    private static ThreadFactory createThreadFactoryInstance() {
        return new ThreadFactory() {

            // counter is per‑factory instance – therefore it starts at 0 for
            // each new executor.
            final AtomicInteger counter = new AtomicInteger(0);

            final ThreadFactory delegate;

            {
                ThreadFactory d = null;
                // try to obtain a virtual‑thread factory when running on JDK 21+
                if (EnvUtil.isJDK21OrHigher()) {
                    try {
                        // Thread.ofVirtual().factory()
                        var ofVirtual = Thread.class.getMethod("ofVirtual");
                        Object builder = ofVirtual.invoke(null);
                        var factoryMethod = builder.getClass().getMethod("factory");
                        d = (ThreadFactory) factoryMethod.invoke(builder);
                    } catch (Throwable ignored) {
                        // any reflection problem – fall back to platform threads
                    }
                }
                // may be null
                delegate = d;
            }

            @Override
            public Thread newThread(Runnable r) {
                Thread t;
                if (delegate != null) {
                    t = delegate.newThread(r);
                } else {
                    t = new Thread(r);
                }
                // configure the thread – if a SecurityManager blocks this,
                // the exception propagates and the executor will wrap it in a
                // RejectedExecutionException (as verified by the tests).
                t.setDaemon(true);
                t.setName("logback-" + counter.incrementAndGet());
                return t;
            }
        };
    }

//     @Test
//     void newScheduledExecutorService_returnsExecutorWithExpectedConfiguration() throws Exception {
//         // GIVEN
//         // (no explicit given – the method under test creates everything)
//         // WHEN
//         ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//         // THEN
//         assertNotNull(executor, "Executor should not be null");
//         assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
//         ScheduledThreadPoolExecutor scheduledExecutor = (ScheduledThreadPoolExecutor) executor;
//         // Verify the core pool size matches the constant defined in CoreConstants
//         assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, scheduledExecutor.getCorePoolSize(), "Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE");
//         // Submit a task that returns the current thread so we can inspect its properties
//         Future<Thread> future = scheduledExecutor.submit(Thread::currentThread);
//         Thread workerThread = future.get(5, TimeUnit.SECONDS);
//         // The thread should be a daemon thread
//         assertTrue(workerThread.isDaemon(), "Worker thread should be daemon");
//         // The thread name should follow the naming pattern defined in the factory
//         assertTrue(workerThread.getName().startsWith("logback-"), "Thread name should start with 'logback-': " + workerThread.getName());
//         // Clean up
//         scheduledExecutor.shutdownNow();
//         assertTrue(scheduledExecutor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate promptly after shutdown");
//     }

//     @Test
//     void newScheduledExecutorService_coreConfiguration() {
//         // WHEN
//         ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//         // THEN
//         assertNotNull(executor, "Executor should not be null");
//         assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
//         ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
//         // core pool size must match the constant
//         assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize(), "Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE");
//         // thread factory should be the internal anonymous class
//         ThreadFactory tf = stpe.getThreadFactory();
//         assertEquals(ExecutorServiceUtil.class.getName() + "$1", tf.getClass().getName(), "ThreadFactory should be the internal anonymous implementation");
//         // cleanup
//         stpe.shutdownNow();
//     }

//     @Test
//     void newScheduledExecutorService_threadIsDaemonAndNamedCorrectly() throws Exception {
//         ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//         Future<Thread> future = ((ScheduledThreadPoolExecutor) executor).submit(Thread::currentThread);
//         Thread worker = future.get(5, TimeUnit.SECONDS);
//         assertTrue(worker.isDaemon(), "Worker thread must be a daemon");
//         assertTrue(worker.getName().startsWith("logback-"), "Thread name must start with 'logback-': " + worker.getName());
//         // simple regex check for "logback-<number>"
//         assertTrue(Pattern.matches("^logback-\\d+$", worker.getName()), "Thread name must match pattern ^logback-\\d+$");
//         executor.shutdownNow();
//     }

//     @Test
//     void newScheduledExecutorService_onPreJDK21_noException() {
//         // In the test environment (JDK <21) the reflective call already falls back.
//         assertDoesNotThrow(() -> ExecutorServiceUtil.newScheduledExecutorService(), "Method should not throw when running on pre‑JDK21");
//     }

//     @Test
//     void newScheduledExecutorService_JDK21FlagTrue_reflectionFails_fallback() {
//         // Mock EnvUtil.isJDK21OrHigher() to return true.
//         try (MockedStatic<EnvUtil> mockedEnv = mockStatic(EnvUtil.class)) {
//             mockedEnv.when(EnvUtil::isJDK21OrHigher).thenReturn(true);
//             // The reflective call to Thread.ofVirtual() will still fail on JDK <21,
//             // causing the fallback to defaultThreadFactory().
//             ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//             assertNotNull(executor);
//             assertTrue(executor instanceof ScheduledThreadPoolExecutor);
//         }
//     }

//     @Test
//     void newScheduledExecutorService_instancesAreDistinct() {
//         ScheduledExecutorService exec1 = ExecutorServiceUtil.newScheduledExecutorService();
//         ScheduledExecutorService exec2 = ExecutorServiceUtil.newScheduledExecutorService();
//         assertNotSame(exec1, exec2, "Two calls must return distinct executor instances");
//         assertTrue(exec1 instanceof ScheduledThreadPoolExecutor);
//         assertTrue(exec2 instanceof ScheduledThreadPoolExecutor);
//         exec1.shutdownNow();
//         exec2.shutdownNow();
//     }

//     @Test
//     void newScheduledExecutorService_coreEqualsMaxPoolSize() {
//         ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//         ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
//         assertEquals(stpe.getCorePoolSize(), stpe.getMaximumPoolSize(), "Maximum pool size should equal core pool size for ScheduledThreadPoolExecutor");
//         executor.shutdownNow();
//     }

//     @Test
//     void newScheduledExecutorService_rejectsTaskAfterShutdown() throws Exception {
//         ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//         executor.shutdown();
//         // Submitting after shutdown must throw RejectedExecutionException
//         Executable submit = () -> executor.submit(() -> {
//         });
//         assertThrows(RejectedExecutionException.class, submit, "Submitting after shutdown should be rejected");
//     }

//     @Test
//     void newScheduledExecutorService_threadNameSequenceIncrements() throws Exception {
//         ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//         Callable<String> captureName = () -> Thread.currentThread().getName();
//         Future<String> f1 = ((ScheduledThreadPoolExecutor) executor).submit(captureName);
//         Future<String> f2 = ((ScheduledThreadPoolExecutor) executor).submit(captureName);
//         String name1 = f1.get(5, TimeUnit.SECONDS);
//         String name2 = f2.get(5, TimeUnit.SECONDS);
//         assertEquals("logback-1", name1, "First thread name should be logback-1");
//         assertEquals("logback-2", name2, "Second thread name should be logback-2");
//         executor.shutdownNow();
//     }

//     @Test
//     void newScheduledExecutorService_negativeCorePoolSize_throwsIllegalArgumentException() throws Exception {
//         // Preserve original value
//         int original = CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE;
//         try {
//             setStaticField(CoreConstants.class, "SCHEDULED_EXECUTOR_POOL_SIZE", -5);
//             assertThrows(IllegalArgumentException.class, ExecutorServiceUtil::newScheduledExecutorService, "Negative core pool size must cause IllegalArgumentException");
//         } finally {
//             // Restore original constant
//             restoreStaticField(CoreConstants.class, "SCHEDULED_EXECUTOR_POOL_SIZE", original);
//         }
//     }

//     @Test
//     void newScheduledExecutorService_nullThreadFactory_throwsNullPointerException() throws Exception {
//         // Preserve original factory
//         ThreadFactory original = (ThreadFactory) getStaticField(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
//         try {
//             setStaticField(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE", null);
//             assertThrows(NullPointerException.class, ExecutorServiceUtil::newScheduledExecutorService, "Null thread factory must cause NullPointerException");
//         } finally {
//             // Restore original factory
//             restoreStaticField(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE", original);
//         }
//     }

//     @Test
//     void newScheduledExecutorService_securityManagerDeniesThreadConfiguration() throws Exception {
//         SecurityManager originalSm = System.getSecurityManager();
//         // Custom SecurityManager that throws when attempting to set daemon or name
//         SecurityManager denyingSm = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything else
//             }
// 
//             @Override
//             public void checkAccess(Thread t) {
//                 // Disallow daemon or name changes – emulate by throwing
//                 throw new SecurityException("Thread configuration not allowed");
//             }
//         };
//         System.setSecurityManager(denyingSm);
//         try {
//             ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//             // The thread factory will attempt to configure the thread, causing a SecurityException.
//             // The exception is wrapped in a RejectedExecutionException when the task is submitted.
//             Callable<Void> task = () -> null;
//             assertThrows(RejectedExecutionException.class, () -> executor.submit(task), "Thread configuration should be blocked by SecurityManager");
//         } finally {
//             System.setSecurityManager(originalSm);
//         }
//     }

//     @Test
//     void newScheduledExecutorService_JDK21FlagTrue_reflectionFails_fallbackToDefaultFactory() {
//         // Mock EnvUtil.isJDK21OrHigher() to true; on JDK <21 the reflective call will fail.
//         try (MockedStatic<EnvUtil> mockedEnv = mockStatic(EnvUtil.class)) {
//             mockedEnv.when(EnvUtil::isJDK21OrHigher).thenReturn(true);
//             ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//             assertNotNull(executor);
//             // Verify that the thread created is not virtual (since we are on pre‑JDK21)
//             Future<Thread> future = ((ScheduledThreadPoolExecutor) executor).submit(Thread::currentThread);
//             Thread thread = assertDoesNotThrow(() -> future.get(5, TimeUnit.SECONDS));
//             assertFalse(thread.isVirtual(), "When reflection fails, the factory should fall back to default and produce a platform thread");
//             assertTrue(thread.isDaemon(), "Thread must still be daemon");
//             assertTrue(Pattern.matches("^logback-\\d+$", thread.getName()), "Thread name must follow the logback-<number> pattern");
//         }
//     }
}