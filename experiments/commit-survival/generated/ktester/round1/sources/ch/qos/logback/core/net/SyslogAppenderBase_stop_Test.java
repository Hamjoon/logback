package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_stop_Test {

    @Mock
    SyslogOutputStream // mock SyslogAppenderBase_stop_Testthe output stream
    mockSos;

    // instance under test
    TestSyslogAppender appender;

    // used for most scenarios
    NormalAppender normalAppender;

    // used for super.stop() exception scenarios
    SuperStopExceptionAppender exceptionAppender;

    /**
     * Concrete implementation used only for the stop() test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // not needed for this test
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return a dummy (non‑null) stream so that start() does not NPE.
            return mock(SyslogOutputStream.class);
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not needed for this test
            return 0;
        }
    }

    /**
     * Minimal concrete implementation – normal behaviour (no exception).
     */
    private static class NormalAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return a dummy (non‑null) stream so that start() succeeds.
            return mock(SyslogOutputStream.class);
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }
    }

    /**
     * Subclass that forces {@code AppenderBase.stop()} to throw a
     * {@link RuntimeException} by overriding the hook method
     * {@code stopInternal()}.
     */
    private static class SuperStopExceptionAppender extends SyslogAppenderBase<Object> {

        private final RuntimeException toThrow;

        SuperStopExceptionAppender(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Layout<Object> buildLayout() {
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return a dummy (non‑null) stream so that start() succeeds.
            return mock(SyslogOutputStream.class);
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }

        /**
         * Called by {@link AppenderBase#stop()}.
         * The signature matches the one defined in the Logback hierarchy.
         */
//         @Override
//         protected void stopInternal() throws Exception {
//             throw toThrow;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete appender and inject the mocked SyslogOutputStream.
        appender = new TestSyslogAppender();
        // The field `sos` is package‑private, therefore we can set it directly.
        appender.sos = mockSos;
        // Start the appender so that `isStarted()` returns true before stop().
        appender.start();
        Assertions.assertTrue(appender.isStarted(), "Appender should be started before invoking stop()");
        // a fresh normal appender for each test
        normalAppender = new NormalAppender();
        // package‑private field, direct access is allowed
        normalAppender.sos = mockSos;
        normalAppender.start();
        assertTrue(normalAppender.isStarted(), "Appender must be started before each test");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        // guarantee a clean state – stop if still started
        if (normalAppender != null && normalAppender.isStarted()) {
            normalAppender.stop();
        }
        if (exceptionAppender != null && exceptionAppender.isStarted()) {
            // avoid propagating exceptions from the test itself
            try {
                exceptionAppender.stop();
            } catch (Exception ignored) {
            }
        }
    }

    @Test
    void stopShouldCloseSyslogOutputStreamAndMarkAppenderStopped() {
        // When
        appender.stop();
        // Then
        // Verify that the mocked SyslogOutputStream had its close() method invoked exactly once.
        verify(mockSos, times(1)).close();
        // The superclass (AppenderBase) should have set the started flag to false.
        assertFalse(appender.isStarted(), "Appender should be stopped after invoking stop()");
    }

    @Test
    @DisplayName("stop() with null SyslogOutputStream delegates to super and does not call close()")
    void stopWhenSosIsNull() {
        // arrange: remove the stream
        normalAppender.sos = null;
        // act
        normalAppender.stop();
        // assert: super.stop() cleared the started flag, close() never invoked
        verifyNoInteractions(mockSos);
        assertFalse(normalAppender.isStarted(), "Appender should be stopped after stop()");
    }

    @Test
    @DisplayName("stop() with non‑null SyslogOutputStream closes the stream and stops the appender")
    void stopWhenSosIsNonNull() {
        // act
        normalAppender.stop();
        // assert
        verify(mockSos, times(1)).close();
        assertFalse(normalAppender.isStarted(), "Appender should be stopped after stop()");
    }

    @Test
    @DisplayName("RuntimeException from SyslogOutputStream.close() propagates and super.stop() is not executed")
    void stopPropagatesRuntimeExceptionFromClose() {
        // arrange: make close() throw
        doThrow(new RuntimeException("boom")).when(mockSos).close();
        // act & assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> normalAppender.stop(), "RuntimeException from close() must propagate");
        assertEquals("boom", thrown.getMessage());
        // verify that close() was attempted and super.stop() never cleared the flag
        verify(mockSos, times(1)).close();
        assertTrue(normalAppender.isStarted(), "Appender should remain started because super.stop() was never reached");
    }

    @Test
    @DisplayName("Calling stop() twice invokes close() twice and leaves the appender stopped")
    void stopIsIdempotent() {
        // first invocation
        normalAppender.stop();
        // second invocation
        normalAppender.stop();
        // close() should have been called twice
        verify(mockSos, times(2)).close();
        // after first call the appender is stopped; second call must keep it stopped
        assertFalse(normalAppender.isStarted(), "Appender must remain stopped after repeated stop() calls");
    }

    @Test
    @DisplayName("RuntimeException from super.stop() propagates when sos is null")
    void superStopExceptionWhenSosIsNull() {
        // arrange: appender with overridden stopInternal() that throws
        exceptionAppender = new SuperStopExceptionAppender(new RuntimeException("super stop failure"));
        // ensure null
        exceptionAppender.sos = null;
        exceptionAppender.start();
        assertTrue(exceptionAppender.isStarted());
        // act & assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> exceptionAppender.stop(), "Exception from super.stop() must propagate");
        assertEquals("super stop failure", thrown.getMessage());
        // verify that no attempt was made to close a non‑existent stream
        // (mockSos is not injected, so nothing to verify)
        assertTrue(exceptionAppender.isStarted(), "Appender should still be marked as started because super.stop() failed before clearing the flag");
    }

    @Test
    @DisplayName("RuntimeException from super.stop() propagates after SyslogOutputStream.close()")
    void superStopExceptionWhenSosIsNonNull() {
        // arrange: appender that throws from stopInternal()
        exceptionAppender = new SuperStopExceptionAppender(new RuntimeException("super stop failure"));
        // inject mock
        exceptionAppender.sos = mockSos;
        exceptionAppender.start();
        assertTrue(exceptionAppender.isStarted());
        // act & assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> exceptionAppender.stop(), "Exception from super.stop() must propagate");
        assertEquals("super stop failure", thrown.getMessage());
        // close() must have been called before the exception bubbled up
        verify(mockSos, times(1)).close();
        // because super.stop() threw, the started flag remains true
        assertTrue(exceptionAppender.isStarted(), "Appender should remain started because super.stop() failed");
    }

    @Test
    @DisplayName("Non‑RuntimeException Throwable from close() propagates and super.stop() is not executed")
    void closeThrowsErrorPropagates() {
        // arrange: make close() throw an AssertionError
        doThrow(new AssertionError("assertion failure")).when(mockSos).close();
        // act & assert
        AssertionError thrown = assertThrows(AssertionError.class, () -> normalAppender.stop(), "AssertionError from close() must propagate");
        assertEquals("assertion failure", thrown.getMessage());
        // verify close() was called once; super.stop() never cleared the flag
        verify(mockSos, times(1)).close();
        assertTrue(normalAppender.isStarted(), "Appender should remain started because super.stop() was never reached");
    }
}