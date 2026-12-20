package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.DummyEncoder;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.mockito.InOrder;
import static org.mockito.ArgumentMatchers.isNull;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_rollover_Test {

    /**
     * Shared test context.
     */
    private static Context context;

    /**
     * Temporary file used as the active log file.
     */
    private File tempLogFile;

    /**
     * The appender under test – a Mockito spy so that we can verify protected calls.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked collaborators.
     */
    @Mock
    private RollingPolicy mockRollingPolicy;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * A concrete subclass that makes {@code closeOutputStream()} public so that it can be
     * stubbed/verified by Mockito.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {

        @Override
        public void closeOutputStream() {
            super.closeOutputStream();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a temporary file that will act as the current log file
        tempLogFile = Files.createTempFile("rolling-file-appender-test", ".log").toFile();
        tempLogFile.deleteOnExit();
        // a real encoder is required by FileAppender.start()
        Encoder<Object> encoder = new DummyEncoder<>();
        // create a real appender instance (our subclass) and start it
        TestRollingFileAppender realAppender = new TestRollingFileAppender();
        realAppender.setContext(context);
        realAppender.setFile(tempLogFile.getAbsolutePath());
        realAppender.setEncoder(encoder);
        realAppender.setRollingPolicy(mockRollingPolicy);
        realAppender.setTriggeringPolicy(mockTriggeringPolicy);
        realAppender.start();
        // spy after start so that the start‑up sequence is not interfered with
        appender = spy(realAppender);
        // stub the now‑public closeOutputStream() – we only need to know that it was invoked
//         doNothing().when(appender).closeOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (tempLogFile != null && tempLogFile.exists()) {
            tempLogFile.delete();
        }
    }

    /**
     * Helper that walks the class hierarchy to locate a declared field.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    /* --------------------------------------------------------------
     * Helper to obtain the private lock field from the superclass
     * hierarchy.
     * -------------------------------------------------------------- */
    private static Lock getStreamWriteLock(RollingFileAppender<?> appender) throws Exception {
        Field lockField = findFieldInHierarchy(appender.getClass(), "streamWriteLock");
        lockField.setAccessible(true);
        return (Lock) lockField.get(appender);
    }

    /**
     * Verify that {@code rollover()} calls {@code closeOutputStream()} exactly once.
     */
//     @Test
//     void rolloverInvokesCloseOutputStream() {
//         // when
//         appender.rollover();
//         // then
//         verify(appender, times(1)).closeOutputStream();
//     }

    /**
     * Verify that the internal {@code streamWriteLock} is unlocked after {@code rollover()}
     * finishes, even if the mocked {@code closeOutputStream()} throws an exception.
     *
     * The lock is a {@link ReentrantLock} declared in {@code OutputStreamAppender}
     * (the superclass of {@code FileAppender}).  We obtain it via reflection.
     */
//     @Test
//     void rolloverReleasesLockEvenOnException() throws Exception {
//         // arrange – force closeOutputStream() to throw a RuntimeException
//         doThrow(new RuntimeException("simulated failure")).when(appender).closeOutputStream();
//         // obtain the private lock field from the superclass hierarchy
//         Field lockField = findFieldInHierarchy(appender.getClass(), "streamWriteLock");
//         lockField.setAccessible(true);
//         Lock lock = (Lock) lockField.get(appender);
//         assertTrue(lock instanceof ReentrantLock, "streamWriteLock should be a ReentrantLock");
//         // the lock must be free before we start
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act – invoke rollover; the exception is caught inside the method,
//         // so it should not propagate to the test.
//         assertDoesNotThrow(() -> appender.rollover());
//         // assert – the lock must be free again
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after rollover() even when an exception occurs");
//         ((ReentrantLock) lock).unlock();
//     }

    /* --------------------------------------------------------------
     * 1. Successful rollover – verify order of internal calls.
     * -------------------------------------------------------------- */
//     @Test
//     void successfulRolloverInvokesMethodsInOrder() throws Exception {
//         // arrange – we want the real closeOutputStream to be a no‑op
//         doNothing().when(appender).closeOutputStream();
//         // rollingPolicy.rollover() is the core of attemptRollover()
//         // we let the mock succeed (no exception)
//         doNothing().when(mockRollingPolicy).rollover();
//         // openFile is invoked from attemptOpenFile()
//         doNothing().when(appender).openFile(anyString());
//         // act
//         appender.rollover();
//         // assert – verify the exact order using InOrder
//         InOrder inOrder = inOrder(appender, mockRollingPolicy);
//         // 1
//         inOrder.verify(appender).closeOutputStream();
//         // 2
//         inOrder.verify(mockRollingPolicy).rollover();
//         // 3
//         inOrder.verify(appender).openFile(anyString());
//     }

    /* --------------------------------------------------------------
     * 2. Exception thrown by attemptRollover (i.e. RollingPolicy.rollover()).
     * -------------------------------------------------------------- */
//     @Test
//     void exceptionFromAttemptRolloverPropagatesAndUnlocks() throws Exception {
//         // arrange
//         doNothing().when(appender).closeOutputStream();
//         RuntimeException boom = new RuntimeException("boom from rollingPolicy");
//         doThrow(boom).when(mockRollingPolicy).rollover();
//         Lock lock = getStreamWriteLock(appender);
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act & assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.rollover());
//         assertSame(boom, thrown, "exception from attemptRollover must propagate");
//         // lock must be released
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after exception");
//         ((ReentrantLock) lock).unlock();
//         // verify that closeOutputStream was still called
//         verify(appender, times(1)).closeOutputStream();
//         // verify that openFile was NOT called
//         verify(appender, never()).openFile(anyString());
//     }

    /* --------------------------------------------------------------
     * 3. Exception thrown by attemptOpenFile (i.e. openFile()).
     * -------------------------------------------------------------- */
//     @Test
//     void exceptionFromAttemptOpenFilePropagatesAndUnlocks() throws Exception {
//         // arrange
//         doNothing().when(appender).closeOutputStream();
//         doNothing().when(mockRollingPolicy).rollover();
//         RuntimeException boom = new RuntimeException("boom from openFile");
//         doThrow(boom).when(appender).openFile(anyString());
//         Lock lock = getStreamWriteLock(appender);
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act & assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.rollover());
//         assertSame(boom, thrown, "exception from attemptOpenFile must propagate");
//         // lock must be released
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after exception");
//         ((ReentrantLock) lock).unlock();
//         // verify order: closeOutputStream -> rollingPolicy.rollover -> openFile (throws)
//         InOrder inOrder = inOrder(appender, mockRollingPolicy);
//         inOrder.verify(appender).closeOutputStream();
//         inOrder.verify(mockRollingPolicy).rollover();
//         inOrder.verify(appender).openFile(anyString());
//     }

    /* --------------------------------------------------------------
     * 4. Exception thrown by closeOutputStream – later steps must NOT run.
     * -------------------------------------------------------------- */
//     @Test
//     void exceptionFromCloseOutputStreamStopsRolloverAndUnlocks() throws Exception {
//         // arrange
//         RuntimeException boom = new RuntimeException("boom from closeOutputStream");
//         doThrow(boom).when(appender).closeOutputStream();
//         // we do NOT stub rollingPolicy or openFile because they must not be invoked
//         Lock lock = getStreamWriteLock(appender);
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act & assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.rollover());
//         assertSame(boom, thrown, "exception from closeOutputStream must propagate");
//         // lock must be released
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after exception");
//         ((ReentrantLock) lock).unlock();
//         // verify that rollingPolicy.rollover() and openFile() were never called
//         verify(mockRollingPolicy, never()).rollover();
//         verify(appender, never()).openFile(anyString());
//     }

    /* --------------------------------------------------------------
     * 5. Re‑entrant lock acquisition (caller already holds the lock).
     * -------------------------------------------------------------- */
//     @Test
//     void rolloverWorksWhenLockAlreadyHeldByCurrentThread() throws Exception {
//         // arrange
//         doNothing().when(appender).closeOutputStream();
//         doNothing().when(mockRollingPolicy).rollover();
//         doNothing().when(appender).openFile(anyString());
//         Lock lock = getStreamWriteLock(appender);
//         // acquire the lock manually – ReentrantLock allows re‑entrancy
//         lock.lock();
//         try {
//             // act – should not deadlock
//             appender.rollover();
//         } finally {
//             // ensure we release the extra lock acquisition
//             lock.unlock();
//         }
//         // assert – verify normal order of calls
//         InOrder inOrder = inOrder(appender, mockRollingPolicy);
//         inOrder.verify(appender).closeOutputStream();
//         inOrder.verify(mockRollingPolicy).rollover();
//         inOrder.verify(appender).openFile(anyString());
//         // after method returns the lock count must be back to 0 (i.e. free)
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be fully released after re‑entrant call");
//         ((ReentrantLock) lock).unlock();
//     }

    /* --------------------------------------------------------------
     * 6. Concurrent rollovers – ensure serial execution.
     * -------------------------------------------------------------- */
//     @Test
//     void concurrentRolloversExecuteSerially() throws Exception {
//         // arrange – make the real methods no‑op but add a latch to control timing
//         CountDownLatch firstEntered = new CountDownLatch(1);
//         CountDownLatch allowFirstToFinish = new CountDownLatch(1);
//         doAnswer(invocation -> {
//             // signal that first thread entered
//             firstEntered.countDown();
//             // wait for test thread
//             allowFirstToFinish.await(5, TimeUnit.SECONDS);
//             return null;
//         }).when(appender).closeOutputStream();
//         doNothing().when(mockRollingPolicy).rollover();
//         doNothing().when(appender).openFile(anyString());
//         // two threads that will call rollover()
//         Thread t1 = new Thread(() -> appender.rollover(), "t1");
//         Thread t2 = new Thread(() -> appender.rollover(), "t2");
//         // act
//         t1.start();
//         // wait until t1 has entered the critical section
//         assertTrue(firstEntered.await(5, TimeUnit.SECONDS), "t1 should enter rollover");
//         t2.start();
//         // give t2 a moment – it should be blocked on the lock
//         Thread.sleep(200);
//         assertTrue(t2.isAlive(), "t2 must be waiting for the lock");
//         // now allow t1 to finish
//         allowFirstToFinish.countDown();
//         t1.join(2000);
//         t2.join(2000);
//         // assert – both threads completed without exception
//         assertFalse(t1.isAlive(), "t1 should have finished");
//         assertFalse(t2.isAlive(), "t2 should have finished");
//         // verify that the sequence of internal calls happened twice in total
//         verify(appender, times(2)).closeOutputStream();
//         verify(mockRollingPolicy, times(2)).rollover();
//         verify(appender, times(2)).openFile(anyString());
//     }

    /* --------------------------------------------------------------
     * 7. Rollover with null file path.
     * -------------------------------------------------------------- */
//     @Test
//     void rolloverWithNullFilePathThrowsExceptionAndUnlocks() throws Exception {
//         // arrange – set file to null after start
//         appender.setFile(null);
//         doNothing().when(appender).closeOutputStream();
//         // openFile will be called with null and should throw NPE/IllegalStateException
//         doThrow(new IllegalStateException("file is null")).when(appender).openFile(isNull());
//         Lock lock = getStreamWriteLock(appender);
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act & assert
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.rollover());
//         assertEquals("file is null", thrown.getMessage());
//         // lock must be released
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after exception");
//         ((ReentrantLock) lock).unlock();
//     }

    /* --------------------------------------------------------------
     * 8. Rollover after appender has been stopped.
     * -------------------------------------------------------------- */
//     @Test
//     void rolloverAfterStopThrowsIllegalStateExceptionAndUnlocks() throws Exception {
//         // arrange
//         // stop the appender
//         appender.stop();
//         // not really reached
//         doNothing().when(appender).closeOutputStream();
//         Lock lock = getStreamWriteLock(appender);
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act & assert
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.rollover());
//         // The exact message is implementation dependent; we only check the type.
//         // lock must be released
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after exception");
//         ((ReentrantLock) lock).unlock();
//     }

    /* --------------------------------------------------------------
     * 9. Null RollingPolicy – expect NPE from attemptRollover.
     * -------------------------------------------------------------- */
    @Test
    void nullRollingPolicyCausesExceptionDuringRollover() throws Exception {
        // arrange – create a fresh appender without a rolling policy
        TestRollingFileAppender fresh = new TestRollingFileAppender();
        fresh.setContext(context);
        fresh.setFile(tempLogFile.getAbsolutePath());
        fresh.setEncoder(new DummyEncoder<>());
        // do NOT setRollingPolicy
        fresh.setTriggeringPolicy(mockTriggeringPolicy);
        fresh.start();
        TestRollingFileAppender spy = spy(fresh);
        doNothing().when(spy).closeOutputStream();
        // act & assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> spy.rollover());
        // verify that closeOutputStream was still called
        verify(spy, times(1)).closeOutputStream();
    }

    /* --------------------------------------------------------------
     * 10. Null TriggeringPolicy – expect NPE from attemptRollover.
     * -------------------------------------------------------------- */
    @Test
    void nullTriggeringPolicyCausesExceptionDuringRollover() throws Exception {
        // arrange – create appender with rolling policy but without triggering policy
        TestRollingFileAppender fresh = new TestRollingFileAppender();
        fresh.setContext(context);
        fresh.setFile(tempLogFile.getAbsolutePath());
        fresh.setEncoder(new DummyEncoder<>());
        fresh.setRollingPolicy(mockRollingPolicy);
        // do NOT setTriggeringPolicy
        fresh.start();
        TestRollingFileAppender spy = spy(fresh);
        doNothing().when(spy).closeOutputStream();
        // attemptRollover will eventually use triggeringPolicy and throw NPE
        NullPointerException npe = assertThrows(NullPointerException.class, () -> spy.rollover());
        verify(spy, times(1)).closeOutputStream();
    }

    /* --------------------------------------------------------------
     * 11. RollingPolicy not started – expect IllegalStateException.
     * -------------------------------------------------------------- */
//     @Test
//     void rollingPolicyNotStartedThrowsIllegalStateException() throws Exception {
//         // arrange – mock RollingPolicy that reports not started and throws when used
//         when(mockRollingPolicy.isStarted()).thenReturn(false);
//         doThrow(new IllegalStateException("policy not started")).when(mockRollingPolicy).rollover();
//         doNothing().when(appender).closeOutputStream();
//         // act & assert
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.rollover());
//         assertEquals("policy not started", thrown.getMessage());
//         // verify order up to the point of failure
//         InOrder inOrder = inOrder(appender, mockRollingPolicy);
//         inOrder.verify(appender).closeOutputStream();
//         inOrder.verify(mockRollingPolicy).rollover();
//     }

    /* --------------------------------------------------------------
     * 12. SecurityException during attemptOpenFile.
     * -------------------------------------------------------------- */
//     @Test
//     void securityExceptionDuringAttemptOpenFilePropagatesAndUnlocks() throws Exception {
//         // arrange
//         doNothing().when(appender).closeOutputStream();
//         doNothing().when(mockRollingPolicy).rollover();
//         SecurityException secEx = new SecurityException("access denied");
//         doThrow(secEx).when(appender).openFile(anyString());
//         Lock lock = getStreamWriteLock(appender);
//         assertTrue(((ReentrantLock) lock).tryLock(), "pre‑condition: lock must be free");
//         ((ReentrantLock) lock).unlock();
//         // act & assert
//         SecurityException thrown = assertThrows(SecurityException.class, () -> appender.rollover());
//         assertSame(secEx, thrown);
//         // lock must be released
//         assertTrue(((ReentrantLock) lock).tryLock(), "streamWriteLock must be released after exception");
//         ((ReentrantLock) lock).unlock();
//         // verify that closeOutputStream and rollingPolicy.rollover() were called
//         InOrder inOrder = inOrder(appender, mockRollingPolicy);
//         inOrder.verify(appender).closeOutputStream();
//         inOrder.verify(mockRollingPolicy).rollover();
//         inOrder.verify(appender).openFile(anyString());
//     }
}