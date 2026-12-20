import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setOutputStream_Test {

//     private OutputStreamAppender<Object> appender;

//     private ContextBase context;

//     class ThrowingAppender extends OutputStreamAppender<Object> {

//         @Override
//         protected void closeOutputStream() {
//             throw new RuntimeException("simulated close failure");
//         }
    }

//     class ExceptionThrowingAppender extends OutputStreamAppender<Object> {

//         @Override
//         protected void closeOutputStream() {
//             throw new IllegalStateException("forced failure");
//         }
    }

//     class ThrowingAppender extends OutputStreamAppender<Object> {

        @Override
        protected void closeOutputStream() {
            throw new RuntimeException("simulated close failure");
        }
    }

//     class ExceptionThrowingAppender extends OutputStreamAppender<Object> {

        @Override
        protected void closeOutputStream() {
            throw new IllegalStateException("forced failure");
        }
    }

    /* --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
//         context = new ContextBase();
//         appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that any internal resources are released.
        appender.stop();
    }

    @Test
    void setOutputStream_closesPreviousStream_andUpdatesReference(@Mock OutputStream first, @Mock OutputStream second) {
        // First assignment – there is no previous stream, so nothing should be closed.
        appender.setOutputStream(first);
        verifyNoInteractions(first);
        assertSame(first, appender.getOutputStream(), "The appender should return the stream that was just set.");
        // Second assignment – the first stream must be closed.
        appender.setOutputStream(second);
        verify(first, times(1)).close();
        verifyNoMoreInteractions(first);
        assertSame(second, appender.getOutputStream(), "After a second call, getOutputStream() must return the new stream.");
    }

    @Test
    void setOutputStream_withNullClosesExistingStream(@Mock OutputStream existing) {
        // Set an initial stream.
        appender.setOutputStream(existing);
        verifyNoInteractions(existing);
        // Now set a null stream – the existing one should be closed.
        appender.setOutputStream(null);
        verify(existing, times(1)).close();
        verifyNoMoreInteractions(existing);
        // The getter should now return null.
        assertNull(appender.getOutputStream(), "When setOutputStream(null) is called, getOutputStream() must return null.");
    }

    @Test
    void setOutputStream_multipleCallsCloseEachPreviousStream(@Mock OutputStream first, @Mock OutputStream second, @Mock OutputStream third) {
        // Chain three assignments and verify that each previous stream is closed exactly once.
        appender.setOutputStream(first);
        appender.setOutputStream(second);
        verify(first, times(1)).close();
        appender.setOutputStream(third);
        verify(second, times(1)).close();
        // The current stream should be the third one.
        assertSame(third, appender.getOutputStream(), "The most recent stream should be returned by getOutputStream().");
    }

    /**
     * Verify that a fresh, non‑null {@link OutputStream} is stored and retrievable.
     */
    @Test
    void testSetOutputStreamAssignsNewStream() {
        OutputStream os = new ByteArrayOutputStream();
        appender.setOutputStream(os);
        assertSame(os, appender.getOutputStream(), "The appender must hold the exact OutputStream instance that was set.");
    }

    /**
     * Ensure that the lock is released even if {@code closeOutputStream()} throws.
     *
     * <p>We create a subclass that overrides {@code closeOutputStream()} to throw a
     * {@link RuntimeException}. After invoking {@code setOutputStream}, we inspect
     * the {@code streamWriteLock} via reflection and assert that it is not held.
     */
//     @Test
//     void testSetOutputStreamLockIsReleasedEvenIfCloseThrows() throws Exception {
//         // Subclass that throws from closeOutputStream()
//         class ThrowingAppender extends OutputStreamAppender<Object> {
// 
//             @Override
//             protected void closeOutputStream() {
//                 throw new RuntimeException("simulated close failure");
//             }
//         }
//         OutputStreamAppender<Object> throwingAppender = new ThrowingAppender();
//         throwingAppender.setContext(new ContextBase());
//         // First, set an initial stream so that closeOutputStream() will be invoked.
//         OutputStream first = mock(OutputStream.class);
//         throwingAppender.setOutputStream(first);
//         verifyNoInteractions(first);
//         // Now call setOutputStream again – this should trigger the exception.
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingAppender.setOutputStream(new ByteArrayOutputStream()));
//         assertEquals("simulated close failure", ex.getMessage());
//         // Use reflection to obtain the lock and verify it is not locked.
//         Field lockField = OutputStreamAppender.class.getDeclaredField("streamWriteLock");
//         lockField.setAccessible(true);
//         ReentrantLock lock = (ReentrantLock) lockField.get(throwingAppender);
//         assertFalse(lock.isLocked(), "Lock must be released even when closeOutputStream throws");
//     }

    /**
     * Simulate concurrent calls to {@code setOutputStream}. The test checks that
     * only one thread can be inside the critical section at a time and that the
     * final state of the appender is consistent.
     */
    @Test
    void testSetOutputStreamConcurrentCalls() throws Exception {
        // Two distinct streams
        OutputStream streamA = mock(OutputStream.class, "streamA");
        OutputStream streamB = mock(OutputStream.class, "streamB");
        // Latch to start both threads simultaneously
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(2);
        Runnable taskA = () -> {
            ready.countDown();
            try {
                start.await();
                appender.setOutputStream(streamA);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                done.countDown();
            }
        };
        Runnable taskB = () -> {
            ready.countDown();
            try {
                start.await();
                appender.setOutputStream(streamB);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                done.countDown();
            }
        };
        Thread t1 = new Thread(taskA);
        Thread t2 = new Thread(taskB);
        t1.start();
        t2.start();
        // Wait until both threads are ready, then release them together.
        ready.await();
        start.countDown();
        // Wait for both to finish.
        done.await();
        // Exactly one of the streams should be the final reference.
        OutputStream finalStream = appender.getOutputStream();
        assertTrue(finalStream == streamA || finalStream == streamB, "Final stream must be either streamA or streamB");
        // Verify that at most one close() per stream occurred.
        verify(streamA, atMost(1)).close();
        verify(streamB, atMost(1)).close();
        // Exactly one close() should have been performed in total.
        long totalCloses = mockingDetails(streamA).getInvocations().stream().filter(i -> i.getMethod().getName().equals("close")).count() + mockingDetails(streamB).getInvocations().stream().filter(i -> i.getMethod().getName().equals("close")).count();
        assertEquals(1, totalCloses, "Exactly one close() should have been performed.");
    }

    /**
     * Verify that an exception thrown from {@code closeOutputStream()} propagates
     * to the caller of {@code setOutputStream}.
     */
//     @Test
//     void testSetOutputStreamPropagatesExceptionFromCloseOutputStream() {
//         class ExceptionThrowingAppender extends OutputStreamAppender<Object> {
// 
//             @Override
//             protected void closeOutputStream() {
//                 throw new IllegalStateException("forced failure");
//             }
//         }
//         OutputStreamAppender<Object> exceptionAppender = new ExceptionThrowingAppender();
//         exceptionAppender.setContext(new ContextBase());
//         // First set a stream so that the overridden closeOutputStream() will be invoked on the second call.
//         OutputStream first = mock(OutputStream.class);
//         exceptionAppender.setOutputStream(first);
//         verifyNoInteractions(first);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> exceptionAppender.setOutputStream(new ByteArrayOutputStream()));
//         assertEquals("forced failure", thrown.getMessage());
//     }
}