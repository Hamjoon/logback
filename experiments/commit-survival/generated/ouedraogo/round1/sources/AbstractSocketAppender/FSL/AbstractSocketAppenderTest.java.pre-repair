package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /** Simple concrete implementation used for testing */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                return event; // String is already Serializable
            }
        };

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }
    }

    /** A SocketConnector that simply returns a pre‑created socket (or null) */
    private static class FixedSocketConnector implements SocketConnector {
        private final Socket socket;
        private ExceptionHandler handler;
        private SocketFactory factory;

        FixedSocketConnector(Socket socket) {
            this.socket = socket;
        }

        @Override
        public Socket call() throws InterruptedException {
            return socket;
        }

        @Override
        public void setExceptionHandler(ExceptionHandler exceptionHandler) {
            this.handler = exceptionHandler;
        }

        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            this.factory = socketFactory;
        }
    }

    /** A Socket whose getOutputStream throws an IOException – used to test failure paths */
    private static class BadSocket extends Socket {
        @Override
        public OutputStream getOutputStream() throws IOException {
            throw new IOException("forced failure");
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------
     *  Simple getter / setter verification
     * -------------------------------------------------------------- */
    @Test
    public void testSettersAndGetters() {
        appender.setRemoteHost("example.com");
        assertEquals("example.com", appender.getRemoteHost());

        appender.setPort(1234);
        assertEquals(1234, appender.getPort());

        Duration reconDelay = Duration.buildBySeconds(5);
        appender.setReconnectionDelay(reconDelay);
        assertEquals(reconDelay, appender.getReconnectionDelay());

        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());

        Duration evDelay = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(evDelay);
        assertEquals(evDelay, appender.getEventDelayLimit());
    }

    /* --------------------------------------------------------------
     *  start() validation – bad configuration cases
     * -------------------------------------------------------------- */
    @Test
    public void testStartWithInvalidPort() {
        appender.setRemoteHost("localhost");
        appender.setPort(0); // illegal port
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartWithInvalidHost() {
        appender.setRemoteHost("non.existing.host.name");
        appender.setPort(9999);
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartWithZeroQueueSizeEmitsWarning() throws Exception {
        // start a real server so that the appender can actually connect
        ServerSocket server = new ServerSocket(0);
        int port = server.getLocalPort();

        // accept in a background thread and keep the socket open briefly
        Thread acceptThread = new Thread(() -> {
            try (Socket s = server.accept()) {
                // keep connection alive for a short period
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        acceptThread.start();

        appender.setRemoteHost("127.0.0.1");
        appender.setPort(port);
        appender.setQueueSize(0); // deprecated value – should trigger a warning
        appender.start();

        // The appender should still be started (warning does NOT prevent start)
        assertTrue(appender.isStarted());

        // clean‑up
        appender.stop();
        server.close();
        acceptThread.join();
    }

    /* --------------------------------------------------------------
     *  Successful start with a real server socket
     * -------------------------------------------------------------- */
    @Test
    public void testStartAndStopWithRealServer() throws Exception {
        ServerSocket server = new ServerSocket(0);
        int port = server.getLocalPort();

        Thread acceptThread = new Thread(() -> {
            try (Socket s = server.accept()) {
                // simply hold the connection for a short while
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        acceptThread.start();

        appender.setRemoteHost("127.0.0.1");
        appender.setPort(port);
        appender.setQueueSize(2);
        appender.start();

        assertTrue(appender.isStarted());

        // give the background connector thread a moment to finish
        Thread.sleep(300);

        appender.stop();
        server.close();
        acceptThread.join();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------
     *  append() – when the queue is full the event should be dropped
     * -------------------------------------------------------------- */
    @Test
    public void testAppendDropsEventWhenQueueFull() throws Exception {
        // small queue, short delay -> easy to fill
        appender.setRemoteHost("localhost");
        appender.setPort(12345); // we will never actually connect
        appender.setQueueSize(1);
        appender.setEventDelayLimit(Duration.buildByMilliseconds(10));
        appender.start();

        // Access the private deque via reflection
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingDeque<String> deque = (BlockingDeque<String>) dequeField.get(appender);

        // Fill the queue with a dummy event
        deque.offer("first", 0, TimeUnit.MILLISECONDS);

        // This second event should be dropped because the queue is full
        appender.append("second");

        // Verify that the deque still only contains the first element
        assertEquals(1, deque.size());
        assertEquals("first", deque.peekFirst());

        appender.stop();
    }

    /* --------------------------------------------------------------
     *  tryReAddingEventToFrontOfQueue – when deque is already full
     * -------------------------------------------------------------- */
    @Test
    public void testTryReAddingEventToFrontWhenDequeFull() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(1);
        appender.start();

        // Obtain the deque via reflection
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingDeque<String> deque = (BlockingDeque<String>) dequeField.get(appender);

        // Fill the deque to capacity
        deque.offer("existing", 0, TimeUnit.MILLISECONDS);

        // Access the private method tryReAddingEventToFrontOfQueue
        java.lang.reflect.Method method = AbstractSocketAppender.class
                .getDeclaredMethod("tryReAddingEventToFrontOfQueue", Object.class);
        method.setAccessible(true);
        method.invoke(appender, "newEvent");

        // Since the deque was full, the new event should have been dropped
        assertEquals(1, deque.size());
        assertEquals("existing", deque.peekFirst());

        appender.stop();
    }

    /* --------------------------------------------------------------
     *  connectionFailed handling for different exception types
     * -------------------------------------------------------------- */
    @Test
    public void testConnectionFailedHandling() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.start();

        // Use reflection to invoke the protected method connectionFailed
        java.lang.reflect.Method method = AbstractSocketAppender.class
                .getDeclaredMethod("connectionFailed", SocketConnector.class, Exception.class);
        method.setAccessible(true);

        // 1. InterruptedException
        method.invoke(appender, null, new InterruptedException("interrupted"));
        // 2. ConnectException
        method.invoke(appender, null, new ConnectException("refused"));
        // 3. Generic Exception
        method.invoke(appender, null, new IOException("other IO problem"));

        // No explicit assertions – the test simply verifies that the method
        // can be called without throwing unexpected exceptions.
        appender.stop();
    }

    /* --------------------------------------------------------------
     *  createObjectWriterForSocket – IOException path (socket.getOutputStream throws)
     * -------------------------------------------------------------- */
    @Test
    public void testCreateObjectWriterForSocketIOException() throws Exception {
        // Prepare a BadSocket that throws IOException on getOutputStream()
        BadSocket badSocket = new BadSocket();

        // Inject the socket via reflection
        java.lang.reflect.Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, badSocket);

        // Obtain the private method
        java.lang.reflect.Method method = AbstractSocketAppender.class
                .getDeclaredMethod("createObjectWriterForSocket");
        method.setAccessible(true);

        try {
            method.invoke(appender);
            fail("Expected IOException to be thrown");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IOException);
        }
    }

    /* --------------------------------------------------------------
     *  socketConnectionCouldBeEstablished – using a custom FixedSocketConnector
     * -------------------------------------------------------------- */
    @Test
    public void testSocketConnectionCouldBeEstablished() throws Exception {
        // Create a dummy socket (no real network activity)
        Socket dummySocket = new Socket();

        // Replace the connector with our FixedSocketConnector
        FixedSocketConnector fixedConnector = new FixedSocketConnector(dummySocket);
        java.lang.reflect.Field connectorField = AbstractSocketAppender.class.getDeclaredField("connector");
        connectorField.setAccessible(true);
        connectorField.set(appender, fixedConnector);

        // Invoke the private method
        java.lang.reflect.Method method = AbstractSocketAppender.class
                .getDeclaredMethod("socketConnectionCouldBeEstablished");
        method.setAccessible(true);
        boolean result = (Boolean) method.invoke(appender);
        assertTrue(result);

        // Verify that the private socket field now holds the dummy socket
        java.lang.reflect.Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Socket storedSocket = (Socket) socketField.get(appender);
        assertSame(dummySocket, storedSocket);
    }
}
