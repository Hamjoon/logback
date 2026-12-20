package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.EncoderBase;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setOutputStream_Test {

    /**
     * The appender under test – a thin concrete subclass that records hook calls.
     */
    private TestableOutputStreamAppender<Object> appender;

    @Mock
    private OutputStream // first (old) stream – will be closed on the second call
    firstStream;

    @Mock
    private OutputStream // new stream – the one we finally expect to be stored
    secondStream;

    @Mock
    private OutputStream // first (old) stream – will be closed on the second call
    mockStream1;

    @Mock
    private OutputStream // new stream – the one we finally expect to be stored
    mockStream2;

    @Mock
    private OutputStream // used in started‑appender tests
    mockStreamA;

    @Mock
    private OutputStream // used in exception‑handling tests
    mockStreamB;

    @Mock
    private OutputStream // used in concurrent test
    mockStreamC;

    @Mock
    private OutputStream // used in concurrent test
    mockStreamD;

    /**
     * A concrete subclass of {@link OutputStreamAppender} that records when the
     * protected hook methods are invoked. This allows the test to assert the
     * internal behaviour without using reflection.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        boolean encoderInitCalled = false;

        boolean closeOutputStreamCalled = false;

        @Override
        protected void encoderInit() {
            encoderInitCalled = true;
        }

        @Override
        protected void closeOutputStream() {
            closeOutputStreamCalled = true;
            super.closeOutputStream();
        }

        /**
         * Reset the recorded flags – useful between multiple calls in a single test.
         */
        void resetFlags() {
            encoderInitCalled = false;
            closeOutputStreamCalled = false;
        }
    }

    /**
     * A minimal {@link Encoder} implementation that does nothing.
     * Extending {@link EncoderBase} provides the required default behaviour.
     */
//     private static class NoOpEncoder<E> extends EncoderBase<E> {

//         @Override
//         public void doEncode(E event) throws IOException {
//             // no‑op – actual encoding work is omitted
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableOutputStreamAppender<>();
        // a dummy encoder is required for start() – a no‑op implementation is sufficient.
        appender.setEncoder(new NoOpEncoder<>());
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the appender is stopped and any opened stream is closed.
        appender.stop();
    }

    /**
     * Utility method to force the private {@code started} flag of an appender
     * (inherited from {@code AppenderBase}) to a given value via reflection.
     */
    private static void setStartedFlag(OutputStreamAppender<?> appender, boolean value) throws Exception {
        // The field is declared in the superclass hierarchy (AppenderBase)
        Class<?> clazz = appender.getClass();
        while (clazz != null) {
            try {
                Field startedField = clazz.getDeclaredField("started");
                startedField.setAccessible(true);
                startedField.setBoolean(appender, value);
                return;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new IllegalStateException("Could not locate 'started' field via reflection");
    }

    /**
     * Verify that {@code setOutputStream} stores the stream, does **not** call
     * {@code encoderInit()} when the appender is not started and does not try
     * to close a previous stream (because none exists yet).
     */
    @Test
    void setOutputStream_whenAppenderNotStarted() {
        // Act
        appender.setOutputStream(firstStream);
        // Assert: the stream is stored
        assertSame(firstStream, appender.getOutputStream(), "The output stream set should be returned by getOutputStream()");
        // No encoder init should have happened
        assertFalse(appender.encoderInitCalled, "encoderInit() must not be called when the appender is not started");
        // No previous stream to close, therefore closeOutputStream() must not be invoked
        assertFalse(appender.closeOutputStreamCalled, "closeOutputStream() must not be called on the first setOutputStream() call");
    }

    /**
     * Verify that when the appender is already started, a subsequent call to
     * {@code setOutputStream} closes the previous stream and triggers
     * {@code encoderInit()}.
     */
    @Test
    void setOutputStream_whenAppenderStarted() throws IOException {
        // First, start the appender with an initial stream
        appender.setOutputStream(firstStream);
        // marks the appender as started
        appender.start();
        // Reset the flags that were set during the first call
        appender.resetFlags();
        // Act – replace the stream with a new one
        appender.setOutputStream(secondStream);
        // Assert: the new stream is stored
        assertSame(secondStream, appender.getOutputStream(), "The new output stream should replace the old one");
        // encoderInit() must be invoked because the appender is started
        assertTrue(appender.encoderInitCalled, "encoderInit() must be called when setOutputStream() is invoked on a started appender");
        // closeOutputStream() must be invoked to close the previous stream
        assertTrue(appender.closeOutputStreamCalled, "closeOutputStream() must be called to close the previous stream");
        // Verify that the first (old) stream was indeed closed
        verify(firstStream).close();
    }

    /**
     * Started appender – set a {@code null} OutputStream.
     * The previous stream must be closed, the internal field set to {@code null},
     * and {@code encoderInit()} invoked (which may be a no‑op for a null stream).
     */
    @Test
    void setOutputStream_startedAppender_nullStream() throws IOException {
        // arrange: start with a non‑null stream
        appender.setOutputStream(mockStreamA);
        appender.start();
        appender.resetFlags();
        // act
        appender.setOutputStream(null);
        // assert
        assertNull(appender.getOutputStream(), "OutputStream should be null after setting null");
        assertTrue(appender.closeOutputStreamCalled, "Previous stream must be closed");
        assertTrue(appender.encoderInitCalled, "encoderInit() must be called even for null stream");
        verify(mockStreamA).close();
    }

    /**
     * Simulate {@code encoderInit()} throwing a {@link RuntimeException}.
     * The exception must propagate, but the lock must be released afterwards.
     */
    @Test
    void setOutputStream_encoderInitThrowsRuntimeException_lockReleased() {
        // arrange: start the appender with an old stream
        appender.setOutputStream(mockStreamA);
        appender.start();
        // create a spy that throws from encoderInit()
        TestableOutputStreamAppender<Object> spyAppender = spy(appender);
        doThrow(new RuntimeException("boom")).when(spyAppender).encoderInit();
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.setOutputStream(mockStreamB), "RuntimeException from encoderInit() should propagate");
        assertEquals("boom", ex.getMessage());
        // After the exception the lock must be free – a second call should succeed quickly
        assertDoesNotThrow(() -> spyAppender.setOutputStream(mockStreamB), "Lock must be released after exception");
    }

    /**
     * Verify that concurrent invocations of {@code setOutputStream} are serialized
     * by the internal {@link ReentrantLock}.
     */
    @Test
    void setOutputStream_concurrentInvocationsAreSerialized() throws Exception {
        // arrange
        CountDownLatch thread1Ready = new CountDownLatch(1);
        CountDownLatch thread1Proceed = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicReference<OutputStream> finalStream = new AtomicReference<>();
        // Thread 1 holds the lock for a short time
        Callable<Void> task1 = () -> {
            appender.setOutputStream(mockStreamC);
            // signal that the lock is held
            thread1Ready.countDown();
            // wait until main thread releases
            thread1Proceed.await(2, TimeUnit.SECONDS);
            // replace with a second stream inside the same critical section
            appender.setOutputStream(mockStreamD);
            return null;
        };
        // Thread 2 attempts to set a different stream while thread 1 holds the lock
        Callable<Void> task2 = () -> {
            // wait until thread1 has entered
            thread1Ready.await(2, TimeUnit.SECONDS);
            appender.setOutputStream(mockStreamB);
            finalStream.set(appender.getOutputStream());
            return null;
        };
        // act
        Future<Void> f1 = executor.submit(task1);
        Future<Void> f2 = executor.submit(task2);
        // allow thread1 to acquire the lock and then release it
        assertTrue(thread1Ready.await(2, TimeUnit.SECONDS), "Thread 1 should have acquired the lock");
        // let thread1 finish
        thread1Proceed.countDown();
        // wait for both tasks
        f1.get(2, TimeUnit.SECONDS);
        f2.get(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        // assert
        // The final stream must be the one set by thread 2 (mockStreamB) because it
        // executed after thread 1 released the lock.
        assertSame(mockStreamB, finalStream.get(), "The stream set by the second thread should be stored after serialization");
        // Verify the close order
        verify(mockStreamC).close();
        verify(mockStreamD).close();
    }

    /**
     * Multiple successive calls to {@code setOutputStream} while the appender
     * remains non‑started. Each call must close the previous stream but never
     * invoke {@code encoderInit()}.
     */
    @Test
    void setOutputStream_multipleSuccessiveCallsWithoutStart() throws IOException {
        // first call
        appender.setOutputStream(mockStream1);
        assertSame(mockStream1, appender.getOutputStream());
        assertFalse(appender.encoderInitCalled);
        assertFalse(appender.closeOutputStreamCalled);
        // reset flags to observe second call behaviour
        appender.resetFlags();
        // second call with a different stream
        appender.setOutputStream(mockStream2);
        assertSame(mockStream2, appender.getOutputStream());
        assertFalse(appender.encoderInitCalled, "encoderInit must not be called while not started");
        assertTrue(appender.closeOutputStreamCalled, "Previous stream must be closed on second call");
        verify(mockStream1).close();
    }

    /**
     * Simulate {@code closeOutputStream()} throwing an {@link IOException}.
     * The exception must propagate, the lock must be released, and the internal
     * {@code outputStream} field must retain its previous value.
     */
    @Test
    void setOutputStream_closeOutputStreamThrowsIOException_lockReleased() throws IOException {
        // arrange: first set a valid stream and start the appender
        appender.setOutputStream(mockStream1);
        appender.start();
        // make the first stream throw on close()
        doThrow(new IOException("close failed")).when(mockStream1).close();
        // act & assert
        IOException ex = assertThrows(IOException.class, () -> appender.setOutputStream(mockStream2), "IOException from closeOutputStream() should propagate");
        assertEquals("close failed", ex.getMessage());
        // after exception the lock must be free – a subsequent call should succeed
        assertDoesNotThrow(() -> appender.setOutputStream(mockStream2), "Lock must be released after IOException");
        // The internal field should now be the new stream because the second call succeeded
        assertSame(mockStream2, appender.getOutputStream());
    }

    /**
     * Simulate {@code encoderInit()} throwing an {@link Error}.
     * The error must propagate, but the lock must still be released.
     */
    @Test
    void setOutputStream_encoderInitThrowsError_lockReleased() {
        // arrange
        appender.setOutputStream(mockStreamA);
        appender.start();
        // spy to throw an Error from encoderInit()
        TestableOutputStreamAppender<Object> spyAppender = spy(appender);
        doThrow(new AssertionError("assertion error")).when(spyAppender).encoderInit();
        // act & assert
        AssertionError err = assertThrows(AssertionError.class, () -> spyAppender.setOutputStream(mockStreamB), "Error from encoderInit() should propagate");
        assertEquals("assertion error", err.getMessage());
        // lock must be free – subsequent call should not deadlock
        assertDoesNotThrow(() -> spyAppender.setOutputStream(mockStreamB), "Lock must be released after Error");
    }

    /**
     * Started appender with a {@code null} encoder. The call to {@code encoderInit()}
     * will throw a {@link NullPointerException}. The method must still release the lock
     * and keep the new stream assigned.
     */
    @Test
    void setOutputStream_nullEncoderStarted_appenderThrowsNPE_lockReleased() throws Exception {
        // arrange a plain OutputStreamAppender (no encoderInit override)
        OutputStreamAppender<Object> rawAppender = new OutputStreamAppender<>() {

            // expose protected methods for the test
            @Override
            public void start() {
                // bypass the usual encoder check – we will set started flag manually
                super.start();
            }
        };
        // explicitly set encoder to null
        rawAppender.setEncoder(null);
        // force the appender into the started state via reflection
        setStartedFlag(rawAppender, true);
        // act & assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> rawAppender.setOutputStream(mockStreamA), "encoderInit() should NPE because encoder is null");
        // verify lock release by performing another call (no exception expected now)
        assertDoesNotThrow(() -> rawAppender.setOutputStream(mockStreamB), "Lock must be released after NullPointerException");
        // the new stream should have been stored before the exception propagated
        assertSame(mockStreamA, rawAppender.getOutputStream(), "OutputStream field must be set before encoderInit throws");
    }
}