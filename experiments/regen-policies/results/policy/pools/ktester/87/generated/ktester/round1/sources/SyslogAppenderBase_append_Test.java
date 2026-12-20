package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_append_Test {

    @Mock
    Layout<String> layoutMock;

    @Mock
    SyslogOutputStream sosMock;

    private TestSyslogAppender appender;

    /**
     * Concrete test implementation of {@link SyslogAppenderBase}.
     * It exposes hooks that allow us to inject mocks and to observe internal
     * behaviour (e.g. calls to {@code addError} and {@code postProcess}).
     */
    static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private boolean started = false;

        // fields used to capture error information
        private String lastErrorMessage;

        private Throwable lastErrorThrowable;

        @Override
        public Layout<String> buildLayout() {
            // not needed for these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // not needed for these tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }

        // expose a way to set the internal SyslogOutputStream
        void setSyslogOutputStream(SyslogOutputStream sos) {
            this.sos = sos;
        }

        // expose a way to control the started flag without invoking the real start logic
        @Override
        public void start() {
            started = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // -----------------------------------------------------------------
        // Hook to observe postProcess execution.
        // -----------------------------------------------------------------
        private Runnable postProcessCallback;

        // if set, will be thrown
        private RuntimeException postProcessException;

        void setPostProcessCallback(Runnable callback) {
            this.postProcessCallback = callback;
        }

        void setPostProcessException(RuntimeException ex) {
            this.postProcessException = ex;
        }

        @Override
        protected void postProcess(Object event, java.io.OutputStream sw) {
            if (postProcessException != null) {
                throw postProcessException;
            }
            if (postProcessCallback != null) {
                postProcessCallback.run();
            }
        }

        // -----------------------------------------------------------------
        // Capture calls to the protected addError method.
        // -----------------------------------------------------------------
        @Override
        public void addError(String msg, Throwable t) {
            // made public to match super method visibility
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = t;
            // also delegate to super so that any internal logging still occurs
            super.addError(msg, t);
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }

        Throwable getLastErrorThrowable() {
            return lastErrorThrowable;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
        appender.setLayout(layoutMock);
        appender.setCharset(StandardCharsets.UTF_8);
        // default large enough
        appender.setMaxMessageSize(1000);
        appender.setSyslogHost("localhost");
        appender.setPort(514);
        appender.setSyslogOutputStream(sosMock);
    }

    @Test
    void whenAppenderNotStarted_thenAppendDoesNothing() throws IOException {
        // appender.start() is NOT called → not started
        appender.append("test-event-1");
        verifyNoInteractions(layoutMock, sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenLayoutReturnsNull_thenAppendDoesNothing() throws IOException {
        // mark as started
        appender.start();
        when(layoutMock.doLayout("test-event-2")).thenReturn(null);
        appender.append("test-event-2");
        verify(layoutMock).doLayout("test-event-2");
        verifyNoMoreInteractions(layoutMock);
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenMessageLongerThanMaxMessageSize_thenItIsTruncated() throws IOException {
        appender.start();
        // force truncation
        appender.setMaxMessageSize(5);
        // 9 chars
        when(layoutMock.doLayout("test-event-4")).thenReturn("123456789");
        appender.append("test-event-4");
        // Expected truncated message "12345"
        byte[] expectedBytes = "12345".getBytes(StandardCharsets.UTF_8);
        verify(layoutMock).doLayout("test-event-4");
        verify(sosMock).write(eq(expectedBytes));
        verify(sosMock).flush();
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void normalAppendWritesMessageAndInvokesPostProcess() throws IOException {
        appender.start();
        when(layoutMock.doLayout("test-event-3")).thenReturn("short message");
        Runnable postProcessSpy = mock(Runnable.class);
        appender.setPostProcessCallback(postProcessSpy);
        appender.append("test-event-3");
        byte[] expected = "short message".getBytes(StandardCharsets.UTF_8);
        verify(layoutMock).doLayout("test-event-3");
        verify(sosMock).write(eq(expected));
        verify(sosMock).flush();
        verify(postProcessSpy).run();
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenWriteThrowsIOException_thenAddErrorIsInvokedAndNoPostProcess() throws IOException {
        appender.start();
        when(layoutMock.doLayout("test-event-5")).thenReturn("msg");
        // simulate IOException on write()
        doThrow(new IOException("boom")).when(sosMock).write(any());
        appender.append("test-event-5");
        verify(layoutMock).doLayout("test-event-5");
        verify(sosMock).write(any());
        // flush should never be called because write already failed
        verify(sosMock, never()).flush();
        // error should be recorded
        assertNotNull(appender.getLastErrorMessage());
        assertTrue(appender.getLastErrorMessage().contains("Failed to send diagram to"));
        assertNotNull(appender.getLastErrorThrowable());
        assertEquals("boom", appender.getLastErrorThrowable().getMessage());
    }

    @Test
    void whenLayoutDoLayoutThrowsRuntimeException_thenItPropagates() {
        appender.start();
        when(layoutMock.doLayout("event-causing-layout-exception")).thenThrow(new NullPointerException("layout NPE"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.append("event-causing-layout-exception"));
        assertEquals("layout NPE", thrown.getMessage());
        // No interaction with sosMock and no error recorded
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenCharsetIsNull_thenNullPointerExceptionIsThrown() {
        appender.start();
        // deliberately break the charset
        appender.setCharset(null);
        when(layoutMock.doLayout("event-with-null-charset")).thenReturn("some text");
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.append("event-with-null-charset"));
        // message may be null – we only assert the type
        verify(layoutMock).doLayout("event-with-null-charset");
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenFlushThrowsIOException_thenAddErrorIsInvokedAndPostProcessNotCalled() throws IOException {
        appender.start();
        when(layoutMock.doLayout("event-flush-ioexception")).thenReturn("msg");
        // write succeeds
        doNothing().when(sosMock).write(any());
        // flush throws
        doThrow(new IOException("flush failure")).when(sosMock).flush();
        appender.append("event-flush-ioexception");
        verify(layoutMock).doLayout("event-flush-ioexception");
        verify(sosMock).write(eq("msg".getBytes(StandardCharsets.UTF_8)));
        verify(sosMock).flush();
        // error should be recorded
        assertNotNull(appender.getLastErrorMessage());
        assertTrue(appender.getLastErrorMessage().contains("Failed to send diagram to"));
        assertNotNull(appender.getLastErrorThrowable());
        assertEquals("flush failure", appender.getLastErrorThrowable().getMessage());
    }

    @Test
    void whenPostProcessThrowsRuntimeException_thenItPropagates() throws IOException {
        appender.start();
        when(layoutMock.doLayout("event-postprocess-exception")).thenReturn("msg");
        // make postProcess throw after successful write/flush
        RuntimeException postEx = new IllegalStateException("postProcess failure");
        appender.setPostProcessException(postEx);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.append("event-postprocess-exception"));
        assertEquals("postProcess failure", thrown.getMessage());
        // verify that write and flush happened before the exception
        verify(layoutMock).doLayout("event-postprocess-exception");
        verify(sosMock).write(eq("msg".getBytes(StandardCharsets.UTF_8)));
        verify(sosMock).flush();
        // no error should be recorded because the exception is not caught here
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenMaxMessageSizeIsNegative_thenStringIndexOutOfBoundsExceptionPropagates() {
        appender.start();
        // illegal negative value
        appender.setMaxMessageSize(-10);
        when(layoutMock.doLayout("event-negative-maxsize")).thenReturn("non‑empty");
        StringIndexOutOfBoundsException thrown = assertThrows(StringIndexOutOfBoundsException.class, () -> appender.append("event-negative-maxsize"));
        // message is implementation‑dependent; we only assert the type
        verify(layoutMock).doLayout("event-negative-maxsize");
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }
}
