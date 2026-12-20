package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.SynchronousQueue;

/**
 * Tests for {@link ExecutorServiceUtil#newExecutorService()}.
 */
public class ExecutorServiceUtil_newExecutorService_2_STest {

    /**
     * Verifies that {@code newExecutorService()} returns a daemon thread pool when no
     * system property is set, and that it respects the {@code logback.executorService}
     * property when it points to a concrete {@link ExecutorService} implementation
     * with a public no‑arg constructor.
     */
    @Test
    public void testNewExecutorService() throws Exception {
        // Use the constant defined in {@link ExecutorServiceUtil} (the property name is
        // "logback.executorService").
        final String propName = ExecutorServiceUtil.EXECUTOR_SERVICE_CLASS;
        final String original = System.getProperty(propName);

        try {
            // -----------------------------------------------------------------
            // 1. Default behaviour – no system property set.
            // -----------------------------------------------------------------
            System.clearProperty(propName);
            ExecutorService defaultEs = ExecutorServiceUtil.newExecutorService();

            // Submit a task that reports whether the executing thread is a daemon.
            Future<Boolean> daemonFuture = defaultEs.submit(new Callable<Boolean>() {
                @Override
                public Boolean call() {
                    return Thread.currentThread().isDaemon();
                }
            });
            assertTrue("Threads created by the default executor must be daemon",
                    daemonFuture.get());

            defaultEs.shutdownNow();

            // -----------------------------------------------------------------
            // 2. Custom executor via system property.
            // -----------------------------------------------------------------
            System.setProperty(propName, TestExecutor.class.getName());
            ExecutorService customEs = ExecutorServiceUtil.newExecutorService();

            // The returned executor must be an instance of our custom class.
            assertThat(customEs, Matchers.instanceOf(TestExecutor.class));

            // Clean up the custom executor.
            customEs.shutdownNow();

        } finally {
            // Restore original system property state to avoid side‑effects.
            if (original != null) {
                System.setProperty(propName, original);
            } else {
                System.clearProperty(propName);
            }
        }
    }

    /**
     * Simple {@link ExecutorService} implementation with a public no‑arg constructor.
     * It extends {@link ThreadPoolExecutor} using the same configuration as the
     * cached thread pool used by Logback when no custom executor is supplied.
     */
    public static class TestExecutor extends ThreadPoolExecutor {
        public TestExecutor() {
            super(0,
                  Integer.MAX_VALUE,
                  60L,
                  TimeUnit.SECONDS,
                  new SynchronousQueue<Runnable>(),
                  Executors.defaultThreadFactory());
        }
    }
}
