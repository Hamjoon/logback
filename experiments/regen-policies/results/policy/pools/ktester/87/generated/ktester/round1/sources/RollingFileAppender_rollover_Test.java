package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
import ch.qos.logback.core.OutputStreamAppender;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_rollover_Test {

    private RollingFileAppender<Object> appender;

    private ContextBase context;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @TempDir
    Path temporaryFolder;

    /* --------------------------------------------------------------------- *
     *  Helper subclass – records calls to closeOutputStream() and openFile()
     *  and can be configured to throw on either of them.
     * --------------------------------------------------------------------- */
    static class TestableRollingFileAppender extends RollingFileAppender<Object> {

        final List<String> callLog = new ArrayList<>();

        // flags for injected failures
        boolean failOnClose = false;

        RuntimeException closeException = new RuntimeException("close failed");

        Error closeError = new AssertionError("close error");

        boolean failOnOpen = false;

        RuntimeException openException = new RuntimeException("open failed");

        Error openError = new AssertionError("open error");

        @Override
        protected void closeOutputStream() {
            callLog.add("close");
            if (failOnClose) {
                if (closeException != null) {
                    throw closeException;
                } else {
                    throw closeError;
                }
            }
            super.closeOutputStream();
        }

        @Override
        public void openFile(String fileName) {
            callLog.add("open");
            if (failOnOpen) {
                if (openException != null) {
                    throw openException;
                } else {
                    throw openError;
                }
            }
            try {
                super.openFile(fileName);
            } catch (IOException e) {
                // Wrap checked exception into unchecked to keep test signatures simple
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixture
        // -----------------------------------------------------------------
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        // a dummy encoder is sufficient – we never actually write a log event
        Encoder<Object> encoder = new DummyEncoder<>();
        appender.setEncoder(encoder);
        // configure mocks
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        // point the appender to a real (temporary) file so that the internal
        // file‑handling code can run without touching the real filesystem
        File tempFile = temporaryFolder.resolve("log.txt").toFile();
        appender.setFile(tempFile.getAbsolutePath());
        // start the appender – this creates the initial output stream
        appender.start();
        // sanity check: the lock must be unlocked before each test
        assertFalse(getWriteLock(appender).isLocked(), "streamWriteLock should be unlocked before the test starts");
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // ensure the appender is stopped and the lock is released
        if (appender.isStarted()) {
            appender.stop();
        }
        assertFalse(getWriteLock(appender).isLocked(), "streamWriteLock must be unlocked after each test");
    }

    /**
     * Retrieves the {@code streamWriteLock} field from {@link ch.qos.logback.core.FileAppender}
     * using reflection. The lock is defined in the super‑class and is needed to
     * assert that it is unlocked after {@code rollover()} completes.
     */
    private ReentrantLock getWriteLock(RollingFileAppender<?> a) throws Exception {
        // The lock lives in OutputStreamAppender, not directly in FileAppender.
        Field lockField = OutputStreamAppender.class.getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        return (ReentrantLock) lockField.get(a);
    }

    /**
     * Verifies that {@code rollover()} delegates to the configured {@link RollingPolicy}
     * and that the internal write lock is released after the operation.
     */
    @Test
    void testRolloverInvokesRollingPolicyAndReleasesLock() throws Exception {
        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        appender.rollover();
        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        // the rolling policy should have been asked to rollover exactly once
        verify(mockRollingPolicy, times(1)).rollover();
        // the lock must be free after rollover()
        ReentrantLock lock = getWriteLock(appender);
        assertFalse(lock.isLocked(), "streamWriteLock must be unlocked after rollover");
    }

    /**
     * Ensures that the lock is released even if the rolling policy throws an exception.
     * The exception is swallowed by the test so that the JUnit framework can continue.
     */
    @Test
    void testRolloverUnlocksLockEvenWhenRollingPolicyFails() throws Exception {
        // -----------------------------------------------------------------
        // GIVEN – make the rolling policy throw an unchecked exception
        // -----------------------------------------------------------------
        doThrow(new RuntimeException("simulated failure")).when(mockRollingPolicy).rollover();
        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.rollover());
        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        assertEquals("simulated failure", thrown.getMessage());
        // despite the exception, the lock must be released
        ReentrantLock lock = getWriteLock(appender);
        assertFalse(lock.isLocked(), "streamWriteLock must be unlocked even when rollingPolicy.rollover() throws");
    }

    @Test
    @DisplayName("Normal rollover – all steps succeed")
    void testNormalRolloverAllStepsSucceed() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – a testable appender that records the order of calls
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("normalRollover");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("normal.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        // make the rollingPolicy record its invocation
        doAnswer(inv -> {
            testAppender.callLog.add("rollover");
            return null;
        }).when(mockRollingPolicy).rollover();
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN
        // -------------------------------------------------------------
        testAppender.rollover();
        // -------------------------------------------------------------
        // THEN – verify exact order of the three steps
        // -------------------------------------------------------------
        List<String> expected = List.of("close", "rollover", "open");
        assertEquals(expected, testAppender.callLog, "closeOutputStream → rollingPolicy.rollover → openFile must be called in this order");
    }

    @Test
    @DisplayName("Rollover where attemptRollover() throws a RuntimeException")
    void testRolloverAttemptRolloverThrowsRuntimeException() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – rollingPolicy throws, other steps succeed
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("attemptRolloverFails");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("failRollover.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        doThrow(new RuntimeException("boom")).when(mockRollingPolicy).rollover();
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN
        // -------------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, testAppender::rollover);
        // -------------------------------------------------------------
        // THEN
        // -------------------------------------------------------------
        assertEquals("boom", thrown.getMessage());
        // only close should have been executed before the failure
        assertEquals(List.of("close"), testAppender.callLog, "Only closeOutputStream should be called before the exception");
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be released even when attemptRollover throws");
    }

    @Test
    @DisplayName("Rollover where attemptOpenFile() throws a RuntimeException")
    void testRolloverAttemptOpenFileThrowsRuntimeException() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – openFile throws after a successful rollover
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("openFileFails");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("openFail.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        // make openFile throw
        testAppender.failOnOpen = true;
        testAppender.openException = new RuntimeException("open failed");
        // record the rollover call
        doAnswer(inv -> {
            testAppender.callLog.add("rollover");
            return null;
        }).when(mockRollingPolicy).rollover();
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN
        // -------------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, testAppender::rollover);
        // -------------------------------------------------------------
        // THEN
        // -------------------------------------------------------------
        assertEquals("open failed", thrown.getMessage());
        // order: close → rollover → open (which throws)
        assertEquals(List.of("close", "rollover", "open"), testAppender.callLog, "close, rollover and open should be called before the exception");
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be released even when attemptOpenFile throws");
    }

    @Test
    @DisplayName("Rollover where closeOutputStream() throws a RuntimeException")
    void testRolloverCloseOutputStreamThrowsRuntimeException() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – closeOutputStream throws immediately
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("closeFails");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("closeFail.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        testAppender.failOnClose = true;
        testAppender.closeException = new RuntimeException("close failed");
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN
        // -------------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, testAppender::rollover);
        // -------------------------------------------------------------
        // THEN
        // -------------------------------------------------------------
        assertEquals("close failed", thrown.getMessage());
        // only the close step should have been attempted
        assertEquals(List.of("close"), testAppender.callLog);
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be released even when closeOutputStream throws");
    }

    @Test
    @DisplayName("Concurrent rollover – lock serialises calls")
    void testConcurrentRolloverSerialisesCalls() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – a testable appender that blocks after closeOutputStream()
        // -------------------------------------------------------------
        final CountDownLatch blockLatch = new CountDownLatch(1);
        final CountDownLatch continueLatch = new CountDownLatch(1);
        final TestableRollingFileAppender testAppender = new TestableRollingFileAppender() {

            @Override
            protected void closeOutputStream() {
                callLog.add("close");
                // signal that close has been reached
                blockLatch.countDown();
                try {
                    continueLatch.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // proceed with the real close (which is a no‑op in the test environment)
                super.closeOutputStream();
            }
        };
        testAppender.setContext(context);
        testAppender.setName("concurrent");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("concurrent.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        // record rollover calls
        doAnswer(inv -> {
            testAppender.callLog.add("rollover");
            return null;
        }).when(mockRollingPolicy).rollover();
        testAppender.start();
        ExecutorService exec = Executors.newFixedThreadPool(2);
        AtomicBoolean secondThreadStarted = new AtomicBoolean(false);
        // first thread
        Future<?> first = exec.submit(() -> testAppender.rollover());
        // wait until the first thread has entered closeOutputStream()
        assertTrue(blockLatch.await(5, TimeUnit.SECONDS), "first thread should reach closeOutputStream");
        // second thread should start and block on the lock
        Future<?> second = exec.submit(() -> {
            secondThreadStarted.set(true);
            testAppender.rollover();
        });
        // give the second thread a moment to attempt acquisition
        Thread.sleep(200);
        assertTrue(secondThreadStarted.get(), "second thread should have started");
        // now allow the first thread to finish
        continueLatch.countDown();
        // wait for both to finish
        first.get(5, TimeUnit.SECONDS);
        second.get(5, TimeUnit.SECONDS);
        exec.shutdownNow();
        // -------------------------------------------------------------
        // THEN – the call log must contain two complete sequences in order
        // -------------------------------------------------------------
        List<String> expected = List.of(// first thread
        "close", "rollover", "open", // second thread
        "close", "rollover", "open");
        assertEquals(expected, testAppender.callLog, "Second rollover must start only after the first one released the lock");
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be unlocked after both rollovers");
    }

    @Test
    @DisplayName("Re‑entrant call – lock already held by the same thread")
    void testRolloverReentrantCallSameThread() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – lock is already held by the current thread
        // -------------------------------------------------------------
        ReentrantLock lock = getWriteLock(appender);
        // manual acquisition
        lock.lock();
        // record the order of internal steps
        TestableRollingFileAppender spy = new TestableRollingFileAppender();
        spy.setContext(context);
        spy.setName("reentrant");
        spy.setEncoder(new DummyEncoder<>());
        spy.setRollingPolicy(mockRollingPolicy);
        spy.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("reentrant.log").toFile();
        spy.setFile(tempFile.getAbsolutePath());
        doAnswer(inv -> {
            spy.callLog.add("rollover");
            return null;
        }).when(mockRollingPolicy).rollover();
        spy.start();
        // -------------------------------------------------------------
        // WHEN – invoke rollover while the lock is already held
        // -------------------------------------------------------------
        spy.rollover();
        // -------------------------------------------------------------
        // THEN – no deadlock, all steps executed once, lock finally unlocked
        // -------------------------------------------------------------
        assertEquals(List.of("close", "rollover", "open"), spy.callLog);
        assertFalse(lock.isLocked(), "Reentrant lock must be fully released after re‑entrant call");
    }

    @Test
    @DisplayName("Rollover with null rollingPolicy and triggeringPolicy")
    void testRolloverWithNullPolicies() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – an appender with both policies set to null
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("nullPolicies");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(null);
        testAppender.setTriggeringPolicy(null);
        File tempFile = temporaryFolder.resolve("nullPolicies.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN – call rollover()
        // -------------------------------------------------------------
        assertDoesNotThrow(testAppender::rollover, "Rollover must not throw when policies are null");
        // -------------------------------------------------------------
        // THEN – close and open are still executed, no attemptRollover call
        // -------------------------------------------------------------
        assertEquals(List.of("close", "open"), testAppender.callLog, "Only close and open should be called when policies are null");
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be unlocked after rollover with null policies");
    }

    @Test
    @DisplayName("Rollover where attemptRollover() throws an Error")
    void testRolloverAttemptRolloverThrowsError() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – rollingPolicy throws an Error (AssertionError)
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("attemptRolloverError");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("errorRollover.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        doThrow(new AssertionError("boom")).when(mockRollingPolicy).rollover();
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN – invoke rollover()
        // -------------------------------------------------------------
        AssertionError thrown = assertThrows(AssertionError.class, testAppender::rollover);
        // -------------------------------------------------------------
        // THEN – error propagates, lock released, only close executed before error
        // -------------------------------------------------------------
        assertEquals("boom", thrown.getMessage());
        assertEquals(List.of("close"), testAppender.callLog, "Only closeOutputStream should be called before the Error");
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be released even when an Error is thrown");
    }

    @Test
    @DisplayName("Rollover where attemptOpenFile() throws a RuntimeException wrapping IOException")
    void testRolloverOpenFileThrowsWrappedIOException() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – openFile throws a RuntimeException that wraps an IOException
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("openFileWrappedIOException");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("wrappedIOException.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        testAppender.failOnOpen = true;
        testAppender.openException = new RuntimeException(new IOException("disk full"));
        // record rollover call
        doAnswer(inv -> {
            testAppender.callLog.add("rollover");
            return null;
        }).when(mockRollingPolicy).rollover();
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN – invoke rollover()
        // -------------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, testAppender::rollover);
        // -------------------------------------------------------------
        // THEN – exception is the wrapper, cause is the original IOException
        // -------------------------------------------------------------
        assertSame(testAppender.openException, thrown, "The thrown RuntimeException should be the same instance we configured");
        assertTrue(thrown.getCause() instanceof IOException);
        assertEquals("disk full", thrown.getCause().getMessage());
        // verify order up to the point of failure
        assertEquals(List.of("close", "rollover", "open"), testAppender.callLog);
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be released after exception");
    }

    @Test
    @DisplayName("Rollover where closeOutputStream() throws an Error")
    void testRolloverCloseOutputStreamThrowsError() throws Exception {
        // -------------------------------------------------------------
        // GIVEN – closeOutputStream throws an AssertionError
        // -------------------------------------------------------------
        TestableRollingFileAppender testAppender = new TestableRollingFileAppender();
        testAppender.setContext(context);
        testAppender.setName("closeError");
        testAppender.setEncoder(new DummyEncoder<>());
        testAppender.setRollingPolicy(mockRollingPolicy);
        testAppender.setTriggeringPolicy(mockTriggeringPolicy);
        File tempFile = temporaryFolder.resolve("closeError.log").toFile();
        testAppender.setFile(tempFile.getAbsolutePath());
        testAppender.failOnClose = true;
        testAppender.closeError = new AssertionError("close error");
        testAppender.start();
        // -------------------------------------------------------------
        // WHEN – invoke rollover()
        // -------------------------------------------------------------
        AssertionError thrown = assertThrows(AssertionError.class, testAppender::rollover);
        // -------------------------------------------------------------
        // THEN – error propagates, lock released, only close attempted
        // -------------------------------------------------------------
        assertEquals("close error", thrown.getMessage());
        assertEquals(List.of("close"), testAppender.callLog);
        assertFalse(getWriteLock(testAppender).isLocked(), "Lock must be released even when closeOutputStream throws an Error");
    }
}
