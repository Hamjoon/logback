package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link ConcurrentServerRunner#run()}.
 *
 * The original test failed because {@code ConcurrentServerRunner} is abstract
 * and its inner types {@code ServerThreadFactory} and {@code ServerThread}
 * are package‑private.  This version uses reflection and a dynamic proxy to
 * provide a concrete {@code ServerThreadFactory} implementation and a
 * {@code ServerThread} spy that records when it is started.
 */
public class ConcurrentServerRunner_run_5_SDTest {

    @Test
    public void testRun() throws Exception {
        /* -------------------------------------------------------------
         * 1. Find a free port that we can safely bind the server to.
         * ------------------------------------------------------------- */
        int port;
        try (ServerSocket ss = new ServerSocket(0)) {
            port = ss.getLocalPort();
        }

        /* -------------------------------------------------------------
         * 2. Load the package‑private inner types via reflection.
         * ------------------------------------------------------------- */
        Class<?> runnerClass = ConcurrentServerRunner.class;
        Class<?> factoryInterface = Class.forName(
                "ch.qos.logback.core.net.server.ConcurrentServerRunner$ServerThreadFactory");
        Class<?> serverThreadClass = Class.forName(
                "ch.qos.logback.core.net.server.ConcurrentServerRunner$ServerThread");

        /* -------------------------------------------------------------
         * 3. Latches to observe the interactions.
         * ------------------------------------------------------------- */
        CountDownLatch factoryCalled = new CountDownLatch(1);
        CountDownLatch threadStarted = new CountDownLatch(1);

        /* -------------------------------------------------------------
         * 4. Create a spy of a real ServerThread instance.
         *    The concrete ServerThread class has a constructor that accepts a
         *    {@link Socket}.  Passing {@code null} is acceptable for the test
         *    because the thread never uses the socket – we only care about the
         *    {@code run()} method being invoked.
         * ------------------------------------------------------------- */
        Constructor<?> threadCtor = serverThreadClass.getDeclaredConstructor(Socket.class);
        threadCtor.setAccessible(true);
        Object realThread = threadCtor.newInstance((Socket) null);
        Object threadSpy = Mockito.spy(realThread);

        // When the thread's run() method is executed, count down the latch.
        Mockito.doAnswer(invocation -> {
            threadStarted.countDown();   // signal that the thread was started
            return null;
        }).when(threadSpy).run();

        /* -------------------------------------------------------------
         * 5. Build a dynamic proxy that implements ServerThreadFactory.
         *    The proxy records that the factory was invoked and returns the
         *    spied ServerThread.
         * ------------------------------------------------------------- */
        Object factoryProxy = Proxy.newProxyInstance(
                factoryInterface.getClassLoader(),
                new Class[]{factoryInterface},
                (proxy, method, args) -> {
                    if ("makeServerThread".equals(method.getName())) {
                        factoryCalled.countDown();   // factory was used
                        return threadSpy;
                    }
                    // No other methods are expected; return default value.
                    return null;
                });

        /* -------------------------------------------------------------
         * 6. Instantiate a concrete runner via reflection.
         *    The constructor signature is:
         *    (int port, ServerThreadFactory factory, int backlog, boolean reuseAddress)
         * ------------------------------------------------------------- */
        Constructor<?> runnerCtor = runnerClass.getDeclaredConstructor(
                int.class, factoryInterface, int.class, boolean.class);
        runnerCtor.setAccessible(true);
        Object runner = runnerCtor.newInstance(port, factoryProxy, 0, false);

        /* -------------------------------------------------------------
         * 7. Run the runner in its own thread.
         * ------------------------------------------------------------- */
        Thread runnerThread = new Thread(() -> {
            try {
                ((Runnable) runner).run();
            } catch (Throwable t) {
                // Propagate any unexpected exception to the test thread.
                throw new RuntimeException(t);
            }
        }, "ConcurrentServerRunner-test-thread");
        runnerThread.start();

        // Give the server a moment to bind and start listening.
        Thread.sleep(200);

        /* -------------------------------------------------------------
         * 8. Open a client socket – this should trigger the accept loop,
         *    causing the factory to be called and the server thread to start.
         * ------------------------------------------------------------- */
        try (Socket client = new Socket("localhost", port)) {
            // No payload needed.
        }

        /* -------------------------------------------------------------
         * 9. Verify that the factory and the thread were exercised.
         * ------------------------------------------------------------- */
        assertTrue("Factory should have been called",
                factoryCalled.await(2, TimeUnit.SECONDS));
        assertTrue("Server thread should have been started (run() invoked)",
                threadStarted.await(2, TimeUnit.SECONDS));

        /* -------------------------------------------------------------
         * 10. Shut the runner down cleanly.
         * ------------------------------------------------------------- */
        runnerThread.interrupt();          // cause the accept loop to exit
        runnerThread.join(2000);           // wait for termination
    }
}
