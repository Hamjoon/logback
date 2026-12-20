package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.SocketException;
import java.util.concurrent.BlockingQueue;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import java.io.OutputStream;
// import ch.qos.logback.core.net.mock.MockContext;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ObjectInputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.LinkedBlockingQueue;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_run_Test implements Runnable {

    private static final String TEST_EVENT = "test event";

//     private MockContext context;

    private MockEventQueue queue;

    private ByteArrayOutputStream outputStream;

    private RemoteReceiverStreamClient client;

    @Mock
    BlockingQueue<Serializable> mockQueue;

    private final String clientId;

    // the ObjectOutputStream used to write events; created lazily
    private ObjectOutputStream oos;

    // counter used for the OOS reset logic
    private int writeCount = 0;

    /**
     * Simple in‑memory queue used for the first two tests. It behaves like a
     * normal {@link BlockingQueue} but throws {@link InterruptedException} when
     * {@code take()} is called on an empty queue, causing the client loop to
     * terminate.
     */
    private static class MockEventQueue extends LinkedBlockingQueue<Serializable> {

        @Override
        public Serializable take() throws InterruptedException {
            Serializable e = poll();
            if (e == null) {
                throw new InterruptedException();
            }
            return e;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise the in‑memory queue and output stream.
        queue = new MockEventQueue();
        outputStream = new ByteArrayOutputStream();
        // Create the client with the in‑memory output stream.
        client = new RemoteReceiverStreamClient("someId", outputStream);
        client.setContext(context);
        client.setQueue(queue);
    }

    /**
     * Helper that creates a client spy with the given {@code clientId} and
     * stubs {@code createObjectOutputStream()} to return the supplied mock
     * {@link ObjectOutputStream}.
     */
//     private RemoteReceiverStreamClient createClientSpy(String clientId, ObjectOutputStream mockOos) throws Exception {
//         RemoteReceiverStreamClient realClient = new RemoteReceiverStreamClient(clientId, new ByteArrayOutputStream());
//         RemoteReceiverStreamClient spy = spy(realClient);
//         // stub the protected method that creates the OOS
//         doReturn(mockOos).when(spy).createObjectOutputStream();
//         // inject the mocked queue
//         spy.setQueue(mockQueue);
//         return spy;
//     }

    /**
     * Utility method to change the value of {@link CoreConstants#OOS_RESET_FREQUENCY}
     * using reflection. This is safe for test purposes only.
     */
    private static void setResetFrequency(int newValue) throws Exception {
        java.lang.reflect.Field field = CoreConstants.class.getDeclaredField("OOS_RESET_FREQUENCY");
        field.setAccessible(true);
        // remove final modifier if present
        java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        field.setInt(null, newValue);
    }

//     public void setQueue(BlockingQueue<Serializable> queue) {
//         this.queue = queue;
//     }

    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Creates the {@link ObjectOutputStream} that will be used to write events.
     * <p>
     * The method was originally {@code private}, which prevented the unit tests
     * from stubbing it with Mockito.  It has been changed to {@code protected}
     * so that tests can create a spy and replace the stream with a mock.
     * </p>
     *
     * @return a new {@link ObjectOutputStream}
     * @throws IOException if the stream cannot be created
     */
    protected ObjectOutputStream createObjectOutputStream() throws IOException {
        return new ObjectOutputStream(outputStream);
    }

    protected void addInfo(String msg) {
        if (context != null) {
            context.getStatusManager().addInfo(msg);
        } else {
            System.err.println("[INFO] " + msg);
        }
    }

    protected void addError(String msg) {
        if (context != null) {
            context.getStatusManager().addError(msg);
        } else {
            System.err.println("[ERROR] " + msg);
        }
    }

    @Test
    void testOfferSingleEventAndRun() throws Exception {
        // given
        client.offer(TEST_EVENT);
        // when
        Thread thread = new Thread(client);
        thread.start();
        // MockEventQueue will cause the thread to exit once the queue is empty.
        thread.join(1000);
        assertFalse(thread.isAlive(), "Client thread should have terminated");
        // then
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(outputStream.toByteArray()))) {
            assertEquals(TEST_EVENT, ois.readObject(), "The event read from the stream should match the offered event");
        }
    }

    @Test
    void testOfferEventSequenceAndRun() throws Exception {
        // given
        int count = 10;
        for (int i = 0; i < count; i++) {
            client.offer(TEST_EVENT + i);
        }
        // when
        Thread thread = new Thread(client);
        thread.start();
        thread.join(1000);
        assertFalse(thread.isAlive(), "Client thread should have terminated");
        // then
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(outputStream.toByteArray()))) {
            for (int i = 0; i < count; i++) {
                assertEquals(TEST_EVENT + i, ois.readObject(), "Event " + i + " should be read in the same order it was offered");
            }
        }
    }

    /**
     * Verifies normal processing of a single event where the reset counter never
     * reaches {@link CoreConstants#OOS_RESET_FREQUENCY}.
     */
    @Test
    void normalOperationWithoutReset() throws Exception {
        // arrange
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        RemoteReceiverStreamClient client = createClientSpy("client-1", mockOos);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-1connected");
        verify(mockOos).writeObject(TEST_EVENT);
        verify(mockOos).flush();
        verify(mockOos, never()).reset();
        verify(client).addInfo("client-1connection closed");
        verify(client, never()).addError(anyString());
    }

    /**
     * Simulates a {@link SocketException} thrown while creating the
     * {@link ObjectOutputStream}.
     */
//     @Test
//     void createObjectOutputStreamThrowsSocketException() throws Exception {
//         // arrange
//         RemoteReceiverStreamClient client = spy(new RemoteReceiverStreamClient("client-socket-ex", new ByteArrayOutputStream()));
//         doThrow(new SocketException("simulated")).when(client).createObjectOutputStream();
//         client.setQueue(mockQueue);
//         // act
//         client.run();
//         // assert
//         verify(client).addInfo("client-socket-exconnected");
//         verify(client).addInfo("client-socket-exjava.net.SocketException: simulated");
//         verify(client).addInfo("client-socket-exconnection closed");
//         verify(client, never()).addError(anyString());
//     }

    /**
     * Simulates a generic {@link IOException} thrown while creating the
     * {@link ObjectOutputStream}.
     */
//     @Test
//     void createObjectOutputStreamThrowsIOException() throws Exception {
//         // arrange
//         RemoteReceiverStreamClient client = spy(new RemoteReceiverStreamClient("client-io-ex", new ByteArrayOutputStream()));
//         doThrow(new IOException("simulated")).when(client).createObjectOutputStream();
//         client.setQueue(mockQueue);
//         // act
//         client.run();
//         // assert
//         verify(client).addInfo("client-io-exconnected");
//         verify(client).addError("client-io-exjava.io.IOException: simulated");
//         verify(client).addInfo("client-io-exconnection closed");
//     }

    /**
     * The queue throws {@link InterruptedException} on the first call to
     * {@code take()}, causing the thread‑interrupt flag to be set and the loop
     * to exit gracefully.
     */
    @Test
    void queueTakeThrowsInterruptedException() throws Exception {
        // arrange
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        RemoteReceiverStreamClient client = createClientSpy("client-interrupt", mockOos);
        when(mockQueue.take()).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-interruptconnected");
        verify(client).addInfo("client-interruptconnection closed");
        verify(client, never()).addError(anyString());
        verify(mockOos, never()).writeObject(any());
    }

    /**
     * {@link ObjectOutputStream#writeObject(Object)} throws a {@link SocketException}.
     */
    @Test
    void writeObjectThrowsSocketException() throws Exception {
        // arrange
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        doThrow(new SocketException("simulated")).when(mockOos).writeObject(TEST_EVENT);
        RemoteReceiverStreamClient client = createClientSpy("client-write-socket", mockOos);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-write-socketconnected");
        verify(client).addInfo("client-write-socketjava.net.SocketException: simulated");
        verify(client).addInfo("client-write-socketconnection closed");
        verify(client, never()).addError(anyString());
    }

    /**
     * {@link ObjectOutputStream#writeObject(Object)} throws a generic {@link IOException}.
     */
    @Test
    void writeObjectThrowsIOException() throws Exception {
        // arrange
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        doThrow(new IOException("simulated")).when(mockOos).writeObject(TEST_EVENT);
        RemoteReceiverStreamClient client = createClientSpy("client-write-io", mockOos);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-write-ioconnected");
        verify(client).addError("client-write-iojava.io.IOException: simulated");
        verify(client).addInfo("client-write-ioconnection closed");
    }

    /**
     * {@link ObjectOutputStream#writeObject(Object)} throws a {@link RuntimeException}.
     */
    @Test
    void writeObjectThrowsRuntimeException() throws Exception {
        // arrange
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        doThrow(new RuntimeException("simulated")).when(mockOos).writeObject(TEST_EVENT);
        RemoteReceiverStreamClient client = createClientSpy("client-write-runtime", mockOos);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-write-runtimeconnected");
        verify(client).addError("client-write-runtimejava.lang.RuntimeException: simulated");
        verify(client).addInfo("client-write-runtimeconnection closed");
    }

    /**
     * {@link ObjectOutputStream#flush()} throws an {@link IOException}.
     */
    @Test
    void flushThrowsIOException() throws Exception {
        // arrange
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        doThrow(new IOException("simulated")).when(mockOos).flush();
        RemoteReceiverStreamClient client = createClientSpy("client-flush-io", mockOos);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-flush-ioconnected");
        verify(client).addError("client-flush-iojava.io.IOException: simulated");
        verify(client).addInfo("client-flush-ioconnection closed");
    }

    /**
     * After the reset frequency is reached, {@link ObjectOutputStream#reset()}
     * throws an {@link IOException}.
     */
    @Test
    void resetThrowsIOExceptionAfterFrequencyReached() throws Exception {
        // arrange
        setResetFrequency(3);
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        // reset will be called after the third event
        doThrow(new IOException("simulated")).when(mockOos).reset();
        RemoteReceiverStreamClient client = createClientSpy("client-reset-io", mockOos);
        // Queue returns exactly OOS_RESET_FREQUENCY events, then an interrupt
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenReturn(TEST_EVENT).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        // act
        client.run();
        // assert
        verify(client).addInfo("client-reset-ioconnected");
        verify(mockOos, times(3)).writeObject(TEST_EVENT);
        verify(mockOos, times(3)).flush();
        verify(mockOos).reset();
        verify(client).addError("client-reset-iojava.io.IOException: simulated");
        verify(client).addInfo("client-reset-ioconnection closed");
    }

    @Override
    public void run() {
        addInfo(clientId + "connected");
        try {
            // initialise the ObjectOutputStream (may be stubbed in tests)
            oos = createObjectOutputStream();
        } catch (SocketException se) {
            // socket‑related problem while creating the stream
            addInfo(clientId + se);
            addInfo(clientId + "connection closed");
            return;
        } catch (IOException ioe) {
            // any other I/O problem while creating the stream
            addError(clientId + ioe);
            addInfo(clientId + "connection closed");
            return;
        }
        try {
            while (true) {
                // may throw InterruptedException
                Serializable event = queue.take();
                try {
                    oos.writeObject(event);
                    oos.flush();
                    writeCount++;
                    if (writeCount >= CoreConstants.OOS_RESET_FREQUENCY) {
                        try {
                            oos.reset();
                        } catch (IOException resetEx) {
                            addError(clientId + resetEx);
                        }
                        writeCount = 0;
                    }
                } catch (SocketException se) {
                    addInfo(clientId + se);
                    break;
                } catch (IOException ioe) {
                    addError(clientId + ioe);
                    break;
                } catch (RuntimeException re) {
                    addError(clientId + re);
                    break;
                }
            }
        } catch (InterruptedException ie) {
            // normal shutdown – the test queue throws this to stop the loop
            Thread.currentThread().interrupt();
        } finally {
            addInfo(clientId + "connection closed");
        }
    }
}