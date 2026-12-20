package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ExecutorServiceUtil_newExecutorService_2_SDTest {

    @Test
    public void testNewExecutorService() throws Exception {
        ExecutorService executor = null;
        try {
            // obtain the executor
            executor = ExecutorServiceUtil.newExecutorService();
            assertNotNull("ExecutorService should not be null", executor);
            assertTrue("ExecutorService should be a ThreadPoolExecutor",
                    executor instanceof ThreadPoolExecutor);

            ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

            // verify that the thread factory creates daemon threads
            Future<Boolean> daemonCheck = tpe.submit(() -> Thread.currentThread().isDaemon());
            assertTrue("Threads created by the executor must be daemon threads", daemonCheck.get());

            // submit a simple task and verify execution
            Future<String> future = tpe.submit(() -> "logback");
            assertEquals("logback", future.get(2, TimeUnit.SECONDS));

        } finally {
            if (executor != null) {
                executor.shutdownNow();
                assertTrue("Executor should terminate after shutdownNow",
                        executor.awaitTermination(5, TimeUnit.SECONDS));
            }
        }
    }
}
