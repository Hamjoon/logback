package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.ServerSocketFactory;
import java.util.concurrent.Executor;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppenderTest {

    /**
     * Concrete subclass used for testing.  All abstract methods are supplied
     * with simple behaviour that can be verified.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;
        private final ServerRunner<RemoteReceiverClient> runnerMock;
        private final ServerListener<RemoteReceiverClient> listenerMock;

        TestAppender(PreSerializationTransformer<String> pst,
                     ServerRunner<RemoteReceiverClient> runnerMock,
                     ServerListener<RemoteReceiverClient> listenerMock) {
            this.pst = pst;
            this.runnerMock = runnerMock;
            this.listenerMock = listenerMock;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return listenerMock;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            return runnerMock;
        }

        // Helper to expose the protected runner for assertions
        ServerRunner<RemoteReceiverClient> getRunner() {
            return super.runner;
        }
    }

    private PreSerializationTransformer<String> pstMock;
    private ServerRunner<RemoteReceiverClient> runnerMock;
    private ServerListener<RemoteReceiverClient> listenerMock;
    private Context contextMock;
    private Executor directExecutor;   // runs Runnables immediately
    private TestAppender appender;

    @Before
    public void setUp() throws Exception {
        pstMock = mock(PreSerializationTransformer.class);
        runnerMock = mock(ServerRunner.class);
        listenerMock = mock(ServerListener.class);
        contextMock = mock(Context.class);

        // Executor that runs tasks synchronously – suitable for unit tests
        directExecutor = new Executor() {
            @Override
            public void execute(Runnable command) {
                command.run();
            }
        };
        when(contextMock.getExecutorService()).thenReturn(directExecutor);

        appender = new TestAppender(pstMock, runnerMock, listenerMock);
        appender.setContext(contextMock);
    }

    // -----------------------------------------------------------------------
    // 1.  Getter / Setter verification
    // -----------------------------------------------------------------------
    @Test
    public void testPortBacklogAddressClientQueueSizeGetSet() {
        // defaults
        assertThat(appender.getPort(), is(AbstractSocketAppender.DEFAULT_PORT));
        assertThat(appender.getBacklog(), is(AbstractServerSocketAppender.DEFAULT_BACKLOG));
        assertThat(appender.getAddress(), nullValue());
        assertThat(appender.getClientQueueSize(), is(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE));

        // set new values
        appender.setPort(12345);
        appender.setBacklog(10);
        appender.setAddress("127.0.0.1");
        appender.setClientQueueSize(250);

        assertThat(appender.getPort(), is(12345));
        assertThat(appender.getBacklog(), is(10));
        assertThat(appender.getAddress(), is("127.0.0.1"));
        assertThat(appender.getClientQueueSize(), is(250));
    }

    // -----------------------------------------------------------------------
    // 2.  start() – happy path
    // -----------------------------------------------------------------------
    @Test
    public void testStartSuccess() throws Exception {
        // The real start() will call getServerSocketFactory().  We let it use the
        // default factory – it will bind an ephemeral port (acceptable for a unit test).
        appender.start();

        // verify that the runner was created and executed
        assertTrue(appender.isStarted());
        assertNotNull(appender.getRunner());

        // runner should have been handed the context
        verify(runnerMock).setContext(appender.getContext());
    }

    // -----------------------------------------------------------------------
    // 3.  start() – factory throws exception
    // -----------------------------------------------------------------------
    @Test
    public void testStartWhenFactoryThrows() throws Exception {
        // Subclass that forces an exception from getServerSocketFactory()
        AbstractServerSocketAppender<String> faulty = new AbstractServerSocketAppender<String>() {
            @Override
            protected void postProcessEvent(String event) { }

            @Override
            protected PreSerializationTransformer<String> getPST() {
                return mock(PreSerializationTransformer.class);
            }

            @Override
            protected ServerSocketFactory getServerSocketFactory() throws Exception {
                throw new IOException("factory failure");
            }
        };
        faulty.setContext(contextMock);
        faulty.start();

        // start should have failed – appender not marked as started
        assertFalse(faulty.isStarted());
    }

    // -----------------------------------------------------------------------
    // 4.  stop() – normal shutdown
    // -----------------------------------------------------------------------
    @Test
    public void testStopSuccess() throws Exception {
        // start first so that runner is non‑null
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();

        // verify runner.stop() was invoked
        verify(runnerMock).stop();
        assertFalse(appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // 5.  stop() – runner throws IOException
    // -----------------------------------------------------------------------
    @Test
    public void testStopWhenRunnerThrows() throws Exception {
        // make runner.stop() throw
        doThrow(new IOException("shutdown error")).when(runnerMock).stop();

        appender.start();   // initialise runner
        appender.stop();    // should catch and log the exception, not re‑throw

        // still not started after stop
        assertFalse(appender.isStarted());
        // verify that addError was called (via ContextAwareBase)
        // we cannot directly inspect the status manager without a concrete Context,
        // so we just ensure no exception propagates.
    }

    // -----------------------------------------------------------------------
    // 6.  append() – null event is ignored
    // -----------------------------------------------------------------------
    @Test
    public void testAppendNullEventIgnored() {
        appender.start();   // runner must be available
        appender.append(null);

        // No interaction with PST or runner should happen
        verifyZeroInteractions(pstMock);
        verify(runnerMock, never()).accept(any(ClientVisitor.class));
    }

    // -----------------------------------------------------------------------
    // 7.  append() – normal event processing
    // -----------------------------------------------------------------------
    @Test
    public void testAppendProcessesEvent() throws Exception {
        // Arrange
        appender.start();
        final String msg = "testMessage";
        final Serializable ser = "SERIALIZED";
        when(pstMock.transform(msg)).thenReturn(ser);

        // Act
        appender.append(msg);

        // Verify that PST.transform was called
        verify(pstMock).transform(msg);

        // Capture the visitor passed to runner.accept(...)
        ArgumentCaptor<ClientVisitor> visitorCaptor = ArgumentCaptor.forClass(ClientVisitor.class);
        verify(runnerMock).accept(visitorCaptor.capture());
        ClientVisitor visitor = visitorCaptor.getValue();
        assertNotNull(visitor);

        // Simulate a client and invoke the visitor
        RemoteReceiverClient clientMock = mock(RemoteReceiverClient.class);
        when(clientMock.offer(ser)).thenReturn(true);
        visitor.visit(clientMock);
        verify(clientMock).offer(ser);
    }

    // -----------------------------------------------------------------------
    // 8.  getInetAddress() – normal and error cases
    // -----------------------------------------------------------------------
    @Test
    public void testGetInetAddressWhenAddressIsNull() throws Exception {
        // address not set → should return null
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressWhenAddressIsValid() throws Exception {
        appender.setAddress("127.0.0.1");
        assertNotNull(appender.getInetAddress());
        assertEquals("127.0.0.1", appender.getInetAddress().getHostAddress());
    }

    @Test(expected = java.net.UnknownHostException.class)
    public void testGetInetAddressWhenAddressIsInvalid() throws Exception {
        appender.setAddress("non.existent.host.name");
        appender.getInetAddress(); // should throw UnknownHostException
    }
}
