package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_rollover_Test {

    /**
     * The appender under test – created as a Mockito spy so that we can
     * verify calls to protected methods such as {@code closeOutputStream()}
     * and {@code setFile(String)}.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked rolling policy – the real {@code attemptRollover()} method
     * delegates to {@code rollingPolicy.rollover()}.
     */
    @Mock
    private RollingPolicy mockRollingPolicy;

    /**
     * Mocked triggering policy – not used directly by {@code rollover()},
     * but required for a fully configured appender.
     */
    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * Temporary file name used for the appender.
     */
    private static final String TEST_FILE = "target/rollingfileappender-test.log";

    /**
     * A thin public subclass that makes {@code closeOutputStream()} visible for
     * testing. All other behaviour is inherited unchanged.
     */
    static class TestableRollingFileAppender<E> extends RollingFileAppender<E> {

        @Override
        public void closeOutputStream() {
            super.closeOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy of the concrete class so that we can verify protected calls.
        appender = Mockito.spy(new TestableRollingFileAppender<>());
        // Minimal configuration required for the appender to start.
        appender.setContext(new ContextBase());
        appender.setFile(TEST_FILE);
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        // The real RollingPolicy implementation would perform file renaming etc.
        // Here we simply stub it to do nothing.
        doNothing().when(mockRollingPolicy).rollover();
        // Start the appender – this also starts the underlying FileAppender.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that the file handle is released.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Utility method that uses reflection to obtain the value of a (private or
     * protected) field from an object.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if the field cannot be accessed
     */
    private static Object getField(Object target, String fieldName) {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                // try superclass
                clazz = clazz.getSuperclass();
            } catch (Exception e) {
                throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
            }
        }
        throw new RuntimeException("Field '" + fieldName + "' not found in class hierarchy");
    }

    /**
     * Asserts that the internal streamWriteLock is not held by any thread.
     */
    private void assertLockReleased() {
        ReentrantLock lock = (ReentrantLock) getField(appender, "streamWriteLock");
        assertFalse(lock.isLocked(), "streamWriteLock must be unlocked");
        assertFalse(lock.isHeldByCurrentThread(), "streamWriteLock must not be held by the current thread");
    }

    /**
     * Verifies that {@code rollover()}:
     * <ul>
     *   <li>closes the current output stream,</li>
     *   <li>delegates to the configured {@link RollingPolicy}, and</li>
     *   <li>re‑opens the log file (via {@code setFile}).</li>
     *   <li>releases the internal {@code streamWriteLock}.</li>
     * </ul>
     */
//     @Test
//     @DisplayName("rollover() invokes close, policy and re‑opens file")
//     void testRolloverInvokesCloseAndPolicy() throws Exception {
//         // WHEN
//         appender.rollover();
//         // THEN
//         verify(appender, times(1)).closeOutputStream();
//         verify(mockRollingPolicy, times(1)).rollover();
//         verify(appender, atLeast(2)).setFile(anyString());
//         ReentrantLock lock = (ReentrantLock) getField(appender, "streamWriteLock");
//         assertFalse(lock.isLocked(), "streamWriteLock should be unlocked after rollover()");
//     }

    /**
     * --------------------------------------------------------------------
     *  EXCEPTION DURING closeOutputStream()
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Exception from closeOutputStream propagates and lock is released")
//     void testExceptionDuringCloseOutputStream() throws Exception {
//         IOException ex = new IOException("close failed");
//         doThrow(ex).when(appender).closeOutputStream();
//         IOException thrown = assertThrows(IOException.class, () -> appender.rollover(), "Exception from closeOutputStream should propagate");
//         assertSame(ex, thrown, "Propagated exception must be the original one");
//         verify(mockRollingPolicy, never()).rollover();
//         verify(appender, never()).openFile(anyString());
//         ReentrantLock lock = (ReentrantLock) getField(appender, "streamWriteLock");
//         assertFalse(lock.isLocked(), "Lock must be released even when close fails");
//     }

    /**
     * --------------------------------------------------------------------
     *  EXCEPTION DURING attemptRollover()
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Exception from attemptRollover propagates and lock is released")
//     void testExceptionDuringAttemptRollover() throws Exception {
//         IOException ex = new IOException("rollover failed");
//         doThrow(ex).when(mockRollingPolicy).rollover();
//         IOException thrown = assertThrows(IOException.class, () -> appender.rollover(), "Exception from attemptRollover should propagate");
//         assertSame(ex, thrown);
//         verify(appender, times(1)).closeOutputStream();
//         verify(appender, never()).openFile(anyString());
//         ReentrantLock lock = (ReentrantLock) getField(appender, "streamWriteLock");
//         assertFalse(lock.isLocked(), "Lock must be released after attemptRollover exception");
//     }

    /**
     * --------------------------------------------------------------------
     *  EXCEPTION DURING attemptOpenFile()
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Exception from attemptOpenFile propagates and lock is released")
//     void testExceptionDuringAttemptOpenFile() throws Exception {
//         IOException ex = new IOException("openFile failed");
//         doThrow(ex).when(appender).openFile(anyString());
//         IOException thrown = assertThrows(IOException.class, () -> appender.rollover(), "Exception from attemptOpenFile should propagate");
//         assertSame(ex, thrown);
//         verify(appender, times(1)).closeOutputStream();
//         verify(mockRollingPolicy, times(1)).rollover();
//         ReentrantLock lock = (ReentrantLock) getField(appender, "streamWriteLock");
//         assertFalse(lock.isLocked(), "Lock must be released after attemptOpenFile exception");
//     }

    /**
     * --------------------------------------------------------------------
     *  LOCK RELEASE ON ANY EXCEPTION (combined verification)
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Lock is always released when an exception occurs")
//     void testLockReleaseOnAllExceptions() throws Exception {
//         // 1. closeOutputStream throws
//         doThrow(new IOException("close")).when(appender).closeOutputStream();
//         assertThrows(IOException.class, () -> appender.rollover());
//         assertLockReleased();
//         // reset mock state
//         reset(appender);
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         doNothing().when(appender).closeOutputStream();
//         // 2. attemptRollover (rollingPolicy) throws
//         doThrow(new IOException("rollover")).when(mockRollingPolicy).rollover();
//         assertThrows(IOException.class, () -> appender.rollover());
//         assertLockReleased();
//         // reset
//         reset(appender, mockRollingPolicy);
//         appender.setRollingPolicy(mockRollingPolicy);
//         appender.setTriggeringPolicy(mockTriggeringPolicy);
//         doNothing().when(appender).closeOutputStream();
//         doNothing().when(mockRollingPolicy).rollover();
//         // 3. attemptOpenFile (openFile) throws
//         doThrow(new IOException("open")).when(appender).openFile(anyString());
//         assertThrows(IOException.class, () -> appender.rollover());
//         assertLockReleased();
//     }

    /**
     * --------------------------------------------------------------------
     *  ROLLOVER WHEN ROLLING POLICY IS NULL
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Rollover works gracefully when rollingPolicy is null")
//     void testRolloverWithNullRollingPolicy() throws Exception {
//         // remove rolling policy after start
//         appender.setRollingPolicy(null);
//         doNothing().when(appender).openFile(anyString());
//         assertDoesNotThrow(() -> appender.rollover(), "Rollover must not throw NPE when rollingPolicy is null");
//         verify(appender, times(1)).closeOutputStream();
//         verify(mockRollingPolicy, never()).rollover();
//         verify(appender, times(1)).openFile(anyString());
//         assertLockReleased();
//     }

    /**
     * --------------------------------------------------------------------
     *  ROLLOVER WHEN TRIGGERING POLICY IS NULL
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Rollover works when triggeringPolicy is null")
//     void testRolloverWithNullTriggeringPolicy() throws Exception {
//         appender.setTriggeringPolicy(null);
//         doNothing().when(appender).openFile(anyString());
//         assertDoesNotThrow(() -> appender.rollover(), "Rollover must survive a null triggeringPolicy");
//         verify(appender, times(1)).closeOutputStream();
//         verify(mockRollingPolicy, times(1)).rollover();
//         verify(appender, times(1)).openFile(anyString());
//         assertLockReleased();
//     }

    /**
     * --------------------------------------------------------------------
     *  RE‑ENTRANT ROLLOVER CALL
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Rollover is re‑entrant – inner call acquires the same lock")
//     void testReentrantRollover() throws Exception {
//         // make the rolling policy invoke rollover() again
//         doAnswer(invocation -> {
//             // inner call – should succeed
//             appender.rollover();
//             return null;
//         }).when(mockRollingPolicy).rollover();
//         // The outer rollover should complete without deadlock.
//         assertDoesNotThrow(() -> appender.rollover(), "Re‑entrant rollover should not deadlock");
//         // closeOutputStream should have been called twice (outer + inner)
//         verify(appender, times(2)).closeOutputStream();
//         // rollingPolicy.rollover() called once (outer) – the inner call is the same outer call again,
//         // therefore the mock is invoked only for the outer attempt.
//         verify(mockRollingPolicy, times(1)).rollover();
//         // openFile should have been called twice (outer & inner)
//         verify(appender, times(2)).openFile(anyString());
//         assertLockReleased();
//     }

    /**
     * --------------------------------------------------------------------
     *  ERROR DURING attemptRollover()
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Error (AssertionError) from attemptRollover propagates and lock is released")
//     void testErrorDuringAttemptRollover() throws Exception {
//         AssertionError error = new AssertionError("boom");
//         doThrow(error).when(mockRollingPolicy).rollover();
//         AssertionError thrown = assertThrows(AssertionError.class, () -> appender.rollover(), "Error from attemptRollover must propagate");
//         assertSame(error, thrown);
//         verify(appender, times(1)).closeOutputStream();
//         verify(appender, never()).openFile(anyString());
//         assertLockReleased();
//     }

    /**
     * --------------------------------------------------------------------
     *  ERROR DURING attemptOpenFile()
     *  --------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Error (AssertionError) from attemptOpenFile propagates and lock is released")
//     void testErrorDuringAttemptOpenFile() throws Exception {
//         AssertionError error = new AssertionError("open error");
//         doThrow(error).when(appender).openFile(anyString());
//         AssertionError thrown = assertThrows(AssertionError.class, () -> appender.rollover(), "Error from attemptOpenFile must propagate");
//         assertSame(error, thrown);
//         verify(appender, times(1)).closeOutputStream();
//         verify(mockRollingPolicy, times(1)).rollover();
//         assertLockReleased();
//     }
}