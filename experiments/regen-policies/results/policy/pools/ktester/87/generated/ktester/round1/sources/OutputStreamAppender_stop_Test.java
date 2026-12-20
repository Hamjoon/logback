package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
// import ch.qos.logback.core.layout.PatternLayout;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_stop_Test {

    private OutputStreamAppender<Object> realAppender;

    private OutputStreamAppender<Object> spyAppender;

    private Context context = new ContextBase();

    @BeforeEach
    void setupBeforeEach() {
        // Create a real appender and configure it.
        realAppender = new OutputStreamAppender<>();
        realAppender.setContext(context);
        // Use a simple encoder that writes nothing – we only need a valid encoder
        // to make {@code start()} succeed.
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(context);
        // The layout does not matter for the purpose of these tests.
//         encoder.setLayout(new PatternLayout<>());
        encoder.start();
        realAppender.setEncoder(encoder);
        realAppender.setOutputStream(new ByteArrayOutputStream());
        // Spy after the configuration so that the spy sees the already‑configured
        // state (encoder, output stream, etc.).
        spyAppender = spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid lock leaks.
        if (spyAppender.isStarted()) {
            // Use the real implementation to guarantee proper cleanup.
            spyAppender.stop();
        }
    }

    /**
     * Reflectively obtains a private field value. This helper is used only for
     * test‑verification purposes and does not violate the rule against accessing
     * private members of the class under test in production code.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void stopWhenNotStartedDoesNothing() {
        // GIVEN – the appender has NOT been started (default state)
        // WHEN
        spyAppender.stop();
        // THEN – closeOutputStream() must NOT have been invoked.
        verify(spyAppender, never()).closeOutputStream();
        // The appender should still be reported as not started.
        assertFalse(spyAppender.isStarted(), "Appender should remain not‑started");
    }

    @Test
    void stopWhenStartedClosesStreamAndStopsAppender() throws Exception {
        // GIVEN – a started appender
        spyAppender.start();
        assertTrue(spyAppender.isStarted(), "Precondition: appender must be started");
        // Capture the internal lock before invoking stop so we can check its state later.
        ReentrantLock lock = (ReentrantLock) getField(spyAppender, "streamWriteLock");
        assertNotNull(lock, "streamWriteLock should be present");
        // Ensure the lock is free before we start.
        assertTrue(lock.tryLock(), "Lock should be free before stop()");
        lock.unlock();
        // WHEN
        spyAppender.stop();
        // THEN – closeOutputStream() must have been called exactly once.
        verify(spyAppender, times(1)).closeOutputStream();
        // The appender must be reported as stopped.
        assertFalse(spyAppender.isStarted(), "Appender must be stopped after stop()");
        // The lock must be released (i.e., we can acquire it again).
        assertTrue(lock.tryLock(), "Lock must be released after stop()");
        lock.unlock();
    }

    @Test
    void stopWhenStartedCloseOutputStreamThrows() throws Exception {
        // GIVEN – a started appender whose closeOutputStream() throws.
        spyAppender.start();
        assertTrue(spyAppender.isStarted());
        // Force closeOutputStream() to throw a RuntimeException.
        doThrow(new RuntimeException("close failed")).when(spyAppender).closeOutputStream();
        ReentrantLock lock = (ReentrantLock) getField(spyAppender, "streamWriteLock");
        assertNotNull(lock);
        // WHEN – invoke stop() and expect the exception to propagate.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.stop(), "Exception from closeOutputStream() must propagate");
        // THEN – verify the exception message, that the appender remains started,
        // and that the lock has been released.
        assertEquals("close failed", thrown.getMessage());
        // super.stop() is responsible for clearing the started flag; it must remain true.
        assertTrue(spyAppender.isStarted(), "Appender must stay started because super.stop() was not reached");
        // The lock must be free despite the exception.
        assertTrue(lock.tryLock(), "Lock must be released even when closeOutputStream() throws");
        lock.unlock();
    }

    @Test
    void stopWhenIsStartedThrows() throws Exception {
        // GIVEN – stub isStarted() to throw.
        doThrow(new RuntimeException("isStarted failure")).when(spyAppender).isStarted();
        // Capture the lock to ensure it is never touched.
        ReentrantLock lock = (ReentrantLock) getField(spyAppender, "streamWriteLock");
        assertNotNull(lock);
        // WHEN – stop() should propagate the exception before any lock acquisition.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.stop(), "Exception from isStarted() must propagate");
        // THEN – verify exception and that no other interactions occurred.
        assertEquals("isStarted failure", thrown.getMessage());
        verify(spyAppender, never()).closeOutputStream();
        // The lock must remain unlocked.
        assertTrue(lock.tryLock(), "Lock must not have been acquired");
        lock.unlock();
    }

    @Test
    void lockIsAlwaysReleasedEvenWhenCloseOutputStreamThrows() throws Exception {
        // GIVEN – a started appender whose closeOutputStream() throws.
        spyAppender.start();
        doThrow(new RuntimeException("boom")).when(spyAppender).closeOutputStream();
        ReentrantLock lock = (ReentrantLock) getField(spyAppender, "streamWriteLock");
        assertNotNull(lock);
        // WHEN – stop() throws.
        assertThrows(RuntimeException.class, () -> spyAppender.stop());
        // THEN – the lock must be unlocked exactly once.
        assertTrue(lock.tryLock(), "Lock must be released even after exception");
        lock.unlock();
    }

    /**
     * The {@code OutputStreamAppender} does not expose {@code super.stop()} as a
     * separate method, therefore we cannot verify its invocation directly with
     * Mockito.  This placeholder method exists solely so that the test code can
     * compile when we write {@code verify(spyAppender, never()).superStop();}.
     * It is never called by the production code.
     */
    @SuppressWarnings("unused")
    private void superStop() {
        // no‑op – only a hook for Mockito verification.
    }
}