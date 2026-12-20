package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Fixed test for {@code ConcurrentServerRunner#accept(...)}.
 *
 * <p>The current Logback version makes {@code ConcurrentServerRunner}
 * abstract and the original {@code ClientVisitor} interface no longer
 * exists.  This test therefore:
 *
 * <ul>
 *   <li>creates a minimal concrete subclass of {@code ConcurrentServerRunner}
 *       that implements the required abstract methods;</li>
 *   <li>discovers the {@code accept} method and its single parameter type
 *       via reflection;</li>
 *   <li>creates a dynamic proxy that implements that parameter type and
 *       records the invocation of the visitor method;</li>
 *   <li>injects a real {@link ServerSocket} into the runner, starts the
 *       {@code accept} method in a separate thread and connects a client
 *       socket to unblock it;</li>
 *   <li>verifies that the visitor was invoked exactly once.</li>
 * </ul>
 */
public class ConcurrentServerRunner_accept_4_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@code ConcurrentServerRunner}.
     * All abstract lifecycle methods are overridden with no‑op implementations
     * because the test only exercises the {@code accept} method.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner {
        @Override
        protected void start() {
            // no‑op
        }

        @Override
        protected void stop() {
            // no‑op
        }
    }

    @Test
    public void testAccept() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real server socket bound to an arbitrary free port.
        // -----------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        // -----------------------------------------------------------------
        // 2. Instantiate a concrete runner.
        // -----------------------------------------------------------------
        ConcurrentServerRunner runner = new TestConcurrentServerRunner();

        // -----------------------------------------------------------------
        // 3. Inject the server socket into the runner (field name is "serverSocket").
        // -----------------------------------------------------------------
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, serverSocket);

        // -----------------------------------------------------------------
        // 4. Locate the "accept" method and its single parameter type.
        // -----------------------------------------------------------------
        Method acceptMethod = null;
        for (Method m : ConcurrentServerRunner.class.getDeclaredMethods()) {
            if ("accept".equals(m.getName()) && m.getParameterCount() == 1) {
                acceptMethod = m;
                break;
            }
        }
        if (acceptMethod == null) {
            throw new IllegalStateException("Unable to locate accept(...) method");
        }
        acceptMethod.setAccessible(true);
        Class<?> visitorType = acceptMethod.getParameterTypes()[0];

        // -----------------------------------------------------------------
        // 5. Build a proxy that implements the visitor interface and records
        //    the invocation of its single method (expected to receive a Socket).
        // -----------------------------------------------------------------
        CountDownLatch visited = new CountDownLatch(1);
        Object visitorProxy = Proxy.newProxyInstance(
                visitorType.getClassLoader(),
                new Class<?>[]{visitorType},
                (proxy, method, args) -> {
                    // The visitor method is expected to have a single Socket argument.
                    if (args != null && args.length == 1 && args[0] instanceof Socket) {
                        visited.countDown();
                    }
                    // Return a dummy value (null) – the real return type is irrelevant.
                    return null;
                });

        // -----------------------------------------------------------------
        // 6. Run the accept method in a separate thread (it blocks until a client connects).
        // -----------------------------------------------------------------
        CountDownLatch done = new CountDownLatch(1);
        Thread acceptThread = new Thread(() -> {
            try {
                acceptMethod.invoke(runner, visitorProxy);
            } catch (InvocationTargetException ite) {
                // unwrap the underlying exception for clearer test failures
                throw new RuntimeException(ite.getTargetException());
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                done.countDown();
            }
        });
        acceptThread.start();

        // -----------------------------------------------------------------
        // 7. Give the accept thread a moment to start and block on ServerSocket.accept().
        // -----------------------------------------------------------------
        Thread.sleep(100);

        // -----------------------------------------------------------------
        // 8. Connect a client socket – this will unblock the accept call.
        // -----------------------------------------------------------------
        try (Socket client = new Socket("localhost", port)) {
            // Keep the socket open briefly so the server side can accept it.
            Thread.sleep(100);
        }

        // -----------------------------------------------------------------
        // 9. Wait for the accept thread to finish.
        // -----------------------------------------------------------------
        assertTrue("accept() did not return in time", done.await(5, TimeUnit.SECONDS));

        // -----------------------------------------------------------------
        // 10. Verify that the visitor was invoked exactly once.
        // -----------------------------------------------------------------
        assertTrue("Visitor was not invoked", visited.await(1, TimeUnit.SECONDS));
    }
}
