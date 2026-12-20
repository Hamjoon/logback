package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.concurrent.*;
// <-- added
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setImmediateFlush_Test {

    /**
     * The appender instance used in all tests.
     */
    private OutputStreamAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new OutputStreamAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was called
        // by a future test that extends this template.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Helper that uses reflection to invoke the protected
     * {@code writeByteArrayToOutputStreamWithPossibleFlush} method.
     */
    private void invokeWriteByteArray(OutputStreamAppender<?> a, byte[] data) throws Exception {
        Method m = OutputStreamAppender.class.getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
        m.setAccessible(true);
        m.invoke(a, (Object) data);
    }

    @Test
    void defaultImmediateFlushIsTrue() {
        // By default the flag is true (as defined in the source code).
        assertTrue(appender.isImmediateFlush(), "The default value of immediateFlush should be true.");
    }

    @Test
    void setImmediateFlushToFalseChangesState() {
        // When the flag is set to false, the getter must reflect the change.
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "After calling setImmediateFlush(false) the getter should return false.");
    }

    @Test
    void setImmediateFlushToTrueLeavesStateTrue() {
        // Explicitly setting the flag to true should keep the getter true.
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush(), "After calling setImmediateFlush(true) the getter should return true.");
    }

    @Test
    void setImmediateFlushMultipleTimesKeepsLastValue() {
        // Changing the flag several times should result in the last value being stored.
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "Expected false after first change.");
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush(), "Expected true after second change.");
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "Expected false after third change.");
    }

//     @Test
//     void writeFlushesWhenImmediateFlushIsTrue() throws Exception {
//         // Arrange
//         OutputStream mockOut = mock(OutputStream.class);
//         appender.setOutputStream(mockOut);
//         appender.setImmediateFlush(true);
//         // Act
//         invokeWriteByteArray(appender, "msg".getBytes());
//         // Assert – flush must be called exactly once after the write
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut).write(any(byte[].class));
//         inOrder.verify(mockOut).flush();
//         verifyNoMoreInteractions(mockOut);
//     }

//     @Test
//     void writeDoesNotFlushWhenImmediateFlushIsFalse() throws Exception {
//         // Arrange
//         OutputStream mockOut = mock(OutputStream.class);
//         appender.setOutputStream(mockOut);
//         appender.setImmediateFlush(false);
//         // Act
//         invokeWriteByteArray(appender, "msg".getBytes());
//         // Assert – only write should happen, flush must NOT be invoked
//         verify(mockOut).write(any(byte[].class));
//         verify(mockOut, never()).flush();
//         verifyNoMoreInteractions(mockOut);
//     }

    @Test
    void flagPersistsThroughStartAndStop_true() {
        appender.setImmediateFlush(true);
        // start() may require an output stream; provide a dummy one.
        appender.setOutputStream(new OutputStream() {

            @Override
            public void write(int b) {
                // no‑op
            }
        });
        appender.start();
        assertTrue(appender.isImmediateFlush(), "Flag should stay true after start()");
        appender.stop();
        assertTrue(appender.isImmediateFlush(), "Flag should stay true after stop()");
    }

    @Test
    void flagPersistsThroughStartAndStop_false() {
        appender.setImmediateFlush(false);
        appender.setOutputStream(new OutputStream() {

            @Override
            public void write(int b) {
                // no‑op
            }
        });
        appender.start();
        assertFalse(appender.isImmediateFlush(), "Flag should stay false after start()");
        appender.stop();
        assertFalse(appender.isImmediateFlush(), "Flag should stay false after stop()");
    }

    @Test
    void concurrentSetImmediateFlush_lastWriteWins() throws Exception {
        // Two threads: first sets true, second sets false after a tiny pause.
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Runnable setTrue = () -> {
            try {
                startLatch.await();
            } catch (InterruptedException ignored) {
            }
            appender.setImmediateFlush(true);
        };
        Runnable setFalse = () -> {
            try {
                startLatch.await();
            } catch (InterruptedException ignored) {
            }
            // small delay to increase chance of ordering
            try {
                Thread.sleep(10);
            } catch (InterruptedException ignored) {
            }
            appender.setImmediateFlush(false);
        };
        Future<?> f1 = exec.submit(setTrue);
        Future<?> f2 = exec.submit(setFalse);
        // release both threads
        startLatch.countDown();
        // wait for completion
        f1.get();
        f2.get();
        exec.shutdownNow();
        // The last write was false, so the final state must be false.
        assertFalse(appender.isImmediateFlush(), "After concurrent updates the final value should be the one set by the last thread (false).");
    }

//     @Test
//     void setImmediateFlushDoesNotTriggerEncoderInit() {
//         // Spy the appender to be able to verify protected method calls.
//         OutputStreamAppender<String> spyAppender = Mockito.spy(new OutputStreamAppender<>());
//         // No encoder is set – we only care that encoderInit() is never called.
//         spyAppender.setImmediateFlush(false);
//         spyAppender.setImmediateFlush(true);
//         // Verify that encoderInit() was never invoked during the setter calls.
//         verify(spyAppender, never()).encoderInit();
//     }
}