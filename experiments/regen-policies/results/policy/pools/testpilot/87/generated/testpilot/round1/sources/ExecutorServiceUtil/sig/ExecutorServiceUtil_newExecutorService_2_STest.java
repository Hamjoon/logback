package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_STest {

    /**
     * Verifies that {@link ExecutorServiceUtil#newExecutorService()} respects the
     * {@code logback.executorService} system property. When the property points to a
     * class with a public no‑arg constructor that implements {@link ExecutorService},
     * the method must return an instance of that class.
     */
    @Test
    public void testNewExecutorService() {
        // Preserve any existing value so we can restore it after the test.
        String original = System.getProperty(CoreConstants.EXECUTOR_SERVICE_CLASS);
        try {
            // Instruct the utility to use our dummy executor implementation.
            System.setProperty(CoreConstants.EXECUTOR_SERVICE_CLASS,
                    SimpleExecutor.class.getName());

            ExecutorService es = ExecutorServiceUtil.newExecutorService();

            // The returned executor must be an instance of the class we specified.
            assertNotNull("ExecutorService should not be null", es);
            assertTrue("ExecutorService should be an instance of SimpleExecutor",
                    es instanceof SimpleExecutor);
        } finally {
            // Restore the original system property (or clear it if it was not set).
            if (original != null) {
                System.setProperty(CoreConstants.EXECUTOR_SERVICE_CLASS, original);
            } else {
                System.clearProperty(CoreConstants.EXECUTOR_SERVICE_CLASS);
            }
        }
    }

    /**
     * Minimal {@link ExecutorService} implementation used only for the purpose of
     * this test. It extends {@link ForkJoinPool} because {@code ForkJoinPool}
     * already implements {@link ExecutorService} and provides a public no‑arg
     * constructor, satisfying the reflective instantiation performed by
     * {@code ExecutorServiceUtil}.
     */
    public static class SimpleExecutor extends ForkJoinPool {
        // No additional behaviour is required for the test.
    }
}
