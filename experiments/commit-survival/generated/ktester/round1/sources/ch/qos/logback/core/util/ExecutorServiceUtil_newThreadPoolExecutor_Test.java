package ch.qos.logback.core.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.Executors;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newThreadPoolExecutor_Test {

    /**
     * Verifies that {@link ExecutorServiceUtil#newThreadPoolExecutor()} returns a
     * {@link ThreadPoolExecutor} that is configured with the constants defined in
     * {@link CoreConstants} and that the custom {@link ThreadFactory} creates daemon
     * threads whose names start with {@code "logback-"}.
     */
//     @Test
//     void newThreadPoolExecutor_returnsConfiguredExecutor() {
//         ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
//         try {
//             // core and maximum pool sizes
//             assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize(), "core pool size should match CoreConstants.CORE_POOL_SIZE");
//             assertEquals(CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize(), "maximum pool size should match CoreConstants.MAX_POOL_SIZE");
//             // keep‑alive time (the implementation uses 0 ms)
//             assertEquals(0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS), "keep‑alive time should be 0 ms");
//             // thread factory creates daemon threads with the expected naming pattern
//             ThreadFactory threadFactory = executor.getThreadFactory();
//             Thread thread = threadFactory.newThread(() -> {
//             });
//             assertTrue(thread.isDaemon(), "threads created by the factory must be daemon");
//             assertTrue(thread.getName().startsWith("logback-"), "thread name should start with the prefix 'logback-'");
//         } finally {
//             // ensure the executor is terminated to avoid thread leakage in the test run
//             executor.shutdownNow();
//         }
//     }

    /**
     * Simulates a JDK‑21+ environment where {@code Thread.ofVirtual()} exists and the
     * reflective calls succeed.  Because the static initializer of
     * {@code ExecutorServiceUtil} has already run, we replace the
     * {@code THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE} field with a mock
     * virtual‑thread factory using reflection.
     */
//     @Test
//     void newThreadPoolExecutor_usesVirtualThreadFactory_whenAvailable() throws Exception {
//         // Preserve the original factory so we can restore it after the test
//         Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
//         factoryField.setAccessible(true);
//         ThreadFactory originalFactory = (ThreadFactory) factoryField.get(null);
//         // Create a simple factory that mimics a virtual‑thread factory
//         ThreadFactory virtualFactory = r -> {
//             Thread t = new Thread(r);
//             t.setDaemon(true);
//             t.setName("logback-1");
//             return t;
//         };
//         // Use a VarHandle to bypass the final modifier (JDK 9+ compatible)
//         VarHandle vh = MethodHandles.privateLookupIn(ExecutorServiceUtil.class, MethodHandles.lookup()).findStaticVarHandle(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE", ThreadFactory.class);
//         vh.set(virtualFactory);
//         ThreadPoolExecutor executor = null;
//         try {
//             executor = ExecutorServiceUtil.newThreadPoolExecutor();
//             // Verify executor configuration is unchanged
//             assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize(), "core pool size should match CoreConstants.CORE_POOL_SIZE");
//             assertEquals(CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize(), "maximum pool size should match CoreConstants.MAX_POOL_SIZE");
//             assertEquals(0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS), "keep‑alive time should be 0 ms");
//             // Verify that the thread factory we injected is actually used
//             ThreadFactory tf = executor.getThreadFactory();
//             assertSame(virtualFactory, tf, "executor should use the virtual thread factory");
//             Thread thread = tf.newThread(() -> {
//             });
//             assertTrue(thread.isDaemon(), "virtual thread must be daemon");
//             assertTrue(thread.getName().startsWith("logback-"), "virtual thread name should start with 'logback-'");
//         } finally {
//             if (executor != null) {
//                 executor.shutdownNow();
//             }
//             // Restore the original factory to avoid side‑effects on other tests
//             vh.set(originalFactory);
//         }
//     }

    /**
     * Simulates a failure during the reflective creation of a virtual‑thread factory
     * (e.g., {@code NoSuchMethodException}).  The static initializer should fall back
     * to the default thread factory.  We achieve this by forcing the factory field to
     * contain the default factory explicitly.
     */
//     @Test
//     void newThreadPoolExecutor_fallsBackToDefaultFactory_whenReflectionFails() throws Exception {
//         // Preserve original factory
//         Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
//         factoryField.setAccessible(true);
//         ThreadFactory originalFactory = (ThreadFactory) factoryField.get(null);
//         // Force the field to hold the default factory (as EnvUtil would cause a fallback)
//         ThreadFactory defaultFactory = Executors.defaultThreadFactory();
//         // Replace the final static field using VarHandle
//         VarHandle vh = MethodHandles.privateLookupIn(ExecutorServiceUtil.class, MethodHandles.lookup()).findStaticVarHandle(ExecutorServiceUtil.class, "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE", ThreadFactory.class);
//         vh.set(defaultFactory);
//         ThreadPoolExecutor executor = null;
//         try {
//             executor = ExecutorServiceUtil.newThreadPoolExecutor();
//             // Verify configuration stays the same
//             assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize(), "core pool size should match CoreConstants.CORE_POOL_SIZE");
//             assertEquals(CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize(), "maximum pool size should match CoreConstants.MAX_POOL_SIZE");
//             assertEquals(0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS), "keep‑alive time should be 0 ms");
//             // Verify that the default factory is used
//             ThreadFactory tf = executor.getThreadFactory();
//             assertEquals(defaultFactory.getClass(), tf.getClass(), "executor should use the default thread factory after reflection failure");
//             Thread thread = tf.newThread(() -> {
//             });
//             assertTrue(thread.isDaemon(), "default thread must be daemon");
//             assertTrue(thread.getName().startsWith("logback-"), "default thread name should start with 'logback-'");
//         } finally {
//             if (executor != null) {
//                 executor.shutdownNow();
//             }
//             // Restore original factory
//             vh.set(originalFactory);
//         }
//     }

    /**
     * Ensures that shutting down an executor obtained via
     * {@link ExecutorServiceUtil#newThreadPoolExecutor()} does not affect subsequent
     * creations.  The new executor must have the original configuration.
     */
//     @Test
//     void shutdownDoesNotAffectSubsequentExecutors() {
//         // First executor
//         ThreadPoolExecutor first = ExecutorServiceUtil.newThreadPoolExecutor();
//         // Shut it down using the utility method
//         ExecutorServiceUtil.shutdown(first);
//         // Create a second executor after the shutdown
//         ThreadPoolExecutor second = ExecutorServiceUtil.newThreadPoolExecutor();
//         try {
//             // Verify that the second executor is fresh and correctly configured
//             assertEquals(CoreConstants.CORE_POOL_SIZE, second.getCorePoolSize(), "second executor core pool size should match CoreConstants.CORE_POOL_SIZE");
//             assertEquals(CoreConstants.MAX_POOL_SIZE, second.getMaximumPoolSize(), "second executor max pool size should match CoreConstants.MAX_POOL_SIZE");
//             assertEquals(0L, second.getKeepAliveTime(TimeUnit.MILLISECONDS), "second executor keep‑alive time should be 0 ms");
//             ThreadFactory tf = second.getThreadFactory();
//             Thread thread = tf.newThread(() -> {
//             });
//             assertTrue(thread.isDaemon(), "threads from second executor must be daemon");
//             assertTrue(thread.getName().startsWith("logback-"), "thread name from second executor should start with 'logback-'");
//         } finally {
//             // Clean up both executors in case the first was not fully terminated
//             first.shutdownNow();
//             second.shutdownNow();
//         }
//     }
}