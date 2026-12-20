package ch.qos.logback.core.net.server;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.concurrent.BlockingQueue;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.SocketException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_run_Test {

    private static final String TEST_EVENT = "test event";

    private RemoteReceiverStreamClient client;

    private ByteArrayOutputStream outputStream;

    @Mock
    private BlockingQueue<Serializable> mockQueue;

    @Mock
    private ch.qos.logback.core.Context mockContext;

    private static final String CLIENT_ID = "client-1";

    /**
     * Helper OutputStream that throws an {@link IOException} on any write.
     * Used to trigger an IOException during the construction of the
     * {@link ObjectOutputStream}.
     */
    private static class FailingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("creation failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise a fresh output stream for each test.
        outputStream = new ByteArrayOutputStream();
        // Use the constructor that accepts an OutputStream – this avoids dealing
        // with real sockets.
        client = new RemoteReceiverStreamClient("someId", outputStream);
        // spy to verify addInfo / addError
        client = Mockito.spy(client);
        client.setContext(mockContext);
        client.setQueue(mockQueue);
        // Re‑initialise with a clean stream for the rest of the tests.
        client = new RemoteReceiverStreamClient(CLIENT_ID, new ByteArrayOutputStream());
        client = Mockito.spy(client);
        client.setContext(mockContext);
        client.setQueue(mockQueue);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the client releases any resources it may hold.
        client.close();
        client.close();
    }

    /**
     * Helper that starts the client in its own thread and waits for it to finish.
     */
    private void runClientAndWait() throws InterruptedException {
        Thread t = new Thread(client);
        t.start();
        // give the thread a reasonable amount of time – the tests are tiny
        t.join(2000);
        assertFalse(t.isAlive(), "Client thread should have terminated");
    }

    /**
     * Verify that a single event offered to the client is written to the
     * underlying {@link java.io.OutputStream} and that the client thread
     * terminates after the queue signals an {@link InterruptedException}.
     */
    @Test
    void testRunWritesSingleEventAndStopsOnInterrupt() throws Exception {
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertFalse(t.isAlive(), "Client thread should have terminated");
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(outputStream.toByteArray()))) {
            assertEquals(TEST_EVENT, ois.readObject(), "The object read from the stream should match the offered event");
        }
        verify(mockQueue, times(2)).take();
        verify(client, atLeastOnce()).addInfo(contains(CLIENT_ID + "connected"));
        verify(client, atLeastOnce()).addInfo(contains(CLIENT_ID + "connection closed"));
        verify(client, never()).addError(anyString());
    }

    /**
     * Verify that a sequence of events is written in order and that the client
     * stops when the queue is exhausted (simulated by an {@link InterruptedException}).
     */
    @Test
    void testRunWritesMultipleEventsInOrder() throws Exception {
        final int count = 5;
        AtomicInteger callIdx = new AtomicInteger(0);
        when(mockQueue.take()).thenAnswer(invocation -> {
            int idx = callIdx.getAndIncrement();
            if (idx < count) {
                return TEST_EVENT + idx;
            }
            throw new InterruptedException();
        });
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertFalse(t.isAlive(), "Client thread should have terminated after processing all events");
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(outputStream.toByteArray()))) {
            for (int i = 0; i < count; i++) {
                assertEquals(TEST_EVENT + i, ois.readObject(), "Event order must be preserved");
            }
        }
        verify(mockQueue, times(count + 1)).take();
    }

    /* --------------------------------------------------------------
     *  Normal operation – single event, no reset, graceful interrupt
     * -------------------------------------------------------------- */
    @Test
    void normalOperationWithoutReset() throws Exception {
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            // normal behaviour – nothing to stub
        })) {
            runClientAndWait();
            assertEquals(1, mocked.constructed().size(), "One OOS should be constructed");
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock, times(1)).writeObject(TEST_EVENT);
            verify(oosMock, times(1)).flush();
            verify(oosMock, never()).reset();
            verify(client, atLeastOnce()).addInfo(contains(CLIENT_ID + "connected"));
            verify(client, atLeastOnce()).addInfo(contains(CLIENT_ID + "connection closed"));
            verify(client, never()).addError(anyString());
        }
        verify(mockQueue, times(2)).take();
    }

    /* --------------------------------------------------------------
     *  Reset after OOS_RESET_FREQUENCY events
     * -------------------------------------------------------------- */
    @Test
    void resetIsPerformedAfterFrequencyReached() throws Exception {
        int freq = ch.qos.logback.core.CoreConstants.OOS_RESET_FREQUENCY;
        for (int i = 0; i < freq; i++) {
            when(mockQueue.take()).thenReturn("event-" + i);
        }
        when(mockQueue.take()).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            // no special stubbing
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            for (int i = 0; i < freq; i++) {
                verify(oosMock).writeObject("event-" + i);
            }
            verify(oosMock, times(freq)).flush();
            verify(oosMock, times(1)).reset();
        }
        verify(mockQueue, times(freq + 1)).take();
    }

    /* --------------------------------------------------------------
     *  InterruptedException handling (after some events)
     * -------------------------------------------------------------- */
    @Test
    void interruptedExceptionAfterProcessingSomeEvents() throws Exception {
        when(mockQueue.take()).thenReturn("e1").thenReturn("e2").thenReturn("e3").thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock).writeObject("e1");
            verify(oosMock).writeObject("e2");
            verify(oosMock).writeObject("e3");
            verify(oosMock, times(3)).flush();
            verify(oosMock, never()).reset();
        }
        verify(mockQueue, times(4)).take();
    }

    /* --------------------------------------------------------------
     *  SocketException while creating the ObjectOutputStream
     * -------------------------------------------------------------- */
    @Test
    void socketExceptionDuringOOSCreation() throws Exception {
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            doThrow(new SocketException("socket broken")).when(mock).writeObject(any());
        })) {
            runClientAndWait();
            verify(client).addInfo(contains(CLIENT_ID));
            verify(client).addInfo(contains("SocketException"));
            verify(client, never()).addError(anyString());
        }
        verifyNoInteractions(mockQueue);
    }

    /* --------------------------------------------------------------
     *  IOException while writing an event
     * -------------------------------------------------------------- */
    @Test
    void ioExceptionDuringWriteObject() throws Exception {
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            doThrow(new IOException("write failed")).when(mock).writeObject(TEST_EVENT);
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock).writeObject(TEST_EVENT);
            verify(client).addError(contains(CLIENT_ID));
            verify(client).addError(contains("IOException"));
        }
        verify(mockQueue, times(2)).take();
    }

    /* --------------------------------------------------------------
     *  IOException during flush()
     * -------------------------------------------------------------- */
    @Test
    void ioExceptionDuringFlush() throws Exception {
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            doThrow(new IOException("flush failed")).when(mock).flush();
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock).writeObject(TEST_EVENT);
            verify(oosMock).flush();
            verify(client).addError(contains("IOException"));
        }
        verify(mockQueue, times(2)).take();
    }

    /* --------------------------------------------------------------
     *  RuntimeException during writeObject()
     * -------------------------------------------------------------- */
    @Test
    void runtimeExceptionDuringWriteObject() throws Exception {
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            doThrow(new IllegalStateException("illegal state")).when(mock).writeObject(TEST_EVENT);
        })) {
            runClientAndWait();
            verify(client).addError(contains("IllegalStateException"));
        }
        verify(mockQueue, times(2)).take();
    }

    /* --------------------------------------------------------------
     *  RuntimeException during reset()
     * -------------------------------------------------------------- */
    @Test
    void runtimeExceptionDuringReset() throws Exception {
        int freq = ch.qos.logback.core.CoreConstants.OOS_RESET_FREQUENCY;
        for (int i = 0; i < freq; i++) {
            when(mockQueue.take()).thenReturn("e" + i);
        }
        when(mockQueue.take()).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            doThrow(new NullPointerException("reset NPE")).when(mock).reset();
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock, times(freq)).writeObject(anyString());
            verify(oosMock, times(1)).reset();
            verify(client).addError(contains("NullPointerException"));
        }
        verify(mockQueue, times(freq + 1)).take();
    }

    /* --------------------------------------------------------------
     *  IOException during OOS creation (non‑socket)
     * -------------------------------------------------------------- */
    @Test
    void ioExceptionDuringOOSCreation() throws Exception {
        // Use an OutputStream that fails on the first write (which ObjectOutputStream
        // performs in its constructor).
        RemoteReceiverStreamClient failingClient = new RemoteReceiverStreamClient(CLIENT_ID, new FailingOutputStream());
        failingClient = Mockito.spy(failingClient);
        failingClient.setContext(mockContext);
        failingClient.setQueue(mockQueue);
        // replace the field used by runClientAndWait()
        client = failingClient;
        runClientAndWait();
        verify(client).addError(contains("IOException"));
        verify(client).addError(contains("creation failed"));
        verifyNoInteractions(mockQueue);
    }

    /* --------------------------------------------------------------
     *  Null queue (causes NullPointerException)
     * -------------------------------------------------------------- */
    @Test
    void nullQueueCausesRuntimeException() throws Exception {
        client.setQueue(null);
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
        })) {
            runClientAndWait();
            verify(client).addError(contains("NullPointerException"));
        }
    }

    /* --------------------------------------------------------------
     *  Thread already interrupted before run()
     * -------------------------------------------------------------- */
    @Test
    void threadAlreadyInterruptedBeforeRun() throws Exception {
        Thread.currentThread().interrupt();
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock, never()).writeObject(any());
            verify(oosMock, never()).flush();
            verify(oosMock, never()).reset();
            verify(client).addInfo(contains(CLIENT_ID + "connected"));
            verify(client).addInfo(contains(CLIENT_ID + "connection closed"));
            verify(client, never()).addError(anyString());
        } finally {
            Thread.interrupted();
        }
        verifyNoInteractions(mockQueue);
    }

    /* --------------------------------------------------------------
     *  ClientId null or empty
     * -------------------------------------------------------------- */
    @Test
    void clientIdCanBeNullOrEmpty() throws Exception {
        RemoteReceiverStreamClient nullIdClient = new RemoteReceiverStreamClient(null, new ByteArrayOutputStream());
        nullIdClient = Mockito.spy(nullIdClient);
        nullIdClient.setContext(mockContext);
        nullIdClient.setQueue(mockQueue);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
        })) {
            Thread t = new Thread(nullIdClient);
            t.start();
            t.join(2000);
            assertFalse(t.isAlive());
            verify(nullIdClient).addInfo(contains("nullconnected"));
            verify(nullIdClient).addInfo(contains("nullconnection closed"));
        }
        RemoteReceiverStreamClient emptyIdClient = new RemoteReceiverStreamClient("", new ByteArrayOutputStream());
        emptyIdClient = Mockito.spy(emptyIdClient);
        emptyIdClient.setContext(mockContext);
        emptyIdClient.setQueue(mockQueue);
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
        })) {
            Thread t = new Thread(emptyIdClient);
            t.start();
            t.join(2000);
            assertFalse(t.isAlive());
            verify(emptyIdClient).addInfo(contains("connected"));
            verify(emptyIdClient).addInfo(contains("connection closed"));
        }
    }

    /* --------------------------------------------------------------
     *  Write a null Serializable event
     * -------------------------------------------------------------- */
    @Test
    void writeNullSerializableEvent() throws Exception {
        when(mockQueue.take()).thenReturn(null).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock).writeObject(null);
            verify(oosMock).flush();
            verify(oosMock, never()).reset();
        }
        verify(mockQueue, times(2)).take();
    }

    /* --------------------------------------------------------------
     *  Finally block execution verification (generic)
     * -------------------------------------------------------------- */
    @Test
    void finallyBlockAlwaysExecutes() throws Exception {
        when(mockQueue.take()).thenReturn(TEST_EVENT).thenThrow(new InterruptedException());
        try (MockedConstruction<ObjectOutputStream> mocked = mockConstruction(ObjectOutputStream.class, (mock, ctx) -> {
            doThrow(new IOException("boom")).when(mock).writeObject(TEST_EVENT);
        })) {
            runClientAndWait();
            ObjectOutputStream oosMock = mocked.constructed().get(0);
            verify(oosMock, times(1)).close();
            verify(client).addInfo(contains(CLIENT_ID + "connection closed"));
        }
    }
}
