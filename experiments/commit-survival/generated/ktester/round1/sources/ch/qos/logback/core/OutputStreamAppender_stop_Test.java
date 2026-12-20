import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.Encoder;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_stop_Test {

    @Mock
//     Context mockContext;

    @Mock
    Encoder<Object> mockEncoder;

    @Mock
    OutputStream mockOutputStream;

    /**
     * Shared spy instance used by the tests.
     */
//     OutputStreamAppender<Object> appenderSpy;

//     class BadSuperStopAppender extends OutputStreamAppender<Object> {

//         @Override
//         public void stop() {
//             super.stop();
//         }

//         @Override
//         protected void stopInternal() {
//             throw new RuntimeException("super stop failure");
//         }
    }

//     class BadSuperStopErrorAppender extends OutputStreamAppender<Object> {

//         @Override
//         public void stop() {
//             super.stop();
//         }

//         @Override
//         protected void stopInternal() {
//             throw new AssertionError("super stop error");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test.
//         OutputStreamAppender<Object> realAppender = new OutputStreamAppender<>();
        appenderSpy = spy(realAppender);
        // Wire the required dependencies.
        appenderSpy.setContext(mockContext);
        appenderSpy.setEncoder(mockEncoder);
        appenderSpy.setOutputStream(mockOutputStream);
        // The mock encoder does nothing when started.
        doNothing().when(mockEncoder).start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so the lock is released.
        if (appenderSpy.isStarted()) {
            appenderSpy.stop();
        }
        // Verify that the lock is free for the next test.
        ReentrantLock lock = (ReentrantLock) getField(appenderSpy, "streamWriteLock");
        assertTrue(lock.tryLock(), "Lock must be released after each test");
        lock.unlock();
    }

    /**
     * Helper to read a private field via reflection.
     */
    private static Object getField(Object target, String name) {
        try {
            var field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void stop_whenAppenderNotStarted_doesNothing() {
        assertFalse(appenderSpy.isStarted(), "Appender should be not started before stop()");
        appenderSpy.stop();
        verify(appenderSpy, never()).closeOutputStream();
        verifyNoInteractions(mockOutputStream);
        assertFalse(appenderSpy.isStarted(), "Appender must remain not started after stop()");
    }

    @Test
    void stop_whenAppenderStarted_closesStreamAndStops() throws Exception {
        appenderSpy.start();
        assertTrue(appenderSpy.isStarted(), "Appender should be started before stop()");
        clearInvocations(appenderSpy, mockOutputStream);
        appenderSpy.stop();
        verify(appenderSpy, times(1)).closeOutputStream();
        verify(mockOutputStream, times(1)).close();
        assertFalse(appenderSpy.isStarted(), "Appender must be stopped after stop()");
    }

    @Test
    void stop_whenAppenderStarted_performsShutdown() throws Exception {
        appenderSpy.start();
        assertTrue(appenderSpy.isStarted(), "Appender should be started");
        clearInvocations(appenderSpy, mockOutputStream);
        appenderSpy.stop();
        verify(appenderSpy, times(1)).closeOutputStream();
        verify(mockOutputStream, times(1)).close();
        assertFalse(appenderSpy.isStarted(), "Appender must be stopped");
    }

    @Test
    void stop_whenCloseOutputStreamThrowsRuntimeException_lockIsReleasedAndExceptionBubbles() throws Exception {
        appenderSpy.start();
        doThrow(new RuntimeException("boom")).when(appenderSpy).closeOutputStream();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appenderSpy.stop(), "RuntimeException from closeOutputStream must propagate");
        assertEquals("boom", ex.getMessage());
        ReentrantLock lock = (ReentrantLock) getField(appenderSpy, "streamWriteLock");
        assertTrue(lock.tryLock(), "Lock must be released after exception");
        lock.unlock();
        // The appender remains started because the shutdown did not complete.
        assertTrue(appenderSpy.isStarted(), "Appender should remain started when close fails");
    }

    @Test
    void stop_whenCloseOutputStreamThrowsError_lockIsReleasedAndErrorBubbles() throws Exception {
        appenderSpy.start();
        doThrow(new AssertionError("assertion failure")).when(appenderSpy).closeOutputStream();
        AssertionError err = assertThrows(AssertionError.class, () -> appenderSpy.stop(), "Error from closeOutputStream must propagate");
        assertEquals("assertion failure", err.getMessage());
        ReentrantLock lock = (ReentrantLock) getField(appenderSpy, "streamWriteLock");
        assertTrue(lock.tryLock(), "Lock must be released after Error");
        lock.unlock();
        assertTrue(appenderSpy.isStarted(), "Appender should remain started after Error");
    }

//     @Test
//     void stop_whenSuperStopThrowsRuntimeException_lockIsReleasedAndExceptionBubbles() throws Exception {
//         // Subclass that throws from stopInternal (called by the superclass stop()).
//         BadSuperStopAppender real = new BadSuperStopAppender();
//         OutputStreamAppender<Object> spy = spy(real);
//         spy.setContext(mockContext);
//         spy.setEncoder(mockEncoder);
//         spy.setOutputStream(mockOutputStream);
//         doNothing().when(mockEncoder).start();
//         spy.start();
//         assertTrue(spy.isStarted());
//         RuntimeException ex = assertThrows(RuntimeException.class, spy::stop, "RuntimeException from super.stop must propagate");
//         assertEquals("super stop failure", ex.getMessage());
//         verify(spy, times(1)).closeOutputStream();
//         verify(mockOutputStream, times(1)).close();
//         ReentrantLock lock = (ReentrantLock) getField(spy, "streamWriteLock");
//         assertTrue(lock.tryLock(), "Lock must be released after super.stop exception");
//         lock.unlock();
//         // The superclass clears the started flag before propagating the exception.
//         assertFalse(spy.isStarted(), "Appender should be marked stopped even if super.stop throws");
//     }

//     @Test
//     void stop_whenSuperStopThrowsError_lockIsReleasedAndErrorBubbles() throws Exception {
//         BadSuperStopErrorAppender real = new BadSuperStopErrorAppender();
//         OutputStreamAppender<Object> spy = spy(real);
//         spy.setContext(mockContext);
//         spy.setEncoder(mockEncoder);
//         spy.setOutputStream(mockOutputStream);
//         doNothing().when(mockEncoder).start();
//         spy.start();
//         assertTrue(spy.isStarted());
//         AssertionError err = assertThrows(AssertionError.class, spy::stop, "Error from super.stop must propagate");
//         assertEquals("super stop error", err.getMessage());
//         verify(spy, times(1)).closeOutputStream();
//         verify(mockOutputStream, times(1)).close();
//         ReentrantLock lock = (ReentrantLock) getField(spy, "streamWriteLock");
//         assertTrue(lock.tryLock(), "Lock must be released after super.stop Error");
//         lock.unlock();
//         assertFalse(spy.isStarted(), "Appender should be marked stopped even if super.stop throws Error");
//     }

    @Test
    void stop_holdsLockDuringShutdown_preventsConcurrentWrites() throws Exception {
        // Make closeOutputStream block for a short period.
        CountDownLatch closeStarted = new CountDownLatch(1);
        CountDownLatch closeCanProceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            closeStarted.countDown();
            closeCanProceed.await(5, TimeUnit.SECONDS);
            return null;
        }).when(appenderSpy).closeOutputStream();
        appenderSpy.start();
        assertTrue(appenderSpy.isStarted());
        Thread contender = new Thread(() -> {
            ReentrantLock lock = (ReentrantLock) getField(appenderSpy, "streamWriteLock");
            lock.lock();
            try {
                // No‑op – just acquire and release.
            } finally {
                lock.unlock();
            }
        });
        Thread stopper = new Thread(appenderSpy::stop);
        stopper.start();
        // Wait until closeOutputStream() is entered (i.e., lock is held).
        assertTrue(closeStarted.await(2, TimeUnit.SECONDS), "closeOutputStream should have started");
        contender.start();
        Thread.sleep(200);
        assertTrue(contender.isAlive(), "Contender thread must be blocked while stop holds the lock");
        // Allow closeOutputStream() to finish.
        closeCanProceed.countDown();
        stopper.join(2000);
        contender.join(2000);
        verify(appenderSpy, times(1)).closeOutputStream();
        verify(mockOutputStream, times(1)).close();
        assertFalse(appenderSpy.isStarted(), "Appender must be stopped after stop()");
    }
}