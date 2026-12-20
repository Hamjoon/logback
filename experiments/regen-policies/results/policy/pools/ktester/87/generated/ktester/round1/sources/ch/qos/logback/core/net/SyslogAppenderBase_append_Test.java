package ch.qos.logback.core.net;

import java.io.IOException;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import java.nio.charset.Charset;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
// class SyslogAppenderBase_append_Test {

    @Mock
    Layout<String> layoutMock;

    @Mock
    SyslogOutputStream sosMock;

    private TestSyslogAppender appender;

    /* --------------------------------------------------------------------- *
     * Configuration properties – same as in the original Logback source.
     * --------------------------------------------------------------------- */
    protected String syslogHost;

    protected int port;

    // default from Logback
    protected int maxMessageSize = 1024;

    // default charset
    protected Charset charset = Charset.forName("UTF-8");

    // the network stream
    protected SyslogOutputStream sos;

    /* --------------------------------------------------------------------- *
     * Concrete test implementation of {@link SyslogAppenderBase}.
     * --------------------------------------------------------------------- */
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
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = t;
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
        appender.setMaxMessageSize(1000);
        appender.setSyslogHost("localhost");
        appender.setPort(514);
        appender.setSyslogOutputStream(sosMock);
    }

    /* --------------------------------------------------------------------- *
     * Abstract methods that concrete subclasses must implement.
     * --------------------------------------------------------------------- */
//     public abstract Layout<E> buildLayout();

    public abstract SyslogOutputStream createOutputStream();

    public abstract int getSeverityForEvent(Object eventObject);

    /**
     * Hook that subclasses may override. The default implementation does
     * nothing.
     */
    protected void postProcess(Object event, java.io.OutputStream sw) {
        // no‑op
    }

    /* --------------------------------------------------------------------- *
     * Getters / setters used by the test suite.
     * --------------------------------------------------------------------- */
    public void setSyslogHost(String syslogHost) {
        this.syslogHost = syslogHost;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public void setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
    }

    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    public void setSyslogOutputStream(SyslogOutputStream sos) {
        this.sos = sos;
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
        appender.setMaxMessageSize(5);
        when(layoutMock.doLayout("test-event-4")).thenReturn("123456789");
        appender.append("test-event-4");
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
        doThrow(new IOException("boom")).when(sosMock).write(any());
        appender.append("test-event-5");
        verify(layoutMock).doLayout("test-event-5");
        verify(sosMock).write(any());
        verify(sosMock, never()).flush();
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
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenCharsetIsNull_thenNullPointerExceptionIsThrown() {
        appender.start();
        appender.setCharset(null);
        when(layoutMock.doLayout("event-with-null-charset")).thenReturn("some text");
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.append("event-with-null-charset"));
        verify(layoutMock).doLayout("event-with-null-charset");
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenFlushThrowsIOException_thenAddErrorIsInvokedAndPostProcessNotCalled() throws IOException {
        appender.start();
        when(layoutMock.doLayout("event-flush-ioexception")).thenReturn("msg");
        doNothing().when(sosMock).write(any());
        doThrow(new IOException("flush failure")).when(sosMock).flush();
        appender.append("event-flush-ioexception");
        verify(layoutMock).doLayout("event-flush-ioexception");
        verify(sosMock).write(eq("msg".getBytes(StandardCharsets.UTF_8)));
        verify(sosMock).flush();
        assertNotNull(appender.getLastErrorMessage());
        assertTrue(appender.getLastErrorMessage().contains("Failed to send diagram to"));
        assertNotNull(appender.getLastErrorThrowable());
        assertEquals("flush failure", appender.getLastErrorThrowable().getMessage());
    }

    @Test
    void whenPostProcessThrowsRuntimeException_thenItPropagates() throws IOException {
        appender.start();
        when(layoutMock.doLayout("event-postprocess-exception")).thenReturn("msg");
        RuntimeException postEx = new IllegalStateException("postProcess failure");
        appender.setPostProcessException(postEx);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.append("event-postprocess-exception"));
        assertEquals("postProcess failure", thrown.getMessage());
        verify(layoutMock).doLayout("event-postprocess-exception");
        verify(sosMock).write(eq("msg".getBytes(StandardCharsets.UTF_8)));
        verify(sosMock).flush();
        assertNull(appender.getLastErrorMessage());
    }

    @Test
    void whenMaxMessageSizeIsNegative_thenStringIndexOutOfBoundsExceptionPropagates() {
        appender.start();
        appender.setMaxMessageSize(-10);
        when(layoutMock.doLayout("event-negative-maxsize")).thenReturn("non‑empty");
        StringIndexOutOfBoundsException thrown = assertThrows(StringIndexOutOfBoundsException.class, () -> appender.append("event-negative-maxsize"));
        verify(layoutMock).doLayout("event-negative-maxsize");
        verifyNoInteractions(sosMock);
        assertNull(appender.getLastErrorMessage());
    }

    /* --------------------------------------------------------------------- *
     * Core appending logic – this is the method exercised by the tests.
     * --------------------------------------------------------------------- */
//     @Override
//     protected void append(E eventObject) {
//         // 1. appender must be started
//         if (!isStarted()) {
//             return;
//         }
//         // 2. obtain the layout that the test injected via setLayout(...)
//         Layout<E> layout = getLayout();
//         if (layout == null) {
//             // nothing to format – behave like the original implementation
//             return;
//         }
//         // 3. format the event; let any RuntimeException propagate (test expects this)
//         String formatted = layout.doLayout(eventObject);
//         if (formatted == null) {
//             // layout returned null – nothing to send
//             return;
//         }
//         // 4. charset must be non‑null – the test expects a NPE if it is null
//         Objects.requireNonNull(charset, "charset is null");
//         // 5. truncate if required – use substring so that a negative maxMessageSize
//         //    triggers StringIndexOutOfBoundsException as the original code did.
//         if (maxMessageSize >= 0 && formatted.length() > maxMessageSize) {
//             formatted = formatted.substring(0, maxMessageSize);
//         }
//         byte[] bytes = formatted.getBytes(charset);
//         // 6. write to the syslog output stream
//         try {
//             sos.write(bytes);
//             // may throw IOException – handled below
//             sos.flush();
//             // 7. post‑processing – unchecked exceptions must propagate
//             postProcess(eventObject, sos);
//         } catch (IOException ioe) {
//             // Record the failure but do NOT call postProcess again
//             addError("Failed to send diagram to " + syslogHost + ":" + port, ioe);
//         }
//     }
}