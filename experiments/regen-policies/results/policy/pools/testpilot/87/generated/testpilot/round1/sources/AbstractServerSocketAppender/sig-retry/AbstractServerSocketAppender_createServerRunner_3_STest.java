package ch.qos.logback.core.net.server;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Executor;

/**
 * Tests the protected {@code createServerRunner} method of
 * {@link AbstractServerSocketAppender}.
 *
 * The test creates a concrete subclass that exposes the protected method,
 * supplies a mock {@link ServerListener} and a simple {@link Executor},
 * and then verifies (via reflection) that the returned {@code ServerRunner}
 * holds the exact listener and executor that were passed in.
 */
public class AbstractServerSocketAppender_createServerRunner_3_STest {

    @Test
    public void testCreateServerRunner() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock listener that would be used by the server runner
        ServerListener<RemoteReceiverClient> mockListener =
                Mockito.mock(ServerListener.class);

        // a very small executor that just captures the Runnable it receives
        final Runnable[] capturedRunnable = new Runnable[1];
        Executor capturingExecutor = new Executor() {
            @Override
            public void execute(Runnable command) {
                capturedRunnable[0] = command;
            }
        };

        // concrete appender that exposes the protected method
        TestAppender appender = new TestAppender();

        // ----- act -----------------------------------------------------------
        // the protected method returns a ServerRunner which implements Runnable
        Runnable runner = appender.createRunner(mockListener, capturingExecutor);

        // ----- assert --------------------------------------------------------
        assertNotNull("createServerRunner should not return null", runner);

        // Verify that the runner keeps a reference to the supplied listener
        Field listenerField = runner.getClass().getDeclaredField("listener");
        listenerField.setAccessible(true);
        Object listenerInRunner = listenerField.get(runner);
        assertSame("ServerRunner must retain the supplied listener",
                mockListener, listenerInRunner);

        // Verify that the runner keeps a reference to the supplied executor
        Field executorField = runner.getClass().getDeclaredField("executor");
        executorField.setAccessible(true);
        Object executorInRunner = executorField.get(runner);
        assertSame("ServerRunner must retain the supplied executor",
                capturingExecutor, executorInRunner);

        // Additionally, ensure that the runner can be handed to the executor
        // without throwing an exception (the executor just captures it).
        capturingExecutor.execute(runner);
        assertSame("Executor should have received the same runner instance",
                runner, capturedRunnable[0]);
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender}
     * that implements the abstract methods and exposes the protected
     * {@code createServerRunner} method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected Class<? extends RemoteReceiverClient> getRemoteReceiverClientClass() {
            // For the purpose of this test any concrete class works.
            return RemoteReceiverClient.class;
        }

        @Override
        protected RemoteReceiverClient buildReceiver(Socket socket) {
            // Not needed for this test.
            return null;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Simple no‑op transformer – the actual transformation is irrelevant for this test.
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return new byte[0];
                }
            };
        }

        /**
         * Public wrapper that simply forwards to the protected method
         * we want to test.
         */
        public Runnable createRunner(
                ServerListener<RemoteReceiverClient> listener,
                Executor executor) {
            return super.createServerRunner(listener, executor);
        }
    }
}
