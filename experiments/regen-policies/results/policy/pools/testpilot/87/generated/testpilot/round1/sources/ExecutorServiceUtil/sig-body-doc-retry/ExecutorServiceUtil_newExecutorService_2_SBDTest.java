package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtil_newExecutorService_2_SBDTest {

    @Test
    public void testNewExecutorService() throws Exception {
        // Obtain the executor service from the utility class
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // Basic sanity checks
        assertThat("Executor must not be null", executor, is(notNullValue()));
        assertThat("Executor must be a ThreadPoolExecutor",
                executor, instanceOf(ThreadPoolExecutor.class));

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Verify that the executor is configured with the defaults used by Logback
        // (core pool size = number of available processors, max = Integer.MAX_VALUE,
        // keep‑alive = 60 seconds, unbounded queue)
        int expectedCorePoolSize = Runtime.getRuntime().availableProcessors();
        assertThat(tpe.getCorePoolSize(),
                is(equalTo(expectedCorePoolSize)));
        assertThat(tpe.getMaximumPoolSize(),
                is(equalTo(Integer.MAX_VALUE)));
        assertThat(tpe.getKeepAliveTime(TimeUnit.SECONDS),
                is(equalTo(60L)));

        // Submit a simple task and verify it executes correctly
        Callable<String> task = () -> "executed";
        Future<String> future = executor.submit(task);
        String result = future.get(5, TimeUnit.SECONDS);
        assertThat(result, is("executed"));

        // Clean up
        executor.shutdownNow();
        assertThat("Executor should terminate after shutdownNow",
                executor.awaitTermination(5, TimeUnit.SECONDS), is(true));
    }
}
