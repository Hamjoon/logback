package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;

// <-- correct import
@ExtendWith(MockitoExtension.class)
class RemoteReceiverStreamClient_run_Test {

    /**
     * a simple serializable payload used by the tests
     */
    private static final String TEST_EVENT = "test event";

    /**
     * the client under test
     */
    private RemoteReceiverStreamClient client;

    /**
     * a real queue that the client will poll from
     */
    private BlockingQueue<Serializable> queue;

    /**
     * a mock Logback context used to capture info / error messages
     */
//     private MockContext mockContext;

    /**
     * a real output stream that captures what the client writes
     */
    private ByteArrayOutputStream baos;

    /**
     * A test‑specific {@link ObjectOutputStream} that records calls to
     * {@code writeObject}, {@code flush} and {@code reset}.  It can be
     * configured to throw an {@link IOException} on a particular method
     * invocation.
     */
    private static class RecordingObjectOutputStream extends ObjectOutputStream {

        final AtomicInteger writeCount = new AtomicInteger();

        final AtomicInteger flushCount = new AtomicInteger();

        final AtomicInteger resetCount = new AtomicInteger();

        /**
         * optional exception to be thrown on the next writeObject call
         */
        IOException writeException = null;

        /**
         * optional exception to be thrown on the next flush call
         */
        IOException flushException = null;

        /**
         * optional exception to be thrown on the next reset call
         */
        IOException resetException = null;

        /**
         * keep a reference to the underlying stream – we cannot use ObjectOutputStream.out
         */
        private final OutputStream delegate;

        RecordingObjectOutputStream(OutputStream out) throws IOException {
            super(out);
            this.delegate = out;
        }

        /**
         * ObjectOutputStream delegates the actual {@code writeObject} work to this
         * protected hook.  By overriding it we can count invocations and inject
         * failures while still performing normal serialization via a delegate
         * {@link ObjectOutputStream}.
         */
        @Override
        protected void writeObjectOverride(Object obj) throws IOException {
            writeCount.incrementAndGet();
            if (writeException != null) {
                IOException ex = writeException;
                writeException = null;
                throw ex;
            }
            // delegate to a fresh OOS that does not override writeObjectOverride
            new ObjectOutputStream(delegate).writeObject(obj);
        }

        @Override
        public void flush() throws IOException {
            flushCount.incrementAndGet();
            if (flushException != null) {
                IOException ex = flushException;
                flushException = null;
                throw ex;
            }
            super.flush();
        }

        @Override
        public void reset() throws IOException {
            resetCount.incrementAndGet();
            if (resetException != null) {
                IOException ex = resetException;
                resetException = null;
                throw ex;
            }
            super.reset();
        }
    }

    /**
     * Very small mock implementation of {@link ch.qos.logback.core.Context}
     * that records info and error messages.
     */
    private static class SimpleMockContext extends ch.qos.logback.core.ContextBase {

        private final List<String> infoList = new ArrayList<>();

        private final List<String> errorList = new ArrayList<>();

//         @Override
//         public void addInfo(String msg) {
//             infoList.add(msg);
//             super.addInfo(msg);
//         }

//         @Override
//         public void addError(String msg) {
//             errorList.add(msg);
//             super.addError(msg);
//         }

        List<String> getInfoList() {
            return infoList;
        }

        List<String> getErrorList() {
            return errorList;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh queue and context for every test
        queue = new LinkedBlockingQueue<>();
        mockContext = new SimpleMockContext();
        baos = new ByteArrayOutputStream();
        // create a spy so that we can stub the (now protected) createObjectOutputStream()
        RemoteReceiverStreamClient realClient = new RemoteReceiverStreamClient("testId", baos);
//         client = Mockito.spy(realClient);
        client.setContext(mockContext);
        client.setQueue(queue);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the client is closed in case a test exits early.
        client.close();
    }

    /**
     * Verifies that a single event offered to the client is written to the
     * underlying {@link OutputStream} and that the thread terminates cleanly.
     */
    @Test
    void testRunWritesSingleEvent() throws Exception {
        client.offer(TEST_EVENT);
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertFalse(t.isAlive(), "client thread should have terminated");
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals(TEST_EVENT, read);
        }
    }

    /**
     * Verifies that the client correctly handles a {@link SocketException}
     * thrown while creating the {@link ObjectOutputStream}. The exception should
     * be logged via {@code addInfo} and the client should shut down without
     * propagating the exception.
     */
    @Test
    void testRunHandlesSocketExceptionDuringStreamCreation() throws Exception {
        Socket mockSocket = mock(Socket.class);
        when(mockSocket.getOutputStream()).thenThrow(new SocketException("mock socket failure"));
        RemoteReceiverStreamClient realClient = new RemoteReceiverStreamClient("socketId", mockSocket);
        client = spy(realClient);
        client.setContext(mockContext);
        client.setQueue(queue);
        client.offer(TEST_EVENT);
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertFalse(t.isAlive(), "client thread should have terminated after SocketException");
        assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("socketId") && s.contains("java.net.SocketException")), "expected a log entry containing the SocketException");
    }

    /**
     * Verifies that an {@link IOException} occurring while writing an event is
     * caught and reported via {@code addError}, and that the client shuts down.
     */
    @Test
    void testRunHandlesIOExceptionDuringWrite() throws Exception {
        OutputStream flakyOut = new OutputStream() {

            private boolean firstWrite = true;

            @Override
            public void write(int b) throws IOException {
                if (firstWrite) {
                    firstWrite = false;
                    throw new IOException("simulated write failure");
                }
                // swallow after first failure
            }
        };
        RemoteReceiverStreamClient realClient = new RemoteReceiverStreamClient("ioId", flakyOut);
        client = spy(realClient);
        client.setContext(mockContext);
        client.setQueue(queue);
        client.offer(TEST_EVENT);
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertFalse(t.isAlive(), "client thread should have terminated after IOException");
        assertTrue(mockContext.getErrorList().stream().anyMatch(s -> s.contains("ioId") && s.contains("java.io.IOException")), "expected a log entry containing the IOException");
    }

    /**
     * Verifies that an {@link InterruptedException} thrown by {@code queue.take()}
     * causes the thread to exit gracefully.
     */
    @Test
    void testRunHandlesInterruptedExceptionFromQueue() throws Exception {
        BlockingQueue<Serializable> interruptingQueue = mock(BlockingQueue.class);
        when(interruptingQueue.take()).thenThrow(new InterruptedException("simulated interrupt"));
        RemoteReceiverStreamClient realClient = new RemoteReceiverStreamClient("intId", baos);
        client = spy(realClient);
        client.setContext(mockContext);
        client.setQueue(interruptingQueue);
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertFalse(t.isAlive(), "client thread should have terminated after InterruptedException");
        assertFalse(Thread.currentThread().isInterrupted(), "the test thread's interrupt status should not be polluted");
    }

//     @Test
//     void testRunCounterResetBranch() throws Exception {
//         RecordingObjectOutputStream recOos = new RecordingObjectOutputStream(baos);
//         doReturn(recOos).when(client).createObjectOutputStream();
//         int total = CoreConstants.OOS_RESET_FREQUENCY + 1;
//         for (int i = 0; i < total; i++) {
//             client.offer("event-" + i);
//         }
//         Thread t = new Thread(client);
//         t.start();
//         while (recOos.writeCount.get() < total) {
//             Thread.sleep(10);
//         }
//         t.interrupt();
//         t.join(1000);
//         assertEquals(1, recOos.resetCount.get(), "ObjectOutputStream.reset() must be invoked once after the threshold");
//         assertEquals(total, recOos.writeCount.get(), "All events must be written");
//         assertFalse(t.isAlive(), "client thread should have terminated");
//         assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("testId") && s.contains("connected")), "connection info should be logged");
//         assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("testId") && s.contains("connection closed")), "close info should be logged");
//     }

//     @Test
//     void testRunMultipleEventsBelowResetThreshold() throws Exception {
//         RecordingObjectOutputStream recOos = new RecordingObjectOutputStream(baos);
//         doReturn(recOos).when(client).createObjectOutputStream();
//         client.offer("e1");
//         client.offer("e2");
//         client.offer("e3");
//         Thread t = new Thread(client);
//         t.start();
//         while (recOos.writeCount.get() < 3) {
//             Thread.sleep(10);
//         }
//         t.interrupt();
//         t.join(1000);
//         assertEquals(0, recOos.resetCount.get(), "reset() must not be called when the count never reaches the threshold");
//         assertEquals(3, recOos.writeCount.get(), "exactly three events must be written");
//         assertEquals(3, recOos.flushCount.get(), "flush must be called after each write");
//     }

//     @Test
//     void testRunIOExceptionDuringWriteObject() throws Exception {
//         RecordingObjectOutputStream recOos = new RecordingObjectOutputStream(baos);
//         recOos.writeException = new IOException("forced writeObject failure");
//         doReturn(recOos).when(client).createObjectOutputStream();
//         client.offer("first");
//         // will trigger the exception
//         client.offer("second");
//         // should never be processed
//         client.offer("third");
//         Thread t = new Thread(client);
//         t.start();
//         t.join(1000);
//         assertTrue(mockContext.getErrorList().stream().anyMatch(s -> s.contains("testId") && s.contains("java.io.IOException")), "IOException from writeObject must be logged as error");
//         assertEquals(2, recOos.writeCount.get(), "writeObject should have been invoked twice (second throws)");
//         assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("connection closed")), "connection closed info must be logged");
//     }

//     @Test
//     void testRunIOExceptionDuringFlush() throws Exception {
//         RecordingObjectOutputStream recOos = new RecordingObjectOutputStream(baos);
//         recOos.flushException = new IOException("forced flush failure");
//         doReturn(recOos).when(client).createObjectOutputStream();
//         client.offer("only");
//         Thread t = new Thread(client);
//         t.start();
//         t.join(1000);
//         assertTrue(mockContext.getErrorList().stream().anyMatch(s -> s.contains("testId") && s.contains("java.io.IOException")), "IOException from flush must be logged as error");
//         assertEquals(1, recOos.writeCount.get(), "writeObject should have been called once");
//         assertEquals(1, recOos.flushCount.get(), "flush should have been called once and failed");
//     }

//     @Test
//     void testRunIOExceptionDuringReset() throws Exception {
//         RecordingObjectOutputStream recOos = new RecordingObjectOutputStream(baos);
//         recOos.resetException = new IOException("forced reset failure");
//         doReturn(recOos).when(client).createObjectOutputStream();
//         for (int i = 0; i < CoreConstants.OOS_RESET_FREQUENCY; i++) {
//             client.offer("e" + i);
//         }
//         Thread t = new Thread(client);
//         t.start();
//         t.join(1000);
//         assertTrue(mockContext.getErrorList().stream().anyMatch(s -> s.contains("testId") && s.contains("java.io.IOException")), "IOException from reset must be logged as error");
//         assertEquals(CoreConstants.OOS_RESET_FREQUENCY, recOos.writeCount.get(), "all events must have been written before reset");
//         assertEquals(1, recOos.resetCount.get(), "reset should have been attempted once");
//     }

    @Test
    void testRunRuntimeExceptionInsideLoop() throws Exception {
        BlockingQueue<Serializable> badQueue = mock(BlockingQueue.class);
        when(badQueue.take()).thenThrow(new NullPointerException("simulated NPE"));
        client.setQueue(badQueue);
        Thread t = new Thread(client);
        t.start();
        t.join(1000);
        assertTrue(mockContext.getErrorList().stream().anyMatch(s -> s.contains("testId") && s.contains("NullPointerException")), "RuntimeException from queue.take must be logged as error");
        assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("connection closed")), "connection closed info must be logged");
    }

//     @Test
//     void testRunFinallyBlockWhenObjectOutputStreamIsNull() throws Exception {
//         doReturn(null).when(client).createObjectOutputStream();
//         Thread t = new Thread(client);
//         t.start();
//         t.join(1000);
//         // Verify that CloseUtil.closeQuietly was NOT invoked (oos == null)
//         try (MockedStatic<CloseUtil> mockedClose = mockStatic(CloseUtil.class)) {
//             mockedClose.verifyNoInteractions();
//         }
//         assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("testId") && s.contains("connected")), "connection info must be logged");
//         assertTrue(mockContext.getInfoList().stream().anyMatch(s -> s.contains("testId") && s.contains("connection closed")), "close info must be logged");
//     }
}