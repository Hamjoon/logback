package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws InterruptedException, ExecutionException {
        // Obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Executor must not be null", executor);

        // Submit a simple task and verify it runs correctly
        Callable<String> task = () -> "logback-test";
        Future<String> future = executor.submit(task);
        assertEquals("Task should return the expected string", "logback-test", future.get());

        // Shut the executor down and verify the shutdown state
        executor.shutdown();
        assertTrue("Executor should be shut down after calling shutdown()", executor.isShutdown());

        // Await termination to ensure clean exit (timeout is generous for any implementation)
        boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
        assertTrue("Executor should terminate within the timeout", terminated);
    }
}
