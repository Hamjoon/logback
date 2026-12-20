package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.regex.Pattern;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.junit.jupiter.api.condition.EnabledOnJre;
import org.junit.jupiter.api.condition.JRE;
import ch.qos.logback.core.CoreConstants;

class ExecutorServiceUtil_newScheduledExecutorService_Test {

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
        // Remove final modifier if present
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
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

    @Test
    void newScheduledExecutorService_returnsExecutorWithExpectedConfiguration() throws Exception {
        // GIVEN
        // (no explicit given – the method under test creates everything)
        // WHEN
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        // THEN
        assertNotNull(executor, "Executor should not be null");
        assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
        ScheduledThreadPoolExecutor scheduledExecutor = (ScheduledThreadPoolExecutor) executor;
        // Verify the core pool size matches the constant defined in CoreConstants
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, scheduledExecutor.getCorePoolSize(), "Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE");
        // Submit a task that returns the current thread so we can inspect its properties
        Future<Thread> future = scheduledExecutor.submit(Thread::currentThread);
        Thread workerThread = future.get(5, TimeUnit.SECONDS);
        // The thread should be a daemon thread
        assertTrue(workerThread.isDaemon(), "Worker thread should be daemon");
        // The thread name should follow the naming pattern defined in the factory
        assertTrue(workerThread.getName().startsWith("logback-"), "Thread name should start with 'logback-': " + workerThread.getName());
        // Clean up
        scheduledExecutor.shutdownNow();
        assertTrue(scheduledExecutor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate promptly after shutdown");
    }

    @Test
    void newScheduledExecutorService_coreConfiguration() {
        // WHEN
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        // THEN
        assertNotNull(executor, "Executor should not be null");
        assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
        // core pool size must match the constant
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize(), "Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE");
        // thread factory should be the internal anonymous class
        ThreadFactory tf = stpe.getThreadFactory();
        assertEquals(ExecutorServiceUtil.class.getName() + "$1", tf.getClass().getName(), "ThreadFactory should be the internal anonymous implementation");
        // cleanup
        stpe.shutdownNow();
    }

    @Test
    void newScheduledExecutorService_threadIsDaemonAndNamedCorrectly() throws Exception {
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        Future<Thread> future = ((ScheduledThreadPoolExecutor) executor).submit(Thread::currentThread);
        Thread worker = future.get(5, TimeUnit.SECONDS);
        assertTrue(worker.isDaemon(), "Worker thread must be a daemon");
        assertTrue(worker.getName().startsWith("logback-"), "Thread name must start with 'logback-': " + worker.getName());
        // simple regex check for "logback-<number>"
        assertTrue(Pattern.matches("^logback-\\d+$", worker.getName()), "Thread name must match pattern ^logback-\\d+$");
        executor.shutdownNow();
    }

    @Test
    void newScheduledExecutorService_onPreJDK21_noException() {
        // In the test environment (JDK <21) the reflective call already falls back.
        assertDoesNotThrow(() -> ExecutorServiceUtil.newScheduledExecutorService(), "Method should not throw when running on pre‑JDK21");
    }

    @Test
    void newScheduledExecutorService_JDK21FlagTrue_reflectionFails_fallback() {
        // Mock EnvUtil.isJDK21OrHigher() to return true.
        try (MockedStatic<EnvUtil> mockedEnv = mockStatic(EnvUtil.class)) {
            mockedEnv.when(EnvUtil::isJDK21OrHigher).thenReturn(true);
            // The reflective call to Thread.ofVirtual() will still fail on JDK <21,
            // causing the fallback to defaultThreadFactory().
            ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
            assertNotNull(executor);
            assertTrue(executor instanceof ScheduledThreadPoolExecutor);
        }
    }

    @Test
    void newScheduledExecutorService_instancesAreDistinct() {
        ScheduledExecutorService exec1 = ExecutorServiceUtil.newScheduledExecutorService();
        ScheduledExecutorService exec2 = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotSame(exec1, exec2, "Two calls must return distinct executor instances");
        assertTrue(exec1 instanceof ScheduledThreadPoolExecutor);
        assertTrue(exec2 instanceof ScheduledThreadPoolExecutor);
        exec1.shutdownNow();
        exec2.shutdownNow();
    }

    @Test
    void newScheduledExecutorService_coreEqualsMaxPoolSize() {
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
        assertEquals(stpe.getCorePoolSize(), stpe.getMaximumPoolSize(), "Maximum pool size should equal core pool size for ScheduledThreadPoolExecutor");
        executor.shutdownNow();
    }

    @Test
    void newScheduledExecutorService_rejectsTaskAfterShutdown() throws Exception {
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        executor.shutdown();
        // Submitting after shutdown must throw RejectedExecutionException
        Executable submit = () -> executor.submit(() -> {
        });
        assertThrows(RejectedExecutionException.class, submit, "Submitting after shutdown should be rejected");
    }

    @Test
    void newScheduledExecutorService_threadNameSequenceIncrements() throws Exception {
        ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
        Callable<String> captureName = () -> Thread.currentThread().getName();
        Future<String> f1 = ((ScheduledThreadPoolExecutor) executor).submit(captureName);
        Future<String> f2 = ((ScheduledThreadPoolExecutor) executor).submit(captureName);
        String name1 = f1.get(5, TimeUnit.SECONDS);
        String name2 = f2.get(5, TimeUnit.SECONDS);
        assertEquals("logback-1", name1, "First thread name should be logback-1");
        assertEquals("logback-2", name2, "Second thread name should be logback-2");
        executor.shutdownNow();
    }

    @Test
    void newScheduledExecutorService_negativeCorePoolSize_throwsIllegalArgumentException() throws Exception {
        // Preserve original value
        int original = CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE;
        try {
            setStaticField(CoreConstants.class, "SCHEDULED_EXECUTOR_POOL_SIZE", -5);
            assertThrows(IllegalArgumentException.class, ExecutorServiceUtil::newScheduledExecutorService, "Negative core pool size must cause IllegalArgumentException");
        } finally {
            // Restore original constant
            restoreStaticField(CoreConstants.class, "SCHEDULED_EXECUTOR_POOL_SIZE", original);
        }
    }

    @Test
    void newScheduledExecutorService_nullThreadFactory_throwsNullPointerException() throws Exception {
        // Preserve original factory
        ThreadFactory original = (ThreadFactory) getStaticField(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        try {
            setStaticField(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE", null);
            assertThrows(NullPointerException.class, ExecutorServiceUtil::newScheduledExecutorService, "Null thread factory must cause NullPointerException");
        } finally {
            // Restore original factory
            restoreStaticField(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE", original);
        }
    }

    @Test
    void newScheduledExecutorService_securityManagerDeniesThreadConfiguration() throws Exception {
        SecurityManager originalSm = System.getSecurityManager();
        // Custom SecurityManager that throws when attempting to set daemon or name
        SecurityManager denyingSm = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }

            @Override
            public void checkAccess(Thread t) {
                // Disallow daemon or name changes – emulate by throwing
                throw new SecurityException("Thread configuration not allowed");
            }
        };
        System.setSecurityManager(denyingSm);
        try {
            ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
            // The thread factory will attempt to configure the thread, causing a SecurityException.
            // The exception is wrapped in a RejectedExecutionException when the task is submitted.
            Callable<Void> task = () -> null;
            assertThrows(RejectedExecutionException.class, () -> executor.submit(task), "Thread configuration should be blocked by SecurityManager");
        } finally {
            System.setSecurityManager(originalSm);
        }
    }

//     @Test
//     // Only execute on JDK 21 or higher
//     @EnabledOnJre(JRE.JAVA_21)
//     void newScheduledExecutorService_virtualThreadCreationWhenSupported() {
//         // Run only when the runtime reports JDK 21 or higher.
//         Assumptions.assumeTrue(EnvUtil.isJDK21OrHigher(), "Test requires JDK 21 or higher");
//         // Mock EnvUtil to claim JDK21+ (already true on JDK21)
//         try (MockedStatic<EnvUtil> mockedEnv = mockStatic(EnvUtil.class)) {
//             mockedEnv.when(EnvUtil::isJDK21OrHigher).thenReturn(true);
//             ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
//             Future<Thread> future = ((ScheduledThreadPoolExecutor) executor).submit(Thread::currentThread);
//             Thread thread = assertDoesNotThrow(() -> future.get(5, TimeUnit.SECONDS));
//             // On JDK21, the thread should be virtual
//             assertTrue(thread.isVirtual(), "Thread should be a virtual thread when JDK21+ and reflective lookup succeeds");
//             assertTrue(thread.isDaemon(), "Virtual thread should also be daemon");
//             assertTrue(Pattern.matches("^logback-\\d+$", thread.getName()), "Thread name must follow the logback-<number> pattern");
//             executor.shutdownNow();
//         }
//     }

    @Test
    void newScheduledExecutorService_JDK21FlagTrue_reflectionFails_fallbackToDefaultFactory() {
        // Mock EnvUtil.isJDK21OrHigher() to true; on JDK <21 the reflective call will fail.
        try (MockedStatic<EnvUtil> mockedEnv = mockStatic(EnvUtil.class)) {
            mockedEnv.when(EnvUtil::isJDK21OrHigher).thenReturn(true);
            ScheduledExecutorService executor = ExecutorServiceUtil.newScheduledExecutorService();
            assertNotNull(executor);
            // Verify that the thread created is not virtual (since we are on pre‑JDK21)
            Future<Thread> future = ((ScheduledThreadPoolExecutor) executor).submit(Thread::currentThread);
            Thread thread = assertDoesNotThrow(() -> future.get(5, TimeUnit.SECONDS));
            assertFalse(thread.isVirtual(), "When reflection fails, the factory should fall back to default and produce a platform thread");
            assertTrue(thread.isDaemon(), "Thread must still be daemon");
            assertTrue(Pattern.matches("^logback-\\d+$", thread.getName()), "Thread name must follow the logback-<number> pattern");
        }
    }
}