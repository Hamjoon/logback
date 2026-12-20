package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_STest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // Obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

        // Basic non‑null check
        assertThat(executor, is(notNullValue()));

        // It must be a ThreadPoolExecutor
        assertThat(executor, instanceOf(ThreadPoolExecutor.class));
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Core pool size should be 0 (no pre‑started threads)
        assertThat(tpe.getCorePoolSize(), is(0));

        // Maximum pool size must match the constant defined by ExecutorServiceUtil
        assertThat(tpe.getMaximumPoolSize(), is(ExecutorServiceUtil.ALTERNATE_THREAD_POOL_SIZE));

        // Keep‑alive time (in seconds) must match the constant defined by ExecutorServiceUtil
        long keepAlive = tpe.getKeepAliveTime(TimeUnit.SECONDS);
        assertThat(keepAlive, is(ExecutorServiceUtil.ALTERNATE_THREAD_POOL_KEEP_ALIVE_TIME));

        // The work queue used by the alternate pool is a SynchronousQueue
        assertThat(tpe.getQueue(), instanceOf(SynchronousQueue.class));

        // Submit a simple task and ensure it runs
        final boolean[] ran = {false};
        executor.submit(() -> ran[0] = true).get(2, TimeUnit.SECONDS);
        assertThat(ran[0], is(true));

        // Shut down and verify termination
        executor.shutdown();
        boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
        assertThat("Executor should terminate after shutdown", terminated, is(true));
    }
}
