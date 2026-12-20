package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    private TestAppender appender;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        // use a simple executor that runs tasks synchronously – this makes the test deterministic
        context.putObject("ExecutorService", new SynchronousExecutor());
        appender = new TestAppender();
        appender.setContext(context);
    }

    /**
     * A synchronous executor used to avoid background threads in tests.
     */
    private static class SynchronousExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /**
     * Concrete implementation of the abstract class under test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private boolean postProcessed = false;
        private final TestRemoteReceiverClient testClient = new TestRemoteReceiverClient();

        @Override
        protected void postProcessEvent(String event) {
            postProcessed = true; // just record that the method was invoked
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // identity transformer – String already implements Serializable
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event;
                }
            };
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Return a factory that creates an unbound ServerSocket (port 0) – no real network activity.
            return new ServerSocketFactory() {
                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                    return new ServerSocket(0, backlog, ifAddress);
                }
            };
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Listener is not used in these tests – return a minimal stub.
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() {
                    return null;
                }

                @Override
                public void close() {
                }
            };
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor,
                                                                        int clientQueueSize) {
            // Return a simple runner that records interactions.
            return new TestServerRunner(testClient);
        }

        public boolean isPostProcessed() {
            return postProcessed;
        }
    }

    /**
     * Minimal implementation of RemoteReceiverClient used by the tests.
     */
    private static class TestRemoteReceiverClient implements RemoteReceiverClient {

        private final List<Serializable> offered = new ArrayList<>();
        private final ContextAwareBase contextAware = new ContextAwareBase();

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            // not needed for the test
        }

        @Override
        public boolean offer(Serializable event) {
            offered.add(event);
            return true;
        }

        public List<Serializable> getOffered() {
            return offered;
        }

        // ContextAware delegation
        @Override
        public void setContext(Context context) {
            contextAware.setContext(context);
        }

        @Override
        public Context getContext() {
            return contextAware.getContext();
        }

        @Override
        public void addStatus(Status status) {
            contextAware.addStatus(status);
        }

        @Override
        public void addInfo(String msg) {
            contextAware.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            contextAware.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            contextAware.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            contextAware.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            contextAware.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            contextAware.addError(msg, ex);
        }
    }

    /**
     * Simple ServerRunner implementation that forwards the visitor to a predefined client.
     */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

        private final RemoteReceiverClient client;
        private boolean stopped = false;
        private boolean running = false;
        private Context context;

        TestServerRunner(RemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public boolean isRunning() {
            return running;
        }

        @Override
        public void stop() {
            stopped = true;
            running = false;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            visitor.visit(client);
        }

        // ContextAware methods
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void run() {
            running = true;
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    @Test
    public void testStartCreatesRunnerAndExecutesIt() {
        assertFalse(appender.isStarted());

        appender.start();

        assertTrue("Appender should be started after start()", appender.isStarted());

        // The runner is created by our overridden method, so we can retrieve it via reflection.
        ServerRunner<RemoteReceiverClient> runner = getRunner(appender);
        assertNotNull("ServerRunner should have been created", runner);
        assertTrue("Runner should be marked as running (run() called by the synchronous executor)",
                ((TestServerRunner) runner).isRunning());
    }

    @Test
    public void testStopStopsRunnerAndResetsState() {
        appender.start();
        ServerRunner<RemoteReceiverClient> runner = getRunner(appender);
        assertTrue(((TestServerRunner) runner).isRunning());

        appender.stop();

        assertFalse(appender.isStarted());
        assertTrue("Runner's stop() should have been called", ((TestServerRunner) runner).isStopped());
    }

    @Test
    public void testAppendProcessesEventAndDeliversToClient() {
        appender.start();
        TestRemoteReceiverClient client = appender.testClient;

        String testMessage = "hello-world";
        appender.append(testMessage);

        // postProcessEvent should have been called
        assertTrue("postProcessEvent must have been invoked", appender.isPostProcessed());

        // The client should have received the serialized event (the same string)
        List<Serializable> offered = client.getOffered();
        assertEquals("Exactly one event should be offered to the client", 1, offered.size());
        assertEquals("The offered event must be the original message", testMessage, offered.get(0));
    }

    @Test
    public void testAppendIgnoresNullEvent() {
        appender.start();
        TestRemoteReceiverClient client = appender.testClient;

        appender.append(null); // should be a no‑op

        assertTrue("No event should have been offered when null is appended", client.getOffered().isEmpty());
    }

    @Test
    public void testGetAndSetPortBacklogAddressAndQueueSize() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setBacklog(200);
        assertEquals(200, appender.getBacklog());

        appender.setClientQueueSize(500);
        assertEquals(500, appender.getClientQueueSize());

        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    @Test
    public void testGetInetAddressWhenAddressIsSet() throws UnknownHostException {
        appender.setAddress("127.0.0.1");
        InetAddress inet = appender.getInetAddress();
        assertNotNull("InetAddress should not be null when address is set", inet);
        assertEquals(InetAddress.getByName("127.0.0.1"), inet);
    }

    @Test
    public void testGetInetAddressWhenAddressIsNull() throws UnknownHostException {
        appender.setAddress(null);
        assertNull("InetAddress should be null when address is not set", appender.getInetAddress());
    }

    /**
     * Helper to retrieve the private {@code runner} field via reflection.
     */
    private ServerRunner<RemoteReceiverClient> getRunner(AbstractServerSocketAppender<?> appender) {
        try {
            java.lang.reflect.Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
            f.setAccessible(true);
            return (ServerRunner<RemoteReceiverClient>) f.get(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
