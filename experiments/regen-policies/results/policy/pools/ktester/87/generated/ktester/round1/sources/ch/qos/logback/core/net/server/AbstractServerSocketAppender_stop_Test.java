package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.concurrent.Executor;
import javax.net.ServerSocketFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.mockito.Mockito;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_stop_Test {

    private MockContext context;

//     private MockServerRunner<RemoteReceiverClient> runner;

//     private MockServerListener<RemoteReceiverClient> listener;

    private ServerSocket serverSocket;

    private InstrumentedServerSocketAppenderBase appender;

    /**
     * Simple {@link ContextBase} that records the last {@link Status}.
     */
    static class MockContext extends ContextBase {

        private Status lastStatus;

        // ContextBase already defines addStatus(Status), but we keep a
        // method that records the status for later verification.
//         @Override
//         public void addStatus(Status status) {
//             super.addStatus(status);
//             this.lastStatus = status;
//         }

        Status getLastStatus() {
            return lastStatus;
        }
    }

    /**
     * No‑op {@link ServerListener}.
     */
//     static class MockServerListener implements ServerListener<RemoteReceiverClient> {

//         @Override
//         public void onAccept(RemoteReceiverClient client) {
//             // no‑op
//         }

//         @Override
//         public void onException(Throwable t) {
//             // no‑op
//         }

//         @Override
//         public void onClose() {
//             // no‑op
//         }

        @Override
        public void close() {
            // no‑op
        }

        // ServerListener extends ClientVisitor, which defines acceptClient().
//         @Override
//         public void acceptClient(RemoteReceiverClient client) {
//             // delegate to onAccept for compatibility
//             onAccept(client);
//         }
    }

    /**
     * Very small {@link ServerRunner} implementation used to verify that the
     * appender interacts with the runner correctly.
     */
//     static class MockServerRunner implements ServerRunner<RemoteReceiverClient> {

        private boolean running = false;

        private boolean contextInjected = false;

        private int startCount = 0;

        private int stopCount = 0;

        private IOException stopException = null;

        @Override
        public void setContext(Context context) {
            this.contextInjected = true;
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }

//         @Override
//         public void start(ServerListener<RemoteReceiverClient> listener, Executor executor) throws IOException {
//             this.startCount++;
//             this.running = true;
//         }

        @Override
        public void stop() throws IOException {
            this.stopCount++;
            if (stopException != null) {
                throw stopException;
            }
            this.running = false;
        }

        @Override
        public boolean isRunning() {
            return running;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> clientVisitor) {
            // No‑op for this test harness
        }

        boolean isContextInjected() {
            return contextInjected;
        }

        int getStartCount() {
            return startCount;
        }

        int getStopCount() {
            return stopCount;
        }

        void setStopException(IOException e) {
            this.stopException = e;
        }
    }

    /**
     * Utility that creates a free‑port {@link ServerSocket}.
     */
    static class ServerSocketUtil {

        static ServerSocket createServerSocket() throws IOException {
            return new ServerSocket(0);
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * used solely for exercising the {@code stop()} logic.
     */
    private static class InstrumentedServerSocketAppenderBase extends AbstractServerSocketAppender<Object> {

        private final ServerSocket serverSocket;

        private final ServerListener<RemoteReceiverClient> listener;

        private final ServerRunner<RemoteReceiverClient> runner;

        private ServerListener<RemoteReceiverClient> lastListener;

        InstrumentedServerSocketAppenderBase(ServerSocket serverSocket, ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            this.serverSocket = serverSocket;
            this.listener = listener;
            this.runner = runner;
        }

        @Override
        protected void append(Object event) {
            // No‑op – not needed for stop() testing
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Record the listener that was handed to the runner for verification
            this.lastListener = listener;
            return listener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            // Return the pre‑configured runner (mock or real)
            return runner;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not required for the stop() tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op
        }

        @Override
        protected java.net.InetAddress getInetAddress() throws UnknownHostException {
            // Default to loopback for simplicity
            return java.net.InetAddress.getLoopbackAddress();
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            // Use the default factory; the actual socket is supplied via constructor
            return ServerSocketFactory.getDefault();
        }

        ServerListener<RemoteReceiverClient> getLastListener() {
            return lastListener;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        context = new MockContext();
        runner = new MockServerRunner();
        listener = new MockServerListener();
        serverSocket = ServerSocketUtil.createServerSocket();
        appender = new InstrumentedServerSocketAppenderBase(serverSocket, listener, runner);
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Test
    void testStartStop() throws Exception {
        appender.start();
        assertTrue(runner.isContextInjected(), "Context should be injected into runner");
        assertTrue(runner.isRunning(), "Runner should be running after start");
        assertSame(listener, appender.getLastListener(), "Listener supplied to appender must be used");
        appender.stop();
        assertFalse(runner.isRunning(), "Runner should be stopped after stop");
    }

    @Test
    void testStartWhenAlreadyStarted() throws Exception {
        appender.start();
        // second start should be ignored
        appender.start();
        assertEquals(1, runner.getStartCount(), "Runner start should be invoked only once");
    }

    @Test
    void testStopThrowsException() throws Exception {
        appender.start();
        assertTrue(appender.isStarted(), "Appender must be started before invoking stop");
        IOException ex = new IOException("test exception");
        // make the mock runner throw on stop
        runner.setStopException(ex);
        appender.stop();
        // Verify that the error was recorded in the context
        Status status = context.getLastStatus();
        assertNotNull(status, "An error status should be recorded");
        assertTrue(status instanceof ErrorStatus, "Status should be of type ErrorStatus");
        assertTrue(status.getMessage().contains(ex.getMessage()), "Error message must contain the exception message");
        assertSame(ex, status.getThrowable(), "Throwable attached to status must be the original exception");
    }

    @Test
    void testStopWhenNotStarted() throws Exception {
        // stop without a prior start – runner should never be started
        appender.stop();
        assertEquals(0, runner.getStartCount(), "Runner must not be started when appender was never started");
        assertEquals(0, runner.getStopCount(), "Runner.stop() must not be invoked when appender was never started");
        assertNull(context.getLastStatus(), "No status should be recorded when stop() is a no‑op");
    }

    /**
     * Same scenario as {@code testStopWhenNotStarted} but using a Mockito mock
     * for {@link ServerRunner}. This shows that no interaction with the mock
     * occurs when the appender has not been started.
     */
    @Test
    void testStopWhenNotStarted_withMockitoMock() throws Exception {
        @SuppressWarnings("unchecked")
        ServerRunner<RemoteReceiverClient> mockRunner = Mockito.mock(ServerRunner.class);
        InstrumentedServerSocketAppenderBase appenderWithMock = new InstrumentedServerSocketAppenderBase(serverSocket, listener, mockRunner);
        appenderWithMock.setContext(context);
        appenderWithMock.stop();
        Mockito.verifyNoInteractions(mockRunner);
        assertNull(context.getLastStatus(), "No status should be recorded when stop() is a no‑op");
    }

    /**
     * Same scenario as {@code testStopThrowsException} but using a Mockito mock
     * that throws an {@link IOException} when {@code stop()} is called.
     */
    @Test
    void testStopThrowsException_withMockitoMock() throws Exception {
        @SuppressWarnings("unchecked")
        ServerRunner<RemoteReceiverClient> mockRunner = Mockito.mock(ServerRunner.class);
        IOException ioEx = new IOException("mocked IOException");
        Mockito.doThrow(ioEx).when(mockRunner).stop();
        InstrumentedServerSocketAppenderBase appenderWithMock = new InstrumentedServerSocketAppenderBase(serverSocket, listener, mockRunner);
        appenderWithMock.setContext(context);
        // sets isStarted() true
        appenderWithMock.start();
        appenderWithMock.stop();
        Status status = context.getLastStatus();
        assertNotNull(status, "An error status should be recorded");
        assertTrue(status instanceof ErrorStatus, "Status should be of type ErrorStatus");
        assertTrue(status.getMessage().contains(ioEx.getMessage()), "Error message must contain the exception message");
        assertSame(ioEx, status.getThrowable(), "Throwable attached to status must be the original exception");
        Mockito.verify(mockRunner).stop();
    }
}