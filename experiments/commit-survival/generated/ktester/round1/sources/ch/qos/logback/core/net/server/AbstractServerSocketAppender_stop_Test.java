package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.Collections;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import javax.net.ServerSocketFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusListener;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_stop_Test {

//     private MockContext context;

    private ServerSocket mockServerSocket;

    private ServerListener<RemoteReceiverClient> mockListener;

    private ServerRunner<RemoteReceiverClient> mockRunner;

    private TestAppender appender;

    /**
     * Simple mock implementation of {@link Context} used only by the tests.
     */
//     private static class SimpleMockContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();

        private final java.util.List<Status> statusList = new java.util.ArrayList<>();

        @Override
        public String getName() {
            return "SimpleMockContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

//         @Override
//         public void addStatus(Status status) {
//             statusList.add(status);
//         }

//         @Override
//         public void addInfo(String msg) {
//             addStatus(new ch.qos.logback.core.status.InfoStatus(msg, this));
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//             addStatus(new ch.qos.logback.core.status.InfoStatus(msg, this, ex));
//         }

//         @Override
//         public void addWarn(String msg) {
//             addStatus(new ch.qos.logback.core.status.WarnStatus(msg, this));
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//             addStatus(new ch.qos.logback.core.status.WarnStatus(msg, this, ex));
//         }

//         @Override
//         public void addError(String msg) {
//             addStatus(new ErrorStatus(msg, this));
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//             addStatus(new ErrorStatus(msg, this, ex));
//         }

//         @Override
//         public void addStatusListener(StatusListener sl) {
//             // not needed for the tests
//         }

//         @Override
//         public void removeStatusListener(StatusListener sl) {
//             // not needed for the tests
//         }

//         @Override
//         public java.util.List<Status> getCopyOfStatusList() {
//             return Collections.unmodifiableList(statusList);
//         }

//         @Override
//         public void reset() {
//             statusList.clear();
//             objectMap.clear();
//         }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent event) {
            // no‑op for the tests
        }

        /**
         * Returns the most recent {@link Status} added to the context.
         */
        Status getLastStatus() {
            if (statusList.isEmpty()) {
                return null;
            }
            return statusList.get(statusList.size() - 1);
        }
    }

    /* --------------------------------------------------------------------- */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocket serverSocket;

        private final ServerListener<RemoteReceiverClient> listener;

        private final ServerRunner<RemoteReceiverClient> runner;

        TestAppender(ServerSocket serverSocket, ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            this.serverSocket = serverSocket;
            this.listener = listener;
            this.runner = runner;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // ignore the supplied socket – we already have a mock listener
            return listener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            // ignore the executor – we already have a mock runner
            return runner;
        }

        @Override
        protected InetAddress getInetAddress() throws UnknownHostException {
            // not needed for the stop tests
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            // Return a factory that simply returns the injected mock server socket
            return new ServerSocketFactory() {

                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                    return serverSocket;
                }

                @Override
                public ServerSocket createServerSocket(int port) throws IOException {
                    return serverSocket;
                }

                @Override
                public ServerSocket createServerSocket() throws IOException {
                    return serverSocket;
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                    return serverSocket;
                }
            };
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not required for stop()
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        // expose the listener for possible extra assertions
        ServerListener<RemoteReceiverClient> getLastListener() {
            return listener;
        }
    }

    /* --------------------------------------------------------------------- */
    private static class RuntimeExceptionSuperStopAppender extends TestAppender {

        RuntimeExceptionSuperStopAppender(ServerSocket ss, ServerListener<RemoteReceiverClient> l, ServerRunner<RemoteReceiverClient> r) {
            super(ss, l, r);
        }

//         @Override
//         protected void stopInternal() {
//             throw new RuntimeException("super.stop() runtime failure");
//         }
    }

    /* --------------------------------------------------------------------- */
    private static class ErrorSuperStopAppender extends TestAppender {

        ErrorSuperStopAppender(ServerSocket ss, ServerListener<RemoteReceiverClient> l, ServerRunner<RemoteReceiverClient> r) {
            super(ss, l, r);
        }

//         @Override
//         protected void stopInternal() {
//             throw new AssertionError("super.stop() error");
//         }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        context = new SimpleMockContext();
        mockServerSocket = Mockito.mock(ServerSocket.class);
        mockListener = Mockito.mock(ServerListener.class);
        mockRunner = Mockito.mock(ServerRunner.class);
        // no need to stub start(); the mock will do nothing by default
        appender = new TestAppender(mockServerSocket, mockListener, mockRunner);
        appender.setContext(context);
    }

    @Test
    void stopWhenStartedShouldShutDownRunner() throws Exception {
        // given
        // creates the runner and marks the appender as started
        appender.start();
        // when
        appender.stop();
        // then
        Mockito.verify(mockRunner, Mockito.times(1)).stop();
        Assertions.assertFalse(appender.isStarted(), "Appender should no longer be marked as started after stop()");
    }

    @Test
    void stopWhenNotStartedShouldDoNothing() throws Exception {
        // given – appender has never been started
        // when
        appender.stop();
        // then
        Mockito.verify(mockRunner, Mockito.never()).stop();
        Assertions.assertEquals(0, Mockito.mockingDetails(mockRunner).getInvocations().size(), "No runner interactions should have occurred");
    }

    @Test
    void stopWhenRunnerThrowsIOExceptionShouldRecordErrorStatus() throws Exception {
        // given
        IOException ioException = new IOException("test exception");
        Mockito.doThrow(ioException).when(mockRunner).stop();
        // appender becomes started and holds the mock runner
        appender.start();
        // when
        appender.stop();
        // then
        Mockito.verify(mockRunner, Mockito.times(1)).stop();
        Status status = ((SimpleMockContext) context).getLastStatus();
        Assertions.assertNotNull(status, "An error status should have been recorded");
        Assertions.assertTrue(status instanceof ErrorStatus, "Recorded status should be an ErrorStatus");
        Assertions.assertTrue(status.getMessage().contains(ioException.getMessage()), "Error message should contain the exception message");
        Assertions.assertSame(ioException, status.getThrowable(), "The throwable attached to the status should be the original exception");
        // because super.stop() was not reached, the appender stays started
        Assertions.assertTrue(appender.isStarted(), "Appender should remain started when runner.stop() throws IOException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenRunnerThrowsRuntimeExceptionShouldPropagate() throws Exception {
        // given
        RuntimeException runtimeEx = new RuntimeException("boom");
        Mockito.doThrow(runtimeEx).when(mockRunner).stop();
        appender.start();
        // when / then
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> appender.stop(), "RuntimeException from runner.stop() should propagate");
        Assertions.assertSame(runtimeEx, thrown, "Propagated exception should be the original one");
        Mockito.verify(mockRunner, Mockito.times(1)).stop();
        Assertions.assertTrue(appender.isStarted(), "Appender should stay started because super.stop() was never reached");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenRunnerIsNullShouldThrowNullPointerException() throws Exception {
        // given: start the appender so that isStarted() == true
        appender.start();
        // use reflection to null‑out the private 'runner' field
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, null);
        // when / then
        Assertions.assertThrows(NullPointerException.class, () -> appender.stop(), "Calling stop() with a null runner should throw NPE");
        // no interaction with the mock runner (it is no longer referenced)
        Mockito.verifyNoInteractions(mockRunner);
        Assertions.assertTrue(appender.isStarted(), "Appender should remain started after NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenSuperStopThrowsRuntimeExceptionShouldPropagate() throws Exception {
        // given a special appender whose stopInternal() throws RuntimeException
        RuntimeExceptionSuperStopAppender specialAppender = new RuntimeExceptionSuperStopAppender(mockServerSocket, mockListener, mockRunner);
        specialAppender.setContext(context);
        specialAppender.start();
        // when / then
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, specialAppender::stop, "RuntimeException from super.stop() should propagate");
        Assertions.assertEquals("super.stop() runtime failure", thrown.getMessage());
        // runner.stop() must have been invoked before the exception bubbled up
        Mockito.verify(mockRunner, Mockito.times(1)).stop();
        // because super.stop() failed, the appender stays started
        Assertions.assertTrue(specialAppender.isStarted(), "Appender should remain started after super.stop() throws RuntimeException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenSuperStopThrowsErrorShouldPropagate() throws Exception {
        // given a special appender whose stopInternal() throws an Error
        ErrorSuperStopAppender specialAppender = new ErrorSuperStopAppender(mockServerSocket, mockListener, mockRunner);
        specialAppender.setContext(context);
        specialAppender.start();
        // when / then
        AssertionError thrown = Assertions.assertThrows(AssertionError.class, specialAppender::stop, "Error from super.stop() should propagate");
        Assertions.assertEquals("super.stop() error", thrown.getMessage());
        // runner.stop() must have been invoked before the error bubbled up
        Mockito.verify(mockRunner, Mockito.times(1)).stop();
        // appender stays started because stop() never completed successfully
        Assertions.assertTrue(specialAppender.isStarted(), "Appender should remain started after super.stop() throws Error");
    }
}