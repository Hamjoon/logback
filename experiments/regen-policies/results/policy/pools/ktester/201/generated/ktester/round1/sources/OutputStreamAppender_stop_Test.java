import ch.qos.logback.core.encoder.Encoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.OutputStreamAppender;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_stop_Test {

    private Context context;

    @Mock
    private Encoder<Object> mockEncoder;

    @Mock
    private OutputStream mockOutputStream;

    /**
     * Sub‑class that throws a RuntimeException from {@code closeOutputStream}.
     */
    class ThrowingAppender extends OutputStreamAppender<Object> {

        @Override
        protected void closeOutputStream() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Sub‑class that throws an {@link Error} from {@code closeOutputStream}.
     */
    class ErrorThrowingAppender extends OutputStreamAppender<Object> {

        @Override
        protected void closeOutputStream() {
            throw new AssertionError("critical error");
        }
    }

    /**
     * Sub‑class that wraps a checked exception into a {@link RuntimeException}.
     */
    class WrappedExceptionAppender extends OutputStreamAppender<Object> {

        @Override
        protected void closeOutputStream() {
            try {
                throw new IOException("IO failure");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Testable subclass that makes {@code closeOutputStream} public so that it can be
     * verified with Mockito.
     */
    class TestableAppender extends OutputStreamAppender<Object> {

        @Override
        public void closeOutputStream() {
            super.closeOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // Encoder mock: start/stop are harmless.
        doNothing().when(mockEncoder).start();
        doNothing().when(mockEncoder).stop();
        // OutputStream mock: close is harmless.
//         doNothing().when(mockOutputStream).close();
    }

    /* --------------------------------------------------------------------- */
    private static void setLock(OutputStreamAppender<?> appender, ReentrantLock newLock) throws Exception {
        Field lockField = OutputStreamAppender.class.getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        lockField.set(appender, newLock);
    }

    /**
     * When the appender has not been started, {@code stop()} should return
     * immediately without attempting to close the output stream or invoking
     * {@code closeOutputStream()}.
     */
//     @Test
//     void stopWhenNotStarted() {
//         TestableAppender appender = new TestableAppender();
//         appender.setContext(context);
//         appender.setEncoder(mockEncoder);
//         appender.setOutputStream(mockOutputStream);
//         // Spy to be able to verify protected method calls.
//         TestableAppender spyAppender = spy(appender);
//         // Appender is *not* started.
//         assertFalse(spyAppender.isStarted(), "Appender should be not started before stop()");
//         spyAppender.stop();
//         // Verify that the protected closeOutputStream() was never invoked.
//         verify(spyAppender, never()).closeOutputStream();
//         // Verify that the underlying OutputStream was never closed.
//         verify(mockOutputStream, never()).close();
//         // Still not started.
//         assertFalse(spyAppender.isStarted(), "Appender should remain not started after stop()");
//     }

    /**
     * When the appender is started, {@code stop()} must:
     * <ul>
     *   <li>Acquire the write lock, close the output stream, and release the lock.</li>
     *   <li>Invoke the protected {@code closeOutputStream()} method.</li>
     *   <li>Mark the appender as stopped.</li>
     * </ul>
     */
//     @Test
//     void stopWhenStarted() {
//         TestableAppender appender = new TestableAppender();
//         appender.setContext(context);
//         appender.setEncoder(mockEncoder);
//         appender.setOutputStream(mockOutputStream);
//         // Start the appender – this will call encoder.start() internally.
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should be started before stop()");
//         // Spy to verify protected method invocation.
//         TestableAppender spyAppender = spy(appender);
//         spyAppender.stop();
//         // Verify that the protected method was called exactly once.
//         verify(spyAppender, times(1)).closeOutputStream();
//         // Verify that the underlying OutputStream was closed.
//         verify(mockOutputStream, times(1)).close();
//         // After stop the appender must be marked as not started.
//         assertFalse(spyAppender.isStarted(), "Appender should be stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenCloseOutputStreamThrowsRuntimeException() throws Exception {
        ThrowingAppender appender = new ThrowingAppender();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOutputStream);
        appender.start();
        // Replace the real lock with a spy so we can assert unlock() is called.
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLock(appender, lockSpy);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, appender::stop, "RuntimeException from closeOutputStream() must propagate");
        assertEquals("boom", thrown.getMessage());
        // super.stop() must NOT be invoked – we verify by checking the started flag.
        assertTrue(appender.isStarted(), "Appender must stay started when closeOutputStream() fails");
        // Verify lock was released even though an exception was thrown.
        verify(lockSpy, times(1)).lock();
        verify(lockSpy, times(1)).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenCloseOutputStreamThrowsError() throws Exception {
        ErrorThrowingAppender appender = new ErrorThrowingAppender();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOutputStream);
        appender.start();
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLock(appender, lockSpy);
        AssertionError err = assertThrows(AssertionError.class, appender::stop, "Error from closeOutputStream() must propagate");
        assertEquals("critical error", err.getMessage());
        assertTrue(appender.isStarted(), "Appender must stay started after an Error");
        verify(lockSpy, times(1)).lock();
        verify(lockSpy, times(1)).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void stopWhenCloseOutputStreamThrowsWrappedCheckedException() throws Exception {
        WrappedExceptionAppender appender = new WrappedExceptionAppender();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOutputStream);
        appender.start();
        ReentrantLock lockSpy = spy(new ReentrantLock());
        setLock(appender, lockSpy);
        RuntimeException re = assertThrows(RuntimeException.class, appender::stop, "Wrapped checked exception must propagate as RuntimeException");
        assertTrue(re.getCause() instanceof IOException);
        assertEquals("IO failure", re.getCause().getMessage());
        assertTrue(appender.isStarted(), "Appender must stay started after exception");
        verify(lockSpy, times(1)).lock();
        verify(lockSpy, times(1)).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void lockAcquisitionOrderAndReleaseGuarantee() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOutputStream);
        appender.start();
        // Replace the real lock with a mock that records calls.
        ReentrantLock lockMock = mock(ReentrantLock.class);
        // make lock() and unlock() do nothing (no deadlock)
        doNothing().when(lockMock).lock();
        doNothing().when(lockMock).unlock();
        setLock(appender, lockMock);
        // Spy to verify the order of method invocations.
        TestableAppender spyAppender = spy(appender);
        // Use an InOrder verifier that includes the lock mock and the spy.
        InOrder inOrder = inOrder(lockMock, spyAppender);
        spyAppender.stop();
        // Expected order: lock, closeOutputStream, unlock.
        inOrder.verify(lockMock).lock();
        inOrder.verify(spyAppender).closeOutputStream();
        assertFalse(spyAppender.isStarted(), "Appender must be stopped after stop()");
        inOrder.verify(lockMock).unlock();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void concurrentStopInvocations() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOutputStream);
        appender.start();
        // Replace the lock with a real ReentrantLock to allow real blocking.
        ReentrantLock realLock = new ReentrantLock();
        setLock(appender, realLock);
        // Spy to count closeOutputStream invocations.
        TestableAppender spyAppender = spy(appender);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable stopTask = () -> {
            try {
                // ensure both threads start at the same time
                startLatch.await();
                spyAppender.stop();
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(stopTask);
        executor.submit(stopTask);
        // Release both threads.
        startLatch.countDown();
        // Wait for both to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Both stop() calls should finish");
        // closeOutputStream() should have been called exactly twice (once per thread).
        verify(spyAppender, times(2)).closeOutputStream();
        // The underlying OutputStream close() should also be called twice.
        verify(mockOutputStream, times(2)).close();
        // After both invocations the appender must be stopped.
        assertFalse(spyAppender.isStarted(), "Appender should be stopped after concurrent stop() calls");
        executor.shutdownNow();
    }
}