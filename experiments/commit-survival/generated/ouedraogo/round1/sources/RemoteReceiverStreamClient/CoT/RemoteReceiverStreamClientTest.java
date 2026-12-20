package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link RemoteReceiverStreamClient}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API surface (signatures are listed in a comment block)</li>
 *   <li>basic functional behaviour of each method</li>
 *   <li>edge‑cases such as missing queue, null sockets, interruptions and I/O failures</li>
 * </ul>
 */
public class RemoteReceiverStreamClientTest {

    /* --------------------------------------------------------------
     *  Public API extracted from RemoteReceiverStreamClient
     * --------------------------------------------------------------
     *
     *  public RemoteReceiverStreamClient(String id, Socket socket)
     *  RemoteReceiverStreamClient(String id, OutputStream outputStream)   // package‑private
     *
     *  public void setQueue(BlockingQueue<Serializable> queue)
     *  public boolean offer(Serializable event)
     *  public void close()
     *  public void run()
     *
     *  (private ObjectOutputStream createObjectOutputStream() throws IOException)
     *
     * -------------------------------------------------------------- */

    private RemoteReceiverStreamClient client;
    private BlockingQueue<Serializable> queue;

    @Before
    public void setUp() {
        queue = new LinkedBlockingQueue<>();
    }

    @After
    public void tearDown() throws IOException {
        if (client != null) {
            client.close();
        }
    }

    /* --------------------------------------------------------------
     *  Basic tests for setQueue(..) and offer(..)
     * -------------------------------------------------------------- */

    @Test
    public void testSetQueueAndOfferSuccess() {
        client = new RemoteReceiverStreamClient("A", new ByteArrayOutputStream());
        client.setQueue(queue);
        boolean offered = client.offer("test-event");
        assertTrue("offer() should return true when the underlying queue accepts the element", offered);
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        client = new RemoteReceiverStreamClient("B", new ByteArrayOutputStream());
        // deliberately do NOT call setQueue(...)
        client.offer("will-fail");
    }

    @Test
    public void testOfferNullElementPropagatesQueueBehaviour() {
        client = new RemoteReceiverStreamClient("C", new ByteArrayOutputStream());
        client.setQueue(queue);
        try {
            client.offer(null);
            fail("LinkedBlockingQueue does not accept null and should throw NPE");
        } catch (NullPointerException npe) {
            // expected – the client simply forwards to queue.offer(...)
        }
    }

    /* --------------------------------------------------------------
     *  Tests for close()
     * -------------------------------------------------------------- */

    @Test
    public void testCloseWithNullSocketDoesNothing() {
        client = new RemoteReceiverStreamClient("nullSocket", (Socket) null);
        // No exception should be thrown
        client.close();
    }

    @Test
    public void testCloseClosesUnderlyingSocket() throws Exception {
        // create a real socket pair (server side will be closed by the client)
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        Socket clientSocket = new Socket("127.0.0.1", port);
        Socket serverSide = serverSocket.accept(); // blocks until client connects

        client = new RemoteReceiverStreamClient("realSocket", clientSocket);
        client.close();

        assertTrue("Socket should be closed after close()", clientSocket.isClosed());
        // clean up the server side socket
        serverSide.close();
        serverSocket.close();
    }

    /* --------------------------------------------------------------
     *  Tests for run()
     * -------------------------------------------------------------- */

    @Test
    public void testRunWritesObjectAndClosesOnInterrupt() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        client = new RemoteReceiverStreamClient("runTest", baos);
        client.setQueue(queue);
        Thread t = new Thread(client);
        t.start();

        // give the thread a moment to start and block on queue.take()
        Thread.sleep(50);
        queue.offer("hello-world");
        // allow the client to process the object
        Thread.sleep(100);
        // now request termination
        t.interrupt();
        t.join(1000);

        // Verify that the object was actually written to the stream
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object read = ois.readObject();
        assertEquals("The object read from the stream must match the one offered", "hello-world", read);
    }

    @Test
    public void testRunHandlesInterruptedExceptionDuringTake() throws Exception {
        client = new RemoteReceiverStreamClient("interruptTest", new ByteArrayOutputStream());
        client.setQueue(queue);
        Thread t = new Thread(client);
        t.start();

        // interrupt before any element is placed in the queue
        Thread.sleep(30);
        t.interrupt();
        t.join(1000);
        // If the thread finishes without throwing, the test passes
        assertFalse("Thread should no longer be alive after handling interruption", t.isAlive());
    }

    @Test
    public void testRunHandlesIOExceptionAndReportsError() throws Exception {
        // OutputStream that throws IOException on any write
        OutputStream failingOs = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced write failure");
            }
        };

        client = new RemoteReceiverStreamClient("ioErrorTest", failingOs);
        client.setQueue(queue);

        // mock Context and StatusManager to capture the error status
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        client.setContext(mockContext);

        Thread t = new Thread(client);
        t.start();

        // place an element – the client will try to write it and hit the IOException
        queue.offer("trigger");
        // give it a moment to process the exception
        Thread.sleep(200);
        t.join(1000);

        // Verify that addError was invoked (via StatusManager.add)
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(statusCaptor.capture());

        boolean foundError = statusCaptor.getAllValues().stream()
                .anyMatch(s -> s.getMessage().contains("ioErrorTest") && s.getMessage().contains("forced write failure"));
        assertTrue("An error status containing the client id and the IOException message must be reported", foundError);
    }

    /* --------------------------------------------------------------
     *  Additional sanity test for the private helper createObjectOutputStream()
     *  (accessed indirectly via run()) – already exercised by the previous tests.
     * -------------------------------------------------------------- */
}
